package es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.versiones.v3;

import static pacman.game.Constants.EAT_DISTANCE;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pacman.game.Constants.DM;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public interface Funciones {

	int INFINITO = (int) 1e9;

	default int pastillaDePoderMasCercana(Game game, int nodo, MOVE move) {
		int mejor = -1;
		int distanciaMejor = Integer.MAX_VALUE;
		for (int pp : game.getActivePowerPillsIndices()) {
			int distancia = game.getShortestPathDistance(nodo, pp, move);
			if (distancia < distanciaMejor) {
				distanciaMejor = distancia;
				mejor = pp;
			}
		}
		return mejor;
	}

	default MOVE pasoHaciaDelante(Game game, int nodo, MOVE move) {
		if (game.getNeighbour(nodo, move) != -1) return move;
		return game.getPossibleMoves(nodo, move)[0];
	}

	default MOVE movimientoAlLlegar(Game game, int nodo, MOVE move) {
		if (move == MOVE.NEUTRAL) return move;
		for (int i = 0; i < game.getNumberOfNodes(); i++) {
			int next = game.getNeighbour(nodo, move);
			if (next == -1) {
				MOVE[] moves = game.getPossibleMoves(nodo, move);
				if (moves.length != 1) return move;
				move = moves[0];
				continue;
			}
			nodo = next;
			if (game.isJunction(nodo)) return move;
			move = game.getPossibleMoves(nodo, move)[0];
		}
		return move;
	}

	default int contarPasillosConPastillas(Game game) {
		Set<String> pasillos = new HashSet<>();
		for (int pill : game.getActivePillsIndices())
			pasillos.add(pasilloDe(game, pill));
		return pasillos.size();
	}

	default String pasilloDe(Game game, int nodo) {
		if (game.isJunction(nodo)) return nodo + "-" + nodo;
		MOVE[] salidas = game.getPossibleMoves(nodo);
		int a = nextJunction(game, nodo, salidas[0]);
		int b = nextJunction(game, nodo, salidas[1]);
		return Math.min(a, b) + "-" + Math.max(a, b);
	}

	default boolean sureDeath(Game game, int curr, MOVE move) {
		int nodesToPowerPill = powerPillNodes(game, curr, move);

		for (GHOST g : GHOST.values()) {
			if (corridorCollisionTime(game, curr, g, move) < nodesToPowerPill) return true;
		}
		return false;
	}

	default int nearestEdibleGhost(Game game, int node, MOVE move) {
		int nearest = (int)1e9;
		for (GHOST g : GHOST.values()) {
			int edibleTime = game.getGhostEdibleTime(g);
			if (edibleTime == 0) continue;

			int dist = 1 + game.getShortestPathDistance(game.getNeighbour(node, move), game.getGhostCurrentNodeIndex(g), move);
			if (1 + tiempoDeChoque(game, game.getNeighbour(node, move), move, g) < edibleTime) nearest = Math.min(nearest, dist);
		}
		return nearest;
	}

	default int nextJunction(Game game, int node, MOVE move) {
		for (int i = 0; i < game.getNumberOfNodes(); i++) {
			int next = game.getNeighbour(node, move);
			if (next == -1) return -1;
			node = next;
			if (game.isJunction(node)) return node;
			MOVE[] moves = game.getPossibleMoves(node, move);
			if (moves.length == 0) {
				return -1;
			}
			move = moves[0];
		}
		return -1;
	}

	default int ghostTimeTo(Game game, GHOST g, int node) {
		int lairTime = game.getGhostLairTime(g);
		if (lairTime > 0) return lairTime + game.getShortestPathDistance(game.getGhostInitialNodeIndex(), node);

		int dist = game.getShortestPathDistance(game.getGhostCurrentNodeIndex(g), node, game.getGhostLastMoveMade(g));
		int edibleTime = game.getGhostEdibleTime(g);
		int slowNodes = Math.min(dist, edibleTime / 2);
		return dist + slowNodes;
	}

	default int corridorCollisionTime(Game game, int curr, GHOST g, MOVE move) {
		int junction = nextJunction(game, curr, move);
		int corridorLength = corridorLength(game, curr, move);
		int edibleTime = game.getGhostEdibleTime(g);

		if (game.getGhostLairTime(g) == 0) {
			int ghostNode = game.getGhostCurrentNodeIndex(g);
			int pacNextNode = game.getNeighbour(curr, move);
			int ghostSteps = 1 + game.getShortestPathDistance(pacNextNode, ghostNode, move);

			if (ghostSteps <= corridorLength) {
				boolean comingTowardsPac = nextJunction(game, ghostNode, game.getGhostLastMoveMade(g)) == curr;
				if (!comingTowardsPac) return (int)1e9;
				int contact = collisionTime(ghostSteps - EAT_DISTANCE, edibleTime);
				return edibleTime > contact ? (int)1e9 : contact;
			}
		}

		int ghostTime = ghostTimeTo(game, g, junction);
		int distThen = corridorLength - ghostTime;
		int edibleThen = Math.max(0, edibleTime - ghostTime);
		int contact = ghostTime + collisionTime(distThen - EAT_DISTANCE, edibleThen);

		if (contact > corridorLength + EAT_DISTANCE) return (int)1e9;
		if (edibleTime > contact) return (int)1e9;
		return contact;
	}

	default int collisionTime(int dist, int edibleTime) {
		if (dist <= 0) return 0;

		int pacEdibleNodes = edibleTime;
		int ghostEdibleNodes = (edibleTime + 1) / 2;
		int closedWhileEdible = pacEdibleNodes + ghostEdibleNodes;

		if (dist <= closedWhileEdible) {
			int ghostMovesFirst = edibleTime % 2;
			return (2 * dist - ghostMovesFirst + 2) / 3;
		}

		int distAfterEdible = dist - closedWhileEdible;
		return edibleTime + (distAfterEdible + 1) / 2;
	}

	default int tiempoDeChoque(Game game, int nodo, MOVE move, GHOST comestible) {
		int nodoComestible = game.getGhostCurrentNodeIndex(comestible);
		int distancia = game.getShortestPathDistance(nodo, nodoComestible, move);
		MOVE pasoComestible = pasoHaciaDelante(game, nodoComestible, game.getGhostLastMoveMade(comestible));
		boolean deFrente = game.getNextMoveTowardsTarget(nodoComestible, nodo, DM.PATH) == pasoComestible;
		if (deFrente) return collisionTime(distancia - EAT_DISTANCE, game.getGhostEdibleTime(comestible));
		return 2 * (distancia - EAT_DISTANCE);
	}

	default int powerPillNodes(Game game, int curr, MOVE move) {
		int node = curr;
		for (int steps = 1; steps <= game.getNumberOfNodes(); steps++) {
			node = game.getNeighbour(node, move);
			if (node == -1) break;

			int powerPillIndex = game.getPowerPillIndex(node);
			if (powerPillIndex != -1 && game.isPowerPillStillAvailable(powerPillIndex)) return steps;

			if (game.isJunction(node)) break;
			MOVE[] moves = game.getPossibleMoves(node, move);
			if (moves.length == 0) break;
			move = moves[0];
		}
		return (int)1e9;
	}

	default int pastillaEnPasillo(Game game, int nodo, MOVE move) {
		for (int i = 0; i < game.getNumberOfNodes(); i++) {
			nodo = game.getNeighbour(nodo, move);
			if (nodo == -1) return -1;
			int indice = game.getPowerPillIndex(nodo);
			if (indice != -1 && game.isPowerPillStillAvailable(indice)) return nodo;
			if (game.isJunction(nodo)) return -1;
			MOVE[] moves = game.getPossibleMoves(nodo, move);
			if (moves.length == 0) return -1;
			move = moves[0];
		}
		return -1;
	}

	default int nodoAnterior(Game game, int origen, MOVE salida, int objetivo) {
		int anterior = origen;
		int nodo = origen;
		MOVE move = salida;
		for (int i = 0; i < game.getNumberOfNodes(); i++) {
			nodo = game.getNeighbour(nodo, move);
			if (nodo == -1) return -1;
			if (nodo == objetivo) return anterior;
			if (game.isJunction(nodo)) return -1;
			MOVE[] moves = game.getPossibleMoves(nodo, move);
			if (moves.length == 0) return -1;
			move = moves[0];
			anterior = nodo;
		}
		return -1;
	}

	class Rama {
		final int cruce;
		final int pasos;
		final MOVE movimiento;
		final int previoCruce;
		final int pastilla;
		final int pasosPastilla;
		final int previoPastilla;

		Rama(int cruce, int pasos, MOVE movimiento, int previoCruce, int pastilla, int pasosPastilla, int previoPastilla) {
			this.cruce = cruce;
			this.pasos = pasos;
			this.movimiento = movimiento;
			this.previoCruce = previoCruce;
			this.pastilla = pastilla;
			this.pasosPastilla = pasosPastilla;
			this.previoPastilla = previoPastilla;
		}

		int punto() {
			return pastilla != -1 ? pastilla : cruce;
		}

		int pasosHastaPunto() {
			return pastilla != -1 ? pasosPastilla : pasos;
		}

		int previoPunto() {
			return pastilla != -1 ? previoPastilla : previoCruce;
		}
	}

	default Rama crearRama(Game game, int origen, MOVE salida, int pasosOrigen) {
		int cruce = nextJunction(game, origen, salida);
		if (cruce == -1) return null;
		int pastilla = pastillaEnPasillo(game, origen, salida);
		return new Rama(cruce,
				pasosOrigen + corridorLength(game, origen, salida),
				movimientoAlLlegar(game, origen, salida),
				nodoAnterior(game, origen, salida, cruce),
				pastilla,
				pasosOrigen + powerPillNodes(game, origen, salida),
				pastilla == -1 ? -1 : nodoAnterior(game, origen, salida, pastilla));
	}

	default EnumMap<GHOST, Integer> planEncierro(Game game) {
		int nodoPacman = game.getPacmanCurrentNodeIndex();
		MOVE ultimoMovimientoPacman = game.getPacmanLastMoveMade();

		List<Rama> cola = new ArrayList<>();
		if (game.isJunction(nodoPacman)) {
			for (MOVE salida : game.getPossibleMoves(nodoPacman, ultimoMovimientoPacman)) {
				Rama rama = crearRama(game, nodoPacman, salida, 0);
				if (rama != null) cola.add(rama);
			}
		} else {
			Rama rama = crearRama(game, nodoPacman, pasoHaciaDelante(game, nodoPacman, ultimoMovimientoPacman), 0);
			if (rama != null) cola.add(rama);
		}
		return planDesde(game, cola);
	}

	default EnumMap<GHOST, Integer> planEncierroPosible(Game game) {
		int nodoPacman = game.getPacmanCurrentNodeIndex();
		MOVE ultimoMovimientoPacman = game.getPacmanLastMoveMade();

		int cruce = nodoPacman;
		int pasos = 0;
		MOVE movimiento = ultimoMovimientoPacman;
		if (!game.isJunction(nodoPacman)) {
			MOVE paso = pasoHaciaDelante(game, nodoPacman, ultimoMovimientoPacman);
			if (pastillaEnPasillo(game, nodoPacman, paso) != -1) return new EnumMap<>(GHOST.class);
			cruce = nextJunction(game, nodoPacman, paso);
			if (cruce == -1) return new EnumMap<>(GHOST.class);
			pasos = game.getShortestPathDistance(nodoPacman, cruce, ultimoMovimientoPacman);
			movimiento = movimientoAlLlegar(game, nodoPacman, paso);
		}

		for (MOVE salida : game.getPossibleMoves(cruce, movimiento)) {
			Rama rama = crearRama(game, cruce, salida, pasos);
			if (rama == null) continue;
			List<Rama> cola = new ArrayList<>();
			cola.add(rama);
			EnumMap<GHOST, Integer> plan = planDesde(game, cola);
			if (!plan.isEmpty()) return plan;
		}
		return new EnumMap<>(GHOST.class);
	}

	default EnumMap<GHOST, Integer> planDesde(Game game, List<Rama> cola) {
		List<GHOST> libres = new ArrayList<>();
		for (GHOST g : GHOST.values())
			if (!game.isGhostEdible(g)) libres.add(g);

		EnumMap<GHOST, Integer> plan = new EnumMap<>(GHOST.class);
		if (cola.isEmpty() || !cortar(game, cola, libres, plan, new HashSet<>())) plan.clear();
		return plan;
	}

	default boolean cortar(Game game, List<Rama> cola, List<GHOST> libres, EnumMap<GHOST, Integer> plan, Set<Integer> visitados) {
		if (cola.isEmpty()) return true;
		Set<Integer> puntos = new HashSet<>();
		for (Rama rama : cola) puntos.add(rama.punto());
		if (puntos.size() > libres.size()) return false;

		Rama primera = cola.get(0);
		int punto = primera.punto();

		for (GHOST g : libres) {
			if (!puedeCortar(game, g, primera)) continue;
			plan.put(g, punto);
			List<Rama> resto = new ArrayList<>();
			for (Rama rama : cola)
				if (rama.punto() != punto) resto.add(rama);
			List<GHOST> otrosLibres = new ArrayList<>(libres);
			otrosLibres.remove(g);
			if (cortar(game, resto, otrosLibres, plan, visitados)) return true;
			plan.remove(g);
		}

		if (primera.pastilla == -1 && !visitados.contains(primera.cruce)) {
			List<Rama> siguiente = new ArrayList<>(cola.subList(1, cola.size()));
			for (MOVE salida : game.getPossibleMoves(primera.cruce, primera.movimiento)) {
				Rama hija = crearRama(game, primera.cruce, salida, primera.pasos);
				if (hija != null) siguiente.add(hija);
			}
			Set<Integer> nuevosVisitados = new HashSet<>(visitados);
			nuevosVisitados.add(primera.cruce);
			if (cortar(game, siguiente, libres, plan, nuevosVisitados)) return true;
		}
		return false;
	}

	default boolean puedeCortar(Game game, GHOST g, Rama rama) {
		int punto = rama.punto();
		if (ghostTimeTo(game, g, punto) >= rama.pasosHastaPunto()) return false;

		boolean enCarcel = game.getGhostLairTime(g) > 0;
		int origen = enCarcel ? game.getGhostInitialNodeIndex() : game.getGhostCurrentNodeIndex(g);
		MOVE movimiento = enCarcel ? MOVE.NEUTRAL : game.getGhostLastMoveMade(g);

		if (origen == punto) {
			MOVE haciaPacman = game.getMoveToMakeToReachDirectNeighbour(punto, rama.previoPunto());
			for (MOVE posible : game.getPossibleMoves(punto, movimiento))
				if (posible == haciaPacman) return true;
			return false;
		}

		int[] camino = game.getShortestPath(origen, punto, movimiento);
		if (camino.length == 0) return false;
		int previo = camino.length == 1 ? origen : camino[camino.length - 2];
		return previo != rama.previoPunto();
	}

	default int cruceAlQueVa(Game game, GHOST g) {
		int nodo = game.getGhostCurrentNodeIndex(g);
		return nextJunction(game, nodo, pasoHaciaDelante(game, nodo, game.getGhostLastMoveMade(g)));
	}

	default GHOST fantasmaAInterceptar(Game game) {
		int nodoPacman = game.getPacmanCurrentNodeIndex();
		MOVE ultimoMovimientoPacman = game.getPacmanLastMoveMade();
		GHOST mejor = null;
		int mejorDistancia = Integer.MAX_VALUE;
		for (GHOST g : GHOST.values()) {
			if (!game.isGhostEdible(g)) continue;
			int cruce = cruceAlQueVa(game, g);
			if (cruce == -1) continue;
			int distancia = game.getShortestPathDistance(nodoPacman, cruce, ultimoMovimientoPacman);
			if (distancia < ghostTimeTo(game, g, cruce)
					&& tiempoDeChoque(game, nodoPacman, ultimoMovimientoPacman, g) < game.getGhostEdibleTime(g)
					&& distancia < mejorDistancia) {
				mejorDistancia = distancia;
				mejor = g;
			}
		}
		return mejor;
	}

	default List<GHOST> planCadena(Game game) {
		List<GHOST> comestibles = new ArrayList<>();
		for (GHOST g : GHOST.values())
			if (game.isGhostEdible(g)) comestibles.add(g);
		List<GHOST> mejor = new ArrayList<>();
		int[] mejorTiempo = {Integer.MAX_VALUE};
		buscarCadena(game, game.getPacmanCurrentNodeIndex(), 0, comestibles, new ArrayList<>(), mejor, mejorTiempo);
		return mejor;
	}

	default void buscarCadena(Game game, int nodo, int t, List<GHOST> restantes, List<GHOST> actual,
			List<GHOST> mejor, int[] mejorTiempo) {
		if (actual.size() > mejor.size() || (actual.size() == mejor.size() && !actual.isEmpty() && t < mejorTiempo[0])) {
			mejor.clear();
			mejor.addAll(actual);
			mejorTiempo[0] = t;
		}
		for (GHOST c : new ArrayList<>(restantes)) {
			int nodoC = game.getGhostCurrentNodeIndex(c);
			int distancia = actual.isEmpty()
					? game.getShortestPathDistance(nodo, nodoC, game.getPacmanLastMoveMade())
					: game.getShortestPathDistance(nodo, nodoC) + t / 2;
			int tiempo = actual.isEmpty()
					? Math.max(0, tiempoDeChoque(game, nodo, game.getPacmanLastMoveMade(), c))
					: Math.max(0, 2 * (distancia - EAT_DISTANCE));
			if (t + tiempo >= game.getGhostEdibleTime(c)) continue;
			restantes.remove(c);
			actual.add(c);
			buscarCadena(game, nodoC, t + tiempo, restantes, actual, mejor, mejorTiempo);
			actual.remove(actual.size() - 1);
			restantes.add(c);
		}
	}

	default int pillsInCorridor(Game game, int curr, MOVE move) {
		int count = 0;
		int node = curr;
		for (int i = 0; i < game.getNumberOfNodes(); i++) {
			node = game.getNeighbour(node, move);
			if (node == -1) break;

			int pillIndex = game.getPillIndex(node);
			if (pillIndex != -1 && game.isPillStillAvailable(pillIndex)) count++;

			if (game.isJunction(node)) break;
			MOVE[] moves = game.getPossibleMoves(node, move);
			if (moves.length == 0) break;
			move = moves[0];
		}
		return count;
	}

	default int corridorLength(Game game, int node, MOVE move) {
		for (int ticks = 1; ticks <= game.getNumberOfNodes(); ticks++) {
			node = game.getNeighbour(node, move);
			if (node == -1 || game.isJunction(node)) return ticks;
			MOVE[] moves = game.getPossibleMoves(node, move);
			if (moves.length == 0) return ticks;
			move = moves[0];
		}
		return -1;
	}

	default int proximoCruceDePac(Game game, int pacmanNode, MOVE movpac) {
	    if (movpac == MOVE.NEUTRAL) {
	        return pacmanNode; // al empezar aún no se mueve
	    }

	    while (true) {
	        if (game.getNeighbour(pacmanNode, movpac) == -1) {
	            MOVE[] salidas = game.getPossibleMoves(pacmanNode, movpac);
	            if (salidas.length > 1) {
	                return pacmanNode; // varias salidas, un cruce
	            }
	            movpac = salidas[0]; // una salida curva
	        }

	        pacmanNode = game.getNeighbour(pacmanNode, movpac);
	        if (game.isJunction(pacmanNode)) {
	            return pacmanNode;
	        }
	    }
	}

	default boolean llega(Game game, int miNodo, MOVE miDir, int objetivo){//fantasma llega antes o igual al nodo {
        int distFantasma = game.getShortestPathDistance(miNodo, objetivo, miDir);
        int distPacMan = game.getShortestPathDistance(game.getPacmanCurrentNodeIndex(), objetivo, game.getPacmanLastMoveMade());
        return distFantasma <= distPacMan;
    }

	default int getNearestPPill(Game game, int pacNode) {
    	double closestDistance = Double.MAX_VALUE;
    	int pillNode = -1;

    	for(int pill : game.getActivePowerPillsIndices()) {
    		double pillDistance = game.getDistance(pacNode, pill, DM.PATH);

    		if (pillDistance<closestDistance) {
    			closestDistance=pillDistance;
    			pillNode=pill;
    		}
    	}
    	return pillNode;
    }

	default int getNearestPill(Game game, int pacNode) {
    	double closestDistance = Double.MAX_VALUE;
    	int pillNode = -1;

    	for(int pill : game.getActivePillsIndices()) {
    		double pillDistance = game.getDistance(pacNode, pill, DM.PATH);

    		if (pillDistance<closestDistance) {
    			closestDistance=pillDistance;
    			pillNode=pill;
    		}
    	}
    	return pillNode;
    }
}
