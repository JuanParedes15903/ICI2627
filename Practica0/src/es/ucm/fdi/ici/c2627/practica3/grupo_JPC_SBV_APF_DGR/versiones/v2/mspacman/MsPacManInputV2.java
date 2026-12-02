package es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.versiones.v2.mspacman;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import pacman.game.Constants.GHOST;
import pacman.game.Constants.MOVE;
import pacman.game.Game;

public class MsPacManInputV2 extends MsPacManInput {

	public static final boolean CARCEL_A_1000 = true;

	public MsPacManInputV2(Game game) {
		super(game);
	}

	@Override
	public Collection<String> getFacts() {
		int curr = game.getPacmanCurrentNodeIndex();
		MOVE last = game.getPacmanLastMoveMade();
		int pp = pastillaDePoderMasCercana(game, curr, last);
		int distPPill = pp == -1 ? 1000 : game.getShortestPathDistance(curr, pp, last);
		int distFantasma = 1000;
		List<String> facts = new ArrayList<>();
		for (GHOST g : GHOST.values()) {
			boolean enCarcel = game.getGhostLairTime(g) > 0;
			boolean comestible = game.isGhostEdible(g);
			int d;
			if (enCarcel && CARCEL_A_1000) d = 1000;
			else if (comestible) d = game.getShortestPathDistance(curr, game.getGhostCurrentNodeIndex(g), last);
			else d = game.getShortestPathDistance(game.getGhostCurrentNodeIndex(g), curr, game.getGhostLastMoveMade(g));
			if (!enCarcel && !comestible) distFantasma = Math.min(distFantasma, d);
			facts.add("(FANTASMA (nombre " + g.name() + ") (comestible " + comestible + ") (distancia " + d
					+ ") (tiempo " + game.getGhostEdibleTime(g) + "))");
		}
		facts.add("(MSPACMAN"
				+ " (distFantasma " + distFantasma + ")"
				+ " (distPPill " + distPPill + ")"
				+ " (movimientosSeguros " + getMovimientos().seguros.length + ")"
				+ " (cadenaPosible " + isCadenaPosible() + ")"
				+ " (intercepcionPosible " + isIntercepcionPosible() + ")"
				+ " (hayCombo " + isHayCombo() + ")"
				+ " (riesgoDeEncierro " + isRiesgoDeEncierro() + ")"
				+ " (llegaAntesAPastillaDePoder " + isLlegaAntesAPastillaDePoder() + ")"
				+ " (quedanPocosPasillos " + isQuedanPocosPasillos() + ")"
				+ " (pasillosConMismasPastillas " + isPasillosConMismasPastillas() + "))");
		return facts;
	}
}
