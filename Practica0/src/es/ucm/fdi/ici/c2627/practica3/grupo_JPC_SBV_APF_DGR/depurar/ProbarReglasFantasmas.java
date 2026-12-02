package es.ucm.fdi.ici.c2627.practica3.grupo_JPC_SBV_APF_DGR.depurar;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jess.Fact;
import jess.JessException;
import jess.Rete;

/**
 * Prueba las reglas de los fantasmas sin jugar: se escribe una situación a mano,
 * como hechos (YO, MSPACMAN, FANTASMA...), y se mira qué ACTION gana.
 * Cada caso es una pregunta con su respuesta esperada.
 *
 * Ojo: todos los fantasmas usan las mismas reglas; lo único que cambia entre ellos
 * es el hecho (YO (nombre X)). Aquí "yo" es siempre BLINKY y los demás son rivales/compañeros.
 *
 * Sin argumentos prueba las versiones 2, 3, 4 y 5 una detrás de otra; con argumentos,
 * solo las indicadas (por ejemplo: 4 5).
 * Gana la ACTION de mayor prioridad (no depende de que exista seleccionar-mejor-accion).
 */
public class ProbarReglasFantasmas {

    // AJUSTAD esta línea a donde estén vuestros .clp en el classpath
    static final String RUTA = "es/ucm/fdi/ici/c2627/practica3/grupo_JPC_SBV_APF_DGR/";

    static final boolean VERBOSO = false;                // true: Jess escribe cada regla que dispara

    // Qué reglas tiene la versión que se prueba (se rellenan en configurar())
    static String FICHERO;
    static boolean CON_CARCEL;               // v2, v3: accionCarcel (en v4+ se quitó)
    static boolean CON_CERCO_Y_CORTAR_PP;    // v3: R5 cortarCaminoPP y R6 cerrarCerco
    static boolean CON_G2C_Y_FINAL_SIN_PP;   // comestibleSeguro y finalSinPP (v2 en adelante)
    static boolean CON_VIGILAR_Y_CAZA;       // v4+: R5 vigilarUltimasPP y R6 aprovecharCaza
    static boolean CON_EMBOSCADOR_CRUCE;     // v5: el emboscador usa (salidaPacman N) y el slot cruce

    static int fallos = 0;

    static void configurar(int version) {
        FICHERO = "GhostsRolesv" + version + ".clp";
        CON_CARCEL = version <= 3;
        CON_CERCO_Y_CORTAR_PP = version == 3;
        CON_G2C_Y_FINAL_SIN_PP = true;
        CON_VIGILAR_Y_CAZA = version >= 4;
        CON_EMBOSCADOR_CRUCE = version >= 5;
    }

    public static void main(String[] args) throws JessException {
        int[] versiones = {2, 3, 4, 5};
        if (args.length > 0) {
            versiones = new int[args.length];
            for (int i = 0; i < args.length; i++) versiones[i] = Integer.parseInt(args[i]);
        }
        for (int v : versiones) probar(v);
        System.out.println(fallos == 0 ? "\n=== TODO BIEN en todas las versiones." : "\n=== " + fallos + " casos MAL en total.");
    }

