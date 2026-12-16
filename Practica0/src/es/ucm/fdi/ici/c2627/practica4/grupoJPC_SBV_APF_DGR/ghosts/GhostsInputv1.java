package es.ucm.fdi.ici.c2627.practica4.grupoJPC_SBV_APF_DGR.ghosts;

import java.util.HashMap;

import es.ucm.fdi.ici.fuzzy.FuzzyInput;
import pacman.game.Constants.GHOST;
import pacman.game.Game;

/**
 * Lo que ve un fantasma adaptado a lógica difusa: distancias, tiempos comestibles,
 * estado del juego (píldoras) y su relación espacial con el resto de fantasmas (ranking y aliado más cercano).
 */
public class GhostsInputv1 extends FuzzyInput {

    public static final double MAX_DIST = 300.0; // Límite máximo para las distancias en el FCL

    private final GHOST yo;

    // Variables para la fuzzificación (sin enCarcel: el motor solo se llama si el fantasma está activo)
    private double distPacman;
    private double tiempoComestible;
    private double distPPMsPacman;
    private double ventajaPP;
    private double ranking;
    private double distAliado;
    private double numPills;
    private double numPP;

    public GhostsInputv1(Game game, GHOST yo) {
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

        // 2. Analizar a Ms. Pac-Man y su Power Pill más cercana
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

        // 3. Variables individuales de mi fantasma (siempre activo cuando se evalúa el motor)
        tiempoComestible = game.getGhostEdibleTime(yo);

        int distReal = game.getShortestPathDistance(miNodo, pacmanNodo, game.getGhostLastMoveMade(yo));
        distPacman = (distReal == -1) ? MAX_DIST : Math.min(MAX_DIST, distReal);

        // ¿Estoy yo más cerca de la Power Pill objetivo que Ms. Pac-Man?
        ventajaPP = 0.0;
        if (mejorPPNodo != -1) {
            int miDistPP = game.getShortestPathDistance(miNodo, mejorPPNodo, game.getGhostLastMoveMade(yo));
            if (miDistPP != -1 && miDistPP < distPPMsPacman) {
                ventajaPP = 1.0; // Sí, le corto el paso
            }
        }

        // 4. Relación con otros fantasmas libres (ranking y distancia a Ms. Pac-Man del aliado más cercano)
        ranking = 0.0;
        distAliado = MAX_DIST;

        for (GHOST g : GHOST.values()) {
            if (g == yo) continue;

            boolean gEnCarcel = game.getGhostLairTime(g) > 0;
            boolean gComestible = game.isGhostEdible(g);

            if (!gEnCarcel && !gComestible) {
                int distOtro = game.getShortestPathDistance(
                        game.getGhostCurrentNodeIndex(g), pacmanNodo, game.getGhostLastMoveMade(g));

                if (distOtro != -1) {
                    // Si el otro fantasma está más cerca de Ms. Pac-Man que yo, bajo en el ranking
                    if (distOtro < distPacman) {
                        ranking += 1.0;
                    }
                    // Distancia a Ms. Pac-Man del otro fantasma libre más cercano
                    if (distOtro < distAliado) {
                        distAliado = Math.min(MAX_DIST, distOtro);
                    }
                }
            }
        }
    }

    @Override
    public HashMap<String, Double> getFuzzyValues() {
        HashMap<String, Double> vars = new HashMap<>();
        vars.put("distPacman", distPacman);
        vars.put("tiempoComestible", tiempoComestible);
        vars.put("distPPMsPacman", distPPMsPacman);
        vars.put("ventajaPP", ventajaPP);
        vars.put("ranking", ranking);
        vars.put("distAliado", distAliado);
        vars.put("numPills", numPills);
        vars.put("numPP", numPP);
        return vars;
    }
}