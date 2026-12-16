package es.ucm.fdi.ici.c2627.practica4.grupoJPC_SBV_APF_DGR.ghosts;

import java.util.HashMap;

import es.ucm.fdi.ici.fuzzy.FuzzyInput;
import pacman.game.Constants.GHOST;
import pacman.game.Game;

/**
 * Lo que ve un fantasma adaptado a lógica difusa.
 * Cambio respecto a GhostsInputv1: el rol ya no sale de 'ranking' (entero 0..3, con saltos
 * entre 20 y 21 pasos) sino de 'difCercano', una entrada continua:
 *   difCercano = pasos más lejos de Ms. Pac-Man que estoy yo respecto al fantasma libre
 *                (no comestible) más cercano a ella; 0 si el más cercano soy yo.
 */
public class GhostsInputv2 extends FuzzyInput {

    public static final double MAX_DIST = 300.0; // Límite máximo para las distancias en el FCL
    public static final double MAX_DIF = 60.0;   // Universo de difCercano en el FCL: 0..60

    private final GHOST yo;

    private double distPacman;
    private double tiempoComestible;
    private double distPPMsPacman;
    private double ventajaPP;
    private double difCercano;
    private double distAliado;
    private double numPills;
    private double numPP;

    public GhostsInputv2(Game game, GHOST yo) {
        super(game);
        this.yo = yo;
        parseInput(); // el constructor de FuzzyInput lo llama antes de saber quién soy: otra vez
    }

    @Override
    public void parseInput() {
        if (yo == null) return; // Evita el NullPointerException de la llamada del padre

        int pacmanNodo = game.getPacmanCurrentNodeIndex();
        int miNodo = game.getGhostCurrentNodeIndex(yo);

        // 1. Estado general del juego
        int[] powerPills = game.getActivePowerPillsIndices();
        numPP = powerPills.length;
        numPills = game.getActivePillsIndices().length;

        // 2. Power Pill más cercana a Ms. Pac-Man
        distPPMsPacman = MAX_DIST;
        int mejorPPNodo = -1;
        if (numPP > 0) {
            for (int pp : powerPills) {
                int dist = game.getShortestPathDistance(pacmanNodo, pp);
                if (dist != -1 && dist < distPPMsPacman) {
                    distPPMsPacman = dist;
                    mejorPPNodo = pp;
                }
            }
        }

        // 3. Variables individuales (el motor solo se evalúa si el fantasma está activo)
        tiempoComestible = game.getGhostEdibleTime(yo);

        int distReal = game.getShortestPathDistance(miNodo, pacmanNodo, game.getGhostLastMoveMade(yo));
        distPacman = (distReal == -1) ? MAX_DIST : Math.min(MAX_DIST, distReal);

        ventajaPP = 0.0;
        if (mejorPPNodo != -1) {
            int miDistPP = game.getShortestPathDistance(miNodo, mejorPPNodo, game.getGhostLastMoveMade(yo));
            if (miDistPP != -1 && miDistPP < distPPMsPacman) {
                ventajaPP = 1.0;
            }
        }

        // 4. Relación con los otros fantasmas libres y no comestibles
        distAliado = MAX_DIST;
        for (GHOST g : GHOST.values()) {
            if (g == yo) continue;
            if (game.getGhostLairTime(g) > 0 || game.isGhostEdible(g)) continue;

            int distOtro = game.getShortestPathDistance(
                    game.getGhostCurrentNodeIndex(g), pacmanNodo, game.getGhostLastMoveMade(g));
            if (distOtro != -1 && distOtro < distAliado) {
                distAliado = Math.min(MAX_DIST, distOtro);
            }
        }

        // Pasos más lejos que el libre más cercano; 0 si soy yo (o si no hay otro libre)
        if (distAliado >= MAX_DIST) {
            difCercano = 0.0;
        } else {
            difCercano = Math.max(0.0, Math.min(MAX_DIF, distPacman - distAliado));
        }
    }

    @Override
    public HashMap<String, Double> getFuzzyValues() {
        HashMap<String, Double> vars = new HashMap<>();
        vars.put("distPacman", distPacman);
        vars.put("tiempoComestible", tiempoComestible);
        vars.put("distPPMsPacman", distPPMsPacman);
        vars.put("ventajaPP", ventajaPP);
        vars.put("difCercano", difCercano);
        vars.put("distAliado", distAliado);
        vars.put("numPills", numPills);
        vars.put("numPP", numPP);
        return vars;
    }
}