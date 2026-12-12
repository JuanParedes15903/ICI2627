package es.ucm.fdi.ici.c2627.practica6.grupoAPF_DGR_JPC_SBV.mspacman;

import pacman.game.Constants.DM;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

/** La solución de un caso: qué hacer en el cruce, no hacia dónde. */
public enum Accion {
    COMER, HUIR, PERSEGUIR, IR_A_PPILL;

    public MOVE mover(Game game) {
        int yo = game.getPacmanCurrentNodeIndex();
        switch (this) {
            case HUIR: {
                int g = fantasmaMasCercano(game, false);
                if (g != -1) return game.getNextMoveAwayFromTarget(yo, g, DM.PATH);
                break;
            }
            case PERSEGUIR: {
                int g = fantasmaMasCercano(game, true);
                if (g != -1) return game.getNextMoveTowardsTarget(yo, g, DM.PATH);
                break;
            }
            case IR_A_PPILL: {
                int[] pp = game.getActivePowerPillsIndices();
                if (pp.length > 0)
                    return game.getNextMoveTowardsTarget(yo,
                            game.getClosestNodeIndexFromNodeIndex(yo, pp, DM.PATH), DM.PATH);
                break;
            }
            default:
        }
        // COMER, y lo que no se puede hacer (huir sin fantasmas, perseguir sin comestibles...): comer
        int[] p = game.getActivePillsIndices();
        if (p.length == 0) p = game.getActivePowerPillsIndices();
        if (p.length == 0) return MOVE.NEUTRAL;
        return game.getNextMoveTowardsTarget(yo, game.getClosestNodeIndexFromNodeIndex(yo, p, DM.PATH), DM.PATH);
    }

    /** El nodo del fantasma comestible (o peligroso) más cercano fuera de la cárcel, o -1. */
    private static int fantasmaMasCercano(Game game, boolean comestible) {
        int yo = game.getPacmanCurrentNodeIndex(), mejor = -1, dMin = Integer.MAX_VALUE;
        for (GHOST g : GHOST.values()) {
            if (game.getGhostLairTime(g) > 0 || game.isGhostEdible(g) != comestible) continue;
            int n = game.getGhostCurrentNodeIndex(g), d = game.getShortestPathDistance(yo, n);
            if (d < dMin) { dMin = d; mejor = n; }
        }
        return mejor;
    }
}
