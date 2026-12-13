package es.ucm.fdi.ici.c2627.practica6.grupoAPF_DGR_JPC_SBV.mspacman;

import java.util.Collection;
import java.util.Collections;
import java.util.Vector;

import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCase;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRCaseBase;
import es.ucm.fdi.gaia.jcolibri.cbrcore.CBRQuery;
import es.ucm.fdi.gaia.jcolibri.method.retain.StoreCasesMethod;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.RetrievalResult;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.NNConfig;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.NNretrieval.NNScoringMethod;
import es.ucm.fdi.gaia.jcolibri.method.retrieve.selection.SelectCases;
import pacman.game.Game;

/**
 * Revisar y retener con política de olvido y control de latencia (< 40 ms):
 * 1. Tiempo máximo: no guarda casos si la evaluación supera los 40 ms y recorta la base si se satura.
 * 2. Utilidad mínima: descarta casos con menos de 150 puntos ganados.
 * 3. Redundancia competitiva: si existe un caso con similitud >= 0.85, conserva solo el de mayor puntuación.
 * 4. Top-N: limita la base a 1000 casos, olvidando el de menor puntuación cuando se llena.
 */
public class MsPacManStorageManager {

    private static final int TIME_WINDOW = 3;
    private static final int MAX_CASES = 1000;
    private static final double SIMILARITY_THRESHOLD = 0.85;
    private static final int MIN_SCORE_THRESHOLD = 150;
    private static final double MAX_DECISION_TIME_MS = 40.0;

    Game game;
    CBRCaseBase caseBase;
    NNConfig simConfig;
    Vector<CBRCase> buffer;
    private long decisionStartNanos;

    public MsPacManStorageManager() {
        this.buffer = new Vector<CBRCase>();
    }

    public void setGame(Game game) {
        this.game = game;
        this.decisionStartNanos = System.nanoTime();
    }

    public void setCaseBase(CBRCaseBase caseBase) {
        this.caseBase = caseBase;
    }

    public void setSimConfig(NNConfig simConfig) {
        this.simConfig = simConfig;
    }

    public void reviseAndRetain(CBRCase newCase) {
        buffer.add(newCase);

        if (buffer.size() < TIME_WINDOW)        // todavía es pronto para puntuar el más viejo
            return;

        CBRCase bCase = buffer.remove(0);
        reviseCase(bCase);
        retainCase(bCase);
    }

    /** El resultado del caso: los puntos ganados desde que se decidió hasta ahora. */
    private void reviseCase(CBRCase bCase) {
        MsPacManDescription description = (MsPacManDescription) bCase.getDescription();
        int oldScore = description.getScore();
        int currentScore = game.getScore();
        int resultValue = currentScore - oldScore;

        MsPacManResult result = (MsPacManResult) bCase.getResult();
        result.setScore(resultValue);
    }

    /** Aplica el límite de 40 ms, filtrado por utilidad, redundancia competitiva y Top-N. */
    private void retainCase(CBRCase bCase) {
        // 1. Si el ciclo ya ha superado los 40 ms, no se guarda y se aligera el peor caso
        if (exceededTimeLimit()) {
            pruneWorstCase();
            return;
        }

        int newScore = getCaseScore(bCase);

        // 2. Filtro preventivo por utilidad mínima (< 150 puntos)
        if (newScore < MIN_SCORE_THRESHOLD) {
            return;
        }

        Collection<CBRCase> existingCases = caseBase.getCases();

        // 3. Comprobación de redundancia competitiva (similitud >= 0.85)
        if (!existingCases.isEmpty() && simConfig != null) {
            CBRQuery query = new CBRQuery();
            query.setDescription(bCase.getDescription());

            Collection<RetrievalResult> eval = NNScoringMethod.evaluateSimilarity(existingCases, query, simConfig);

            // Comprobar tiempo tras la búsqueda lineal de similitud
            if (exceededTimeLimit()) {
                pruneWorstCase();
                return;
            }

            Collection<RetrievalResult> topK = SelectCases.selectTopKRR(eval, 1);

            if (!topK.isEmpty()) {
                RetrievalResult mostSimilar = topK.iterator().next();
                if (mostSimilar.getEval() >= SIMILARITY_THRESHOLD) {
                    CBRCase existingCase = mostSimilar.get_case();
                    int existingScore = getCaseScore(existingCase);

                    // Solo sustituye al existente si el caso nuevo ha conseguido más puntos
                    if (newScore > existingScore) {
                        caseBase.forgetCases(Collections.singletonList(existingCase));
                        StoreCasesMethod.storeCase(caseBase, bCase);
                    }
                    return;
                }
            }
        }

        // 4. Control de capacidad Top-N (máximo 1000 casos)
        while (caseBase.getCases().size() >= MAX_CASES) {
            CBRCase worstCase = findWorstCase(caseBase.getCases());
            if (worstCase == null) {
                break;
            }
            if (newScore <= getCaseScore(worstCase)) {
                return;
            }
            caseBase.forgetCases(Collections.singletonList(worstCase));
        }

        // 5. Última verificación antes de insertar en memoria
        if (exceededTimeLimit()) {
            return;
        }

        StoreCasesMethod.storeCase(caseBase, bCase);
    }

    /** Devuelve true si la decisión actual ya ha alcanzado o superado los 40 ms. */
    private boolean exceededTimeLimit() {
        double elapsedMs = (System.nanoTime() - decisionStartNanos) / 1_000_000.0;
        return elapsedMs >= MAX_DECISION_TIME_MS;
    }

    /** Elimina el caso con peor puntuación si la base tarda demasiado en recorrerse. */
    private void pruneWorstCase() {
        Collection<CBRCase> cases = caseBase.getCases();
        if (cases.isEmpty()) {
            return;
        }
        CBRCase worst = findWorstCase(cases);
        if (worst != null) {
            caseBase.forgetCases(Collections.singletonList(worst));
        }
    }

    /** Devuelve el caso con menor puntuación almacenada en la base. */
    private CBRCase findWorstCase(Collection<CBRCase> cases) {
        CBRCase worst = null;
        int minScore = Integer.MAX_VALUE;

        for (CBRCase c : cases) {
            int score = getCaseScore(c);
            if (score < minScore) {
                minScore = score;
                worst = c;
            }
        }
        return worst;
    }

    private int getCaseScore(CBRCase c) {
        MsPacManResult result = (MsPacManResult) c.getResult();
        return (result != null && result.getScore() != null) ? result.getScore() : 0;
    }

    /** Al acabar la partida, cada caso pendiente en el búfer se evalúa con su propio margen de 40 ms. */
    public void close() {
        for (CBRCase oldCase : buffer) {
            this.decisionStartNanos = System.nanoTime();
            reviseCase(oldCase);
            retainCase(oldCase);
        }
        buffer.removeAllElements();
    }

    public int getPendingCases() {
        return buffer.size();
    }
}