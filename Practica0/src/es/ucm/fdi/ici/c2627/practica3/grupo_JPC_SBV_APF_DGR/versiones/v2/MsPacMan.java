package es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.versiones.v2;

import java.util.HashMap;

import es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.versiones.v2.mspacman.MsPacManInputV2;
import es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.versiones.v2.mspacman.actions.*;
import es.ucm.fdi.ici.rules.RuleEngine;
import es.ucm.fdi.ici.rules.RulesAction;
import pacman.controllers.PacmanController;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class MsPacMan extends PacmanController {

    private final RuleEngine motor;

    public MsPacMan() {
        this("es/ucm/fdi/ici/c2627/practica3/grupo_JPC_SBV_APF_DGR/versiones/v2/mspacman-v2.clp");
    }

    public MsPacMan(String rutaClp) {
        setName("MsPacMan V2 prueba");
        HashMap<String, RulesAction> acciones = new HashMap<>();
        for (RulesAction a : new RulesAction[] {
                new ComerPasilloConMasPastillasAction(), new IrAPorLasUltimasPastillasAction(),
                new PastillaMasCercanaAction(), new IrAPorPastillaDePoderAction(),
                new EsperarPastillaDePoderHastaComboAction(), new CazarEnCadenaAction(),
                new InterceptarFantasmaComestibleAction(), new PerseguirFantasmaComestibleMasCercanoAction(),
                new HuirDelFantasmaMasCercanoAction(), new HuirDeVariosFantasmasAction(),
                new HuirHaciaPastillaDePoderAction(), new MuerteSeguraAction() })
            acciones.put(a.getActionId(), a);
        motor = new RuleEngine("MSPACMAN", rutaClp, acciones);
    }

    public RuleEngine getMotor() { return motor; }

    @Override
    public MOVE getMove(Game game, long timeDue) {
        MsPacManInputV2 input = new MsPacManInputV2(game);
        motor.reset();
        motor.assertFacts(input.getFacts());
        return motor.run(game);
    }
}
