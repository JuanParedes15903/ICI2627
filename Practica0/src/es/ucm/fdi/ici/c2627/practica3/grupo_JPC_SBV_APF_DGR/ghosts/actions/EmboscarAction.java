package es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.ghosts.actions;

import es.ucm.fdi.ici.rules.RulesAction;
import jess.Fact;
import pacman.game.Constants.DM;
import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class EmboscarAction implements RulesAction {

    private final GHOST yo;
    // Cruce por el que Ms. Pac-Man va a salir (lo calcula GhostsInput y llega en el ACTION).
    // -1 = el ACTION no lo trae (v2/v3): comportamiento antiguo, 2 nodos por delante.
    private int cruce = -1;

    public EmboscarAction(GHOST yo) { this.yo = yo; }

    @Override
    public MOVE execute(Game game) {
        int miNodo = game.getGhostCurrentNodeIndex(yo);
        MOVE miUltimo = game.getGhostLastMoveMade(yo);
        int pac = game.getPacmanCurrentNodeIndex();

        if (cruce == -1) return dosNodosPorDelante(game, miNodo, miUltimo, pac);

        // Ya estoy en el cruce: ella viene hacia mi, la presiono
        if (miNodo == cruce)
            return game.getApproximateNextMoveTowardsTarget(miNodo, pac, miUltimo, DM.PATH);

        int dYo = game.getShortestPathDistance(miNodo, cruce, miUltimo);
        int dPac = game.getShortestPathDistance(pac, cruce, game.getPacmanLastMoveMade());
        // Si ella llega antes que yo, la emboscada no tiene sentido: voy a por ella
        if (dYo == -1 || (dPac != -1 && dYo > dPac))
            return game.getApproximateNextMoveTowardsTarget(miNodo, pac, miUltimo, DM.PATH);

        return game.getNextMoveTowardsTarget(miNodo, cruce, miUltimo, DM.PATH);
    }

    private MOVE dosNodosPorDelante(Game game, int miNodo, MOVE miUltimo, int pac) {
        int target = pac;
        MOVE dir = game.getPacmanLastMoveMade();
        for (int i = 0; i < 2; i++) {
            int next = game.getNeighbour(target, dir);
            if (next == -1) break;
            target = next;
        }
        return game.getNextMoveTowardsTarget(miNodo, target, miUltimo, DM.PATH);
    }

    @Override
    public void parseFact(Fact actionFact) {
        try {
            cruce = actionFact.getSlotValue("cruce").intValue(null);
        } catch (Exception e) {   // la plantilla ACTION no tiene el slot (v2/v3)
            cruce = -1;
        }
    }

    @Override public String getActionId() { return "emboscar"; }
}