    static void probar(int version) throws JessException {
        configurar(version);
        int fallosAntes = fallos;
        Rete jess = new Rete();
        jess.batch(RUTA + FICHERO);
        if (VERBOSO) jess.eval("(watch rules)");

        System.out.println("\n=========================== " + FICHERO);

        // ---- Roles (distancias >= 200 para que el cerco no interfiera) -----------------
        caso(jess, "Acosador: el mas cercano", "BLINKY", "perseguir",
                fantasma("BLINKY", "distPacman 50"),
                fantasma("PINKY", "distPacman 100"),
                fantasma("INKY", "distPacman 100"),
                fantasma("SUE", "distPacman 100"),
                mspacman());

        caso(jess, "Bloqueador: hay uno mas cerca", "BLINKY", "interceptar",
                fantasma("BLINKY", "distPacman 250"),
                fantasma("PINKY", "distPacman 100"),
                mspacman());

        caso(jess, "Emboscador: hay dos mas cerca", "BLINKY", "emboscar",
                fantasma("BLINKY", "distPacman 250"),
                fantasma("PINKY", "distPacman 100"),
                fantasma("INKY", "distPacman 120"),
                mspacman(),
                SALIDA);   // el hecho (salidaPacman N) lo genera GhostsInput; en v2-v4 se ignora

        caso(jess, "Dispersor: hay tres mas cerca", "BLINKY", "patrullar",
                fantasma("BLINKY", "distPacman 300"),
                fantasma("PINKY", "distPacman 100"),
                fantasma("INKY", "distPacman 120"),
                fantasma("SUE", "distPacman 150"),
                mspacman());

        // ---- Estados criticos ------------------------------------------------------------
        if (CON_CARCEL) {
            caso(jess, "Carcel", "BLINKY", "salir_carcel",
                    fantasma("BLINKY", "enCarcel true", "distPacman 1000"),
                    fantasma("PINKY", "distPacman 100"),
                    mspacman());
        } else {
            // v4+: sin accionCarcel, un fantasma en la carcel no propone nada (el motor ni lo consulta)
            caso(jess, "Carcel: sin regla, no propone ninguna accion", "BLINKY", NINGUNA,
                    fantasma("BLINKY", "enCarcel true", "distPacman 1000"),
                    fantasma("PINKY", "distPacman 100"),
                    mspacman());
        }

        caso(jess, "Comestible muy cerca: huir", "BLINKY", "huir",
                fantasma("BLINKY", "comestible true", "tiempoComestible 100", "distPacman 20"),
                mspacman());

        caso(jess, "Comestible a media distancia: huir disperso", "BLINKY", "huir_disperso",
                fantasma("BLINKY", "comestible true", "tiempoComestible 100", "distPacman 60"),
                mspacman());

        caso(jess, "Ms. Pac-Man junto a PPill: no acercarse", "BLINKY", "huir",
                fantasma("BLINKY", "distPacman 50"),
                fantasma("PINKY", "distPacman 100"),
                mspacman("distPPill 10"));

        // ---- Reglas de v2 en adelante ----------------------------------------------------------
        if (CON_G2C_Y_FINAL_SIN_PP) {
            caso(jess, "Comestible seguro: perseguir (G2c)", "BLINKY", "perseguir",
                    fantasma("BLINKY", "comestible true", "tiempoComestible 20", "distPacman 150"),
                    mspacman());

            caso(jess, "Fase final sin PP: presion total", "BLINKY", "perseguir",
                    fantasma("BLINKY", "distPacman 250"),
                    fantasma("PINKY", "distPacman 100"),
                    mspacman("numPP 0", "numPills 10"));
        }

        // Con pocas pildoras y PP: en v2/v3 manda el rol; en v4+ la PP la vigila el mas cercano a ella
        // (aqui BLINKY y PINKY empatan a 1000 en distMejorPP, asi que BLINKY vigila)
        caso(jess, "Pocas pildoras pero quedan PP", "BLINKY", CON_VIGILAR_Y_CAZA ? "vigilar_pp" : "interceptar",
                fantasma("BLINKY", "distPacman 250"),
                fantasma("PINKY", "distPacman 100"),
                mspacman("numPP 2", "numPills 10"));

        // ---- Reglas de v3 ------------------------------------------------------------------------
        if (CON_CERCO_Y_CORTAR_PP) {
            caso(jess, "Cerco (25) le gana al bloqueador (20)", "BLINKY", "cerco",
                    fantasma("BLINKY", "distPacman 150"),
                    fantasma("PINKY", "distPacman 100"),
                    mspacman());

            caso(jess, "Sin compañeros cerca: no hay cerco", "BLINKY", "perseguir",
                    fantasma("BLINKY", "distPacman 150"),
                    fantasma("PINKY", "distPacman 300"),
                    mspacman());

            caso(jess, "Cortar camino a la PP", "BLINKY", "cortar_pp",
                    fantasma("BLINKY", "distPacman 250", "distMejorPP 40"),
                    fantasma("PINKY", "distPacman 100"),
                    mspacman("distPPill 100"));

            caso(jess, "No corto si otro esta mas cerca de la PP", "BLINKY", "interceptar",
                    fantasma("BLINKY", "distPacman 250", "distMejorPP 40"),
                    fantasma("PINKY", "distPacman 100", "distMejorPP 30"),
                    mspacman("distPPill 100"));

            caso(jess, "Ms. Pac-Man casi en la PP: G3 (40) manda sobre cortar_pp (38)", "BLINKY", "huir",
                    fantasma("BLINKY", "distPacman 50", "distMejorPP 5"),
                    fantasma("PINKY", "distPacman 100"),
                    mspacman("distPPill 10"));
        }

        // ---- Reglas nuevas de v4: R5 vigilarUltimasPP y R6 aprovecharCaza ---------------------
        if (CON_VIGILAR_Y_CAZA) {
            // R5
            caso(jess, "R5 vigilar PP: pocas pildoras, soy el mas cercano a la PP", "BLINKY", "vigilar_pp",
                    fantasma("BLINKY", "distPacman 50", "distMejorPP 30"),
                    fantasma("PINKY", "distPacman 100", "distMejorPP 90"),
                    fantasma("INKY", "distPacman 100", "distMejorPP 120"),
                    fantasma("SUE", "distPacman 100", "distMejorPP 130"),
                    mspacman("numPP 2", "numPills 45"));

            caso(jess, "R5: otro esta mas cerca de la PP, yo sigo mi rol (acosador)", "BLINKY", "perseguir",
                    fantasma("BLINKY", "distPacman 50", "distMejorPP 90"),
                    fantasma("PINKY", "distPacman 100", "distMejorPP 30"),
                    fantasma("INKY", "distPacman 100"),
                    fantasma("SUE", "distPacman 100"),
                    mspacman("numPP 2", "numPills 45"));

            caso(jess, "R5: aun quedan muchas pildoras, no se vigila", "BLINKY", "perseguir",
                    fantasma("BLINKY", "distPacman 50", "distMejorPP 30"),
                    fantasma("PINKY", "distPacman 100", "distMejorPP 90"),
                    mspacman("numPP 2", "numPills 100"));

            caso(jess, "R5: no queda ninguna PP, no hay nada que vigilar", "BLINKY", "perseguir",
                    fantasma("BLINKY", "distPacman 50", "distMejorPP 30"),
                    fantasma("PINKY", "distPacman 100", "distMejorPP 90"),
                    mspacman("numPP 0", "numPills 45"));

            caso(jess, "R5 (36) pierde contra G3 (40): ella ya esta junto a la PP", "BLINKY", "huir",
                    fantasma("BLINKY", "distPacman 50", "distMejorPP 30"),
                    fantasma("PINKY", "distPacman 100", "distMejorPP 90"),
                    mspacman("numPP 2", "numPills 45", "distPPill 10"));

            // R6
            caso(jess, "R6 aprovechar caza: un companero comestible, ataco (33 > bloqueador 20)", "BLINKY", "perseguir",
                    fantasma("BLINKY", "distPacman 250"),
                    fantasma("PINKY", "comestible true", "tiempoComestible 100", "distPacman 50"),
                    fantasma("INKY", "distPacman 100"),
                    mspacman());

            caso(jess, "R6: el comestible esta en la carcel, ella no lo caza: sigo mi rol", "BLINKY", "interceptar",
                    fantasma("BLINKY", "distPacman 250"),
                    fantasma("PINKY", "comestible true", "tiempoComestible 100", "enCarcel true", "distPacman 1000"),
                    fantasma("INKY", "distPacman 100"),
                    mspacman());

            caso(jess, "R6: yo tambien soy comestible, huyo (50) en vez de atacar", "BLINKY", "huir",
                    fantasma("BLINKY", "comestible true", "tiempoComestible 100", "distPacman 20"),
                    fantasma("PINKY", "comestible true", "tiempoComestible 100", "distPacman 50"),
                    mspacman());

            caso(jess, "R6 (33) pierde contra G3 (40): ella esta junto a una PP", "BLINKY", "huir",
                    fantasma("BLINKY", "distPacman 250"),
                    fantasma("PINKY", "comestible true", "tiempoComestible 100", "distPacman 50"),
                    fantasma("INKY", "distPacman 100"),
                    mspacman("distPPill 10"));
        }

        // ---- Cambio de v5: el emboscador lleva el cruce como parametro -----------------------------
        if (CON_EMBOSCADOR_CRUCE) {
            casoCruce(jess, "v5 emboscador: el ACTION lleva el cruce que calculo el Input", "BLINKY", "emboscar", 217,
                    fantasma("BLINKY", "distPacman 250"),
                    fantasma("PINKY", "distPacman 100"),
                    fantasma("INKY", "distPacman 120"),
                    mspacman(),
                    "(salidaPacman 217)");

            casoCruce(jess, "v5 emboscador: otro cruce, otro parametro", "BLINKY", "emboscar", 42,
                    fantasma("BLINKY", "distPacman 250"),
                    fantasma("PINKY", "distPacman 100"),
                    fantasma("INKY", "distPacman 120"),
                    mspacman(),
                    "(salidaPacman 42)");

            // Sin el hecho del Input la regla no puede disparar (el emboscador no propone nada)
            caso(jess, "v5 emboscador: sin (salidaPacman) no hay accion", "BLINKY", NINGUNA,
                    fantasma("BLINKY", "distPacman 250"),
                    fantasma("PINKY", "distPacman 100"),
                    fantasma("INKY", "distPacman 120"),
                    mspacman());
        }

        System.out.println(fallos == fallosAntes ? "\n" + FICHERO + ": todos los casos bien."
                : "\n" + FICHERO + ": " + (fallos - fallosAntes) + " casos MAL.");
    }

