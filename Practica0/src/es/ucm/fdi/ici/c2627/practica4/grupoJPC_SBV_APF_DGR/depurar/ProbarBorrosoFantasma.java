package es.ucm.fdi.ici.c2627.practica4.grupoJPC_SBV_APF_DGR.depurar;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import net.sourceforge.jFuzzyLogic.FIS;
import net.sourceforge.jFuzzyLogic.FunctionBlock;
import net.sourceforge.jFuzzyLogic.rule.Rule;
import net.sourceforge.jFuzzyLogic.rule.Variable;

/**
 * Prueba los .fcl de los fantasmas (v4 y v5) sin jugar: se escriben a mano los valores de las
 * entradas y se mira qué salida gana, como hace el MaxActionSelector.
 * Cada versión tiene sus propias entradas, así que cada caso solo dice QUÉ CAMBIA respecto a
 * los valores por defecto ("difCercano=12"): no hay orden de argumentos que equivocar.
 * Un empate exacto entre dos salidas se muestra como "a|b" y cuenta como MAL.
 */
public class ProbarBorrosoFantasma {

    static final String CARPETA = System.getProperty("fcl.dir",
            "src/es/ucm/fdi/ici/c2627/practica4/grupoJPC_SBV_APF_DGR/");
    // Cualquier orden y cualquier número de versiones: v4 (con 'ranking') y v5 (con 'difCercano') se reconocen solas
    static final String[] VERSIONES = { "GhostsRolesFuzzyv4.fcl", "GhostsRolesFuzzyv5.fcl" };
    static final String BLOQUE = "Ghost";
    static final double EPS = 1e-6;       // dos salidas a menos de EPS: empate

    static int fallos = 0;

    public static void main(String[] args) {
        int fallosTotales = 0;
        for (int v = 0; v < VERSIONES.length; v++) {
            fallos = 0;
            String ruta = CARPETA + VERSIONES[v];
            FIS fis = FIS.load(ruta, true);        // true: si hay un error de sintaxis, lo dice
            if (fis == null) { System.out.println("No encuentro " + ruta); fallosTotales++; continue; }
            FunctionBlock fb = fis.getFunctionBlock(BLOQUE);
            if (fb == null) { System.out.println("El FCL no tiene el bloque " + BLOQUE); fallosTotales++; continue; }

            System.out.println("==================== " + VERSIONES[v] + " ====================");
            // Los casos se eligen por lo que declara el .fcl, no por su posición en VERSIONES
            if (fb.getVariable("difCercano") != null) probarV5(fb, defectoV5());
            else if (fb.getVariable("ranking") != null) probarV4(fb, defectoV4());
            else { System.out.println("No reconozco las entradas de " + VERSIONES[v] + " (ni difCercano ni ranking)"); fallos++; }
            System.out.println(fallos == 0 ? "\nTodos los casos bien en " + VERSIONES[v] + ".\n"
                                           : "\n" + fallos + " casos MAL en " + VERSIONES[v] + ".\n");
            fallosTotales += fallos;
        }
        System.out.println(fallosTotales == 0 ? "TODO BIEN." : fallosTotales + " casos MAL en total.");
    }

    // ---- valores por defecto: libre, no comestible, nada especial ------------------------------

    static Map<String, Double> defectoV4() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("distPacman", 100.0); m.put("tiempoComestible", 0.0); m.put("distPPMsPacman", 150.0);
        m.put("ventajaPP", 0.0); m.put("ranking", 0.0); m.put("distAliado", 300.0);
        m.put("numPills", 150.0); m.put("numPP", 4.0);
        return m;
    }

    static Map<String, Double> defectoV5() {
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("distPacman", 100.0); m.put("tiempoComestible", 0.0); m.put("distPPMsPacman", 150.0);
        m.put("ventajaPP", 0.0); m.put("difCercano", 0.0); m.put("distAliado", 300.0);
        m.put("numPills", 150.0); m.put("numPP", 4.0);
        return m;
    }

    // ---- v4 (roles por ranking) ----------------------------------------------------------------

    static void probarV4(FunctionBlock fb, Map<String, Double> d) {
        caso(fb, d, "R1: comestible y pacman en panico",        "huir_seguro",       "distPacman=20", "tiempoComestible=100");
        caso(fb, d, "R2: comestible y pacman a dist media",     "huir_disperso",     "tiempoComestible=100");
        caso(fb, d, "R3: poco comestible y pacman lejos",       "perseguir",         "distPacman=250", "tiempoComestible=10");
        caso(fb, d, "R4: mucho comestible y pacman lejos",      "huir_disperso",     "distPacman=250", "tiempoComestible=100");
        caso(fb, d, "R5: pacman pegada a PP sin ventaja",       "huir_seguro",       "distPPMsPacman=10");
        caso(fb, d, "R6: pacman cerca de PP con ventaja",       "cortar_pp",         "distPPMsPacman=40", "ventajaPP=1");
        caso(fb, d, "R7: pocas pills y cero PP",                "perseguir",         "ranking=2", "numPills=10", "numPP=0");
        caso(fb, d, "R8: dist media y aliado cerca -> cerco",   "cerco",             "distAliado=20");
        caso(fb, d, "R9: primero en ranking",                   "perseguir",         "ranking=0");
        caso(fb, d, "R10: segundo en ranking",                  "interceptar_cruce", "ranking=1");
        caso(fb, d, "R11: tercero en ranking",                  "emboscar",          "ranking=2");
        caso(fb, d, "R12: cuarto en ranking y quedan PP",       "guardia_pp",        "ranking=3");
        caso(fb, d, "R13: cuarto en ranking y cero PP",         "cerco",             "ranking=3", "numPP=0");
    }

    // ---- v5 (roles por difCercano) -------------------------------------------------------------

    static void probarV5(FunctionBlock fb, Map<String, Double> d) {
        System.out.println("-- emergencias (las mismas que en v4)");
        caso(fb, d, "comestible y pacman en panico",            "huir_seguro",       "distPacman=20", "tiempoComestible=100");
        caso(fb, d, "comestible y pacman a dist media",         "huir_disperso",     "tiempoComestible=100");
        caso(fb, d, "poco comestible y pacman lejos",           "perseguir",         "distPacman=250", "tiempoComestible=10");
        caso(fb, d, "mucho comestible y pacman lejos",          "huir_disperso",     "distPacman=250", "tiempoComestible=100");
        caso(fb, d, "pacman pegada a PP sin ventaja",           "huir_seguro",       "distPPMsPacman=10", "difCercano=20");
        caso(fb, d, "pacman cerca de PP con ventaja",           "cortar_pp",         "distPPMsPacman=40", "ventajaPP=1", "difCercano=20");
        caso(fb, d, "ventaja pero PP lejos: manda el rol",      "perseguir",         "ventajaPP=1");
        caso(fb, d, "pocas pills y cero PP (aunque lejos)",     "perseguir",         "numPills=10", "numPP=0", "difCercano=40");

        System.out.println("-- cerco (nivel algo) frente a los roles");
        caso(fb, d, "dist media y aliado a 20: cerco",          "cerco",             "distAliado=20", "difCercano=20");
        caso(fb, d, "aliado a 95: ya no cierra cerco",          "interceptar_cruce", "distAliado=95", "difCercano=20");
        caso(fb, d, "aliado a 250: manda el rol",               "interceptar_cruce", "distAliado=250", "difCercano=20");

        System.out.println("-- roles por difCercano (libre, no comestible)");
        caso(fb, d, "soy el más cercano (0)",                   "perseguir",         "difCercano=0");
        caso(fb, d, "a 20 pasos, el más cercano",               "perseguir",         "distPacman=20", "difCercano=0", "distAliado=25");
        caso(fb, d, "a 21 pasos, el más cercano a 20 (1)",      "perseguir",         "distPacman=21", "difCercano=1", "distAliado=20");
        caso(fb, d, "5 pasos más lejos",                        "perseguir",         "difCercano=5");
        caso(fb, d, "8 pasos más lejos",                        "perseguir",         "difCercano=8");
        caso(fb, d, "12 pasos más lejos",                       "interceptar_cruce", "difCercano=12");
        caso(fb, d, "18 pasos más lejos",                       "interceptar_cruce", "difCercano=18");
        caso(fb, d, "25 pasos más lejos",                       "interceptar_cruce", "difCercano=25");
        caso(fb, d, "30 pasos más lejos",                       "emboscar",          "difCercano=30");
        caso(fb, d, "45 pasos más lejos",                       "emboscar",          "difCercano=45");
        caso(fb, d, "60 pasos más lejos (tope)",                "emboscar",          "difCercano=60");

        continuidad(fb, d);
        curvaDifCercano(fb, d);

        System.out.println("\ndistAliado (dist media, libre, difCercano=20)  salidas → gana");
        for (int x = 0; x <= 150; x += 10) {
            evaluar(fb, d, "distAliado=" + x, "difCercano=20");
            System.out.printf("%5d   %s → %s%n", x, salidas(fb), gana(fb));
        }
    }

    /** Lo que pedía la corrección: sin saltos. De 0 a 60 el ganador debe ser perseguir → interceptar_cruce → emboscar, una sola vez cada uno. */
    static void continuidad(FunctionBlock fb, Map<String, Double> d) {
        String[] orden = { "perseguir", "interceptar_cruce", "emboscar" };
        int fase = 0, cambios = 0;
        boolean bien = true;
        StringBuilder cruces = new StringBuilder();
        String anterior = null;
        for (int x = 0; x <= 60; x++) {
            evaluar(fb, d, "difCercano=" + x);
            String g = gana(fb);
            if (anterior != null && !g.equals(anterior)) {
                cambios++;
                cruces.append(String.format(" %s→%s en %d;", anterior, g, x));
                if (fase + 1 < orden.length && g.equals(orden[fase + 1])) fase++; else bien = false;
            } else if (anterior == null && !g.equals(orden[0])) bien = false;
            anterior = g;
        }
        if (cambios != 2) bien = false;
        if (!bien) fallos++;
        System.out.printf("%s  continuidad de roles 0..60: %d cambios de ganador:%s%n",
                bien ? "BIEN" : "MAL ", cambios, cruces);
    }

    static void curvaDifCercano(FunctionBlock fb, Map<String, Double> d) {
        System.out.println("\ndifCercano (libre)  salidas → gana");
        for (int x = 0; x <= 60; x += 5) {
            evaluar(fb, d, "difCercano=" + x);
            System.out.printf("%5d   %s → %s%n", x, salidas(fb), gana(fb));
        }
    }

    // ---- utilidades ---------------------------------------------------------------------------

    /** cambios: "nombre=valor" sobre los valores por defecto de la versión. */
    static void caso(FunctionBlock fb, Map<String, Double> porDefecto, String nombre, String esperada, String... cambios) {
        evaluar(fb, porDefecto, cambios);
        String gana = gana(fb);
        StringBuilder activas = new StringBuilder();
        for (Rule r : fb.getRuleBlocks().values().iterator().next().getRules())
            if (r.getDegreeOfSupport() > 0) activas.append(String.format(" R%s:%.2f", r.getName(), r.getDegreeOfSupport()));

        boolean bien = gana.equals(esperada);
        if (!bien) fallos++;
        System.out.printf("%s  %-46s gana %-18s (esperaba %s)%n      salidas: %s%n      reglas: %s%n",
                bien ? "BIEN" : "MAL ", nombre, gana, esperada, salidas(fb), activas);
    }

    static void evaluar(FunctionBlock fb, Map<String, Double> porDefecto, String... cambios) {
        Map<String, Double> valores = new LinkedHashMap<>(porDefecto);
        for (String c : cambios) {
            String[] p = c.split("=");
            if (!valores.containsKey(p[0]))
                throw new IllegalArgumentException("Entrada desconocida en esta versión: " + p[0]);
            valores.put(p[0], Double.parseDouble(p[1]));
        }
        for (Map.Entry<String, Double> e : valores.entrySet()) {      // todas las entradas, cada vez
            if (fb.getVariable(e.getKey()) == null)
                throw new IllegalStateException("El FCL no declara la entrada " + e.getKey());
            fb.setVariable(e.getKey(), e.getValue());
        }
        fb.evaluate();
    }

    /** La salida más alta, como el MaxActionSelector. Si hay empate exacto devuelve "a|b" (cuenta como MAL). */
    static String gana(FunctionBlock fb) {
        double max = 0;
        for (Variable v : fb.getVariables().values())
            if (v.isOutput() && v.getLatestDefuzzifiedValue() > max) max = v.getLatestDefuzzifiedValue();
        if (max <= 0) return "(ninguna)";
        StringBuilder sb = new StringBuilder();
        for (Variable v : new TreeMap<>(fb.getVariables()).values())
            if (v.isOutput() && v.getLatestDefuzzifiedValue() >= max - EPS)
                sb.append(sb.length() > 0 ? "|" : "").append(v.getName());
        return sb.toString();
    }

    static String salidas(FunctionBlock fb) {
        StringBuilder sb = new StringBuilder();
        for (Variable v : new TreeMap<>(fb.getVariables()).values())
            if (v.isOutput() && v.getLatestDefuzzifiedValue() > 0)
                sb.append(String.format("%s=%.3f ", v.getName(), v.getLatestDefuzzifiedValue()));
        return sb.toString().trim();
    }
}