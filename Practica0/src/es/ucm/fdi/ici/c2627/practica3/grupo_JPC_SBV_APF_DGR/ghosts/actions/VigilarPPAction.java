package es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.ghosts.actions;

import es.ucm.fdi.ici.rules.RulesAction;
import jess.Fact;
import pacman.game.Constants.DM;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class VigilarPPAction implements RulesAction {

    private final GHOST yo;

    public VigilarPPAction(GHOST yo) { this.yo = yo; }

    @Override
    public MOVE execute(Game game) {
        int miNodo = game.getGhostCurrentNodeIndex(yo);
        MOVE miUltimo = game.getGhostLastMoveMade(yo);
        int pac = game.getPacmanCurrentNodeIndex();

        int pp = ppMasCercana(game, pac);
        // Voy a la PP; si ya estoy encima (o no queda ninguna) presiono a Ms. Pac-Man
        if (pp == -1 || pp == miNodo)
            return game.getApproximateNextMoveTowardsTarget(miNodo, pac, miUltimo, DM.PATH);
        return game.getNextMoveTowardsTarget(miNodo, pp, miUltimo, DM.PATH);
    }

    // Misma definicion que en GhostsInput: la PP activa mas cercana a 'desde'
    private int ppMasCercana(Game game, int desde) {
        int mejor = -1, mejorD = Integer.MAX_VALUE;
        for (int pp : game.getActivePowerPillsIndices()) {
            int d = game.getShortestPathDistance(desde, pp);
            if (d != -1 && d < mejorD) { mejorD = d; mejor = pp; }
        }
        return mejor;
    }

    @Override public void parseFact(Fact actionFact) { }
    @Override public String getActionId() { return "vigilar_pp"; }
}