    // ---- construcción de hechos ---------------------------------------------------------------

    static final String NINGUNA = "(ninguna)";
    static final String SALIDA = "(salidaPacman 217)";

    /** Un fantasma por defecto: libre, no comestible, lejos de todo. */
    static String fantasma(String nombre, String... cambios) {
        Map<String, String> slots = new LinkedHashMap<>();
        slots.put("nombre", nombre);
        slots.put("comestible", "false");
        slots.put("tiempoComestible", "0");
        slots.put("enCarcel", "false");
        slots.put("distPacman", "100");
        slots.put("distMejorPP", "1000");
        return hecho("FANTASMA", slots, cambios);
    }

    /** Ms. Pac-Man por defecto: PP lejos, quedan 2 PP y muchas pildoras. */
    static String mspacman(String... cambios) {
        Map<String, String> slots = new LinkedHashMap<>();
        slots.put("distPPill", "1000");
        slots.put("numPP", "2");
        slots.put("numPills", "100");
        return hecho("MSPACMAN", slots, cambios);
    }

    static String hecho(String plantilla, Map<String, String> slots, String... cambios) {
        for (String cambio : cambios) {
            String[] partes = cambio.split(" ");
            if (!slots.containsKey(partes[0])) throw new IllegalArgumentException("Slot desconocido: " + partes[0]);
            slots.put(partes[0], partes[1]);
        }
        StringBuilder hecho = new StringBuilder("(" + plantilla);
        slots.forEach((slot, valor) -> hecho.append(" (").append(slot).append(' ').append(valor).append(')'));
        return hecho.append(')').toString();
    }

    // ---- ejecución de un caso ---------------------------------------------------------------------

    static void caso(Rete jess, String nombre, String yo, String esperada, String... hechos) throws JessException {
        ejecutar(jess, nombre, yo, esperada, null, hechos);
    }

    /** Como caso(), y además comprueba que la ACTION ganadora lleva (cruce esperadoCruce). */
    static void casoCruce(Rete jess, String nombre, String yo, String esperada, int esperadoCruce, String... hechos)
            throws JessException {
        ejecutar(jess, nombre, yo, esperada, esperadoCruce, hechos);
    }

    static void ejecutar(Rete jess, String nombre, String yo, String esperada, Integer esperadoCruce, String... hechos)
            throws JessException {
        System.out.println("\n--- " + nombre);
        jess.reset();
        jess.assertString("(YO (nombre " + yo + "))");
        for (String h : hechos) jess.assertString(h);
        jess.run();

        // Se elige la ACTION de mayor prioridad (en v4+ ya no hay regla de limpieza).
        // Si hay varias con la misma prioridad máxima es un empate y cuenta como fallo.
        int mejor = Integer.MIN_VALUE;
        Set<String> ganadoras = new LinkedHashSet<>();
        List<String> todas = new ArrayList<>();
        Fact factGanadora = null;
        for (Iterator<?> it = jess.listFacts(); it.hasNext(); ) {
            Fact f = (Fact) it.next();
            if (!f.getName().equals("MAIN::ACTION")) continue;
            int p = f.getSlotValue("priority").intValue(null);
            String id = f.getSlotValue("id").toString();
            todas.add(id + "(" + p + ")");
            if (p > mejor) { mejor = p; ganadoras.clear(); ganadoras.add(id); factGanadora = f; }
            else if (p == mejor) ganadoras.add(id);
        }

        String gana = ganadoras.isEmpty() ? NINGUNA : String.join(" / ", ganadoras);
        boolean bien = esperada.equals(NINGUNA) ? ganadoras.isEmpty()
                                                : ganadoras.size() == 1 && ganadoras.contains(esperada);

        String detalleCruce = "";
        if (bien && esperadoCruce != null) {
            int cruce = factGanadora.getSlotValue("cruce").intValue(null);
            if (cruce != esperadoCruce) bien = false;
            detalleCruce = "   cruce=" + cruce + " (esperaba " + esperadoCruce + ")";
        }

        if (!bien) fallos++;
        System.out.printf("%s  gana %s, esperaba %s%s%s%n", bien ? "BIEN" : "MAL ", gana, esperada, detalleCruce,
                ganadoras.size() > 1 ? "   <-- EMPATE de prioridad" : "");
        if (!bien) System.out.println("      ACTION que quedaron: " + todas);
    }
}