# **Diario Práctica 4 Grupo JPC\_SBV\_APF\_DGR**

Integrantes:Juan Paredes Cruz, Sergio Barbas Vázquez, Adrián Prieto Fernández y Diego González del Castillo Ramírez de Arellano  
Versión a concurso: MsPacMan con mspacman-v4.clp y Ghosts con GhostsRolesv2.fcl.

#**MsPacMan**

# **Ghosts**
Uso de IA: sí, se ha usado la IA para adaptar lo que teníamos en la práctica anterior a esta, usando los siguientes prompts
1. "serías capaz de traducir una lógica para un controlador de fantasmas del juego ms pacman basada en un sistema de reglas a una lógica basada en razonamiento borroso?" -> El output de este prompt fue una ligera explicación de cómo adaptar un sistema de reglas a uno basado en lógica borrosa
2. "traduce ese sistema de reglas a un sistema basado en lógica difusa que siga la siguiente estructura:
FUNCTION_BLOCK Ghost
VAR_INPUT //pacman, en pasos de 0 a 150 y comestible con los turnos que quedan (0: no comestible)
pacman : REAL
comestible : REAL
END_VAR
VAR_OUTPUT
perseguir : REAL
huir : REAL
END_VAR
FUZZIFY pacman
TERM cerca := (0,1) (15,1) (35, 0):
TERM media := trian 20 45 70:
TERM lejos := (55, 0) (80, 1) (150, 1);
END_FUZZIFY" *Se le proporcionó el archivo GhostRolesV3.clp de la práctica 3" -> el output de este prompt fue la primera versión del modelo de lógica difusa, GhostRolesFuzzyv0
3. "esta es una de las acciones que usaba la lógica basada en reglas, cómo y por qué habría que modificarla para que se adapte a la lógica difusa" -> *se le proprcionó al LLM la clase de CercoAction de la practica3* el output de este prompt fue la versión de lógica difusa de la acción CercoAction, aunque sin incluir uno de los métodos de la clase Action,  junto con una explicación a cerca de cómo, aunque la lógica es correcta, es necesario modificar la clase para eliminar dependencias a Jess y el método de ParseFact que se usaban en las acciones de la práctica anterior para
4. "esta es la estructura que deben seguir todas las acciones de la lógica basada en razonamiento difuso, modifica la clase que acabas de arreglar para que se ajuste a este esquema: " *se le proporcionó al LLM la clase HuirAction que venía en el zip de la práctica 4* -> el output de este prompt fue una versión revisada de la clase CercoAction con los métodos de la clase Action ya bien implementados
5. "voy a pasarte siete clases más una a una, haz lo mismo para cada una de ellas y adáptalas para que funcionen con jfl y se ajusten al esquema que te acabo de proporcionar: " *este junto con los siguientes seis prompts son las acciones de los fantasmas que estaban incluidas en la práctca 3*
6. "a continuación te voy a proporcionar el controlador, modifícalo parra que incluya cada una de las clases que te acabo de proporcionar, además de la clase PerseguiAction, que ya tenía programada: " *se le proporcionó el controlador Ghosts que venía en el zip de la p4*
7. "por último, te voy a proporcionar la clase input de la que tiene que heredar la clase GhostInput para la lógica basada en razonamiento difuso, y la clase input que se usó con la lógica basada en reglas, para que ajustes la clase a las necesidades de la lógica difusa: " -> el output de este prompt fue la clase GhostInput, adaptada al uso de la lógica difusa

# **Métricas**

Medimos siempre con Comparar, contra los mismos rivales y con las mismas semillas, 300 partidas por rival:

* Rivales: los tres MsPacMan de la wiki
* Versión de partida: ghosts-v1 del ejemplo

Métricas que usamos:

* Media de puntos por partida y error típico.  
* Turnos por vida.  
* Fantasmas comidos por partida.  
* Se prueba que funcione correctamente con ProbarBorrosoFantasma.java.

# **Versión V1**
Mismas entradas, salidas y acciones que la v0. Cambia la base de reglas, que pasa de 12 a 14, y se añade un término (cercana) a distPPMsPacman.

Problema de la v0: Todas las reglas ponían su salida en mucho. Varias podían valer 1.0 a la vez (huir por Power Pill, cortar_pp, cerco y perseguir por ranking). En ese caso decidía el orden del array de acciones y no la lógica. Además, un fantasma comestible con mucho tiempo y lejos de Ms. Pac-Man no activaba ninguna regla, así que su acción era arbitraria.
 
Cambios:
- Tres niveles de prioridad. mucho para emergencias (cárcel, huida, cortar_pp, fin de comestible), algo para el cerco y poco para los roles. Con la defuzzificación COG, mucho da ≈8.2-8.7, algo da 5 y poco da ≈1.3-2. Funcionan como prioridades estrictas y desaparecen los empates.
- Hueco cerrado (regla 5 nueva). Comestible con mucho tiempo y lejos hace huir_disperso.
huir por Power Pill (regla 6). Exige ventajaPP IS no: solo huye si Ms. Pac-Man llega antes a la PP. Si llega antes el fantasma, corta.
- cortar_pp (regla 7). Exige que Ms. Pac-Man esté cerca de la PP, con el término nuevo cercana (60 a 100). Antes se disparaba con la PP a 250 nodos.
- Cuarto fantasma. patrullar solo si quedan PPs (regla 13). Sin PPs patrullar es aleatorio, así que hace cerco (regla 14 nueva).

**Tests**
== puntos: v1 frente a v0 (menos es mejor) ==
rival                        v0               v1         D   2·ET_D
Basico                2039 ± 47        2097 ± 50       +58      137  ruido
Intermedio           4935 ± 116       4947 ± 112       +12      324  ruido
Avanzado              7720 ± 98        7835 ± 96      +115      274  ruido
------------------------------------------------------------------------
MEDIA (3)             4898 ± 53        4959 ± 52       +62      149  ruido
v1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.


== turnos por vida: v1 frente a v0 (menos es mejor) ==
rival                        v0               v1         D   2·ET_D
Basico                 755 ± 56         575 ± 48      -180      147  mejor
Intermedio            2392 ± 80        1774 ± 72      -618      215  mejor
Avanzado              3119 ± 69        3065 ± 70       -54      197  ruido
------------------------------------------------------------------------
MEDIA (3)             2089 ± 40        1805 ± 37      -284      109  mejor


v1 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 1.
== fantasmas comidos: v1 frente a v0 (menos es mejor) ==
rival                        v0               v1         D   2·ET_D
Basico              1,92 ± 0,08      1,94 ± 0,09     +0,02     0,24  ruido
Intermedio          4,97 ± 0,16      5,07 ± 0,16     +0,10     0,45  ruido
Avanzado            9,40 ± 0,14      9,44 ± 0,14     +0,04     0,39  ruido
------------------------------------------------------------------------
MEDIA (3)           5,43 ± 0,07      5,48 ± 0,08     +0,05     0,21  ruido
v1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

Conclusión: la v1 mantiene los puntos y los fantasmas comidos (ruido en los tres rivales) y acaba con Ms. Pac-Man antes: −284 turnos por vida de media, con mejora clara contra Basico e Intermedio. Los puntos no mejoran, pero la jerarquía de prioridades hace el comportamiento predecible y medible.

Trazas v1:
[BLINKY] 50 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        1  RULE 2
        3  RULE 3
        0  RULE 4   <-- NUNCA
        0  RULE 5   <-- NUNCA
        2  RULE 6
        5  RULE 7
        0  RULE 8   <-- NUNCA
       33  RULE 9
       27  RULE 10
        8  RULE 11
        2  RULE 12
        9  RULE 13
        0  RULE 14   <-- NUNCA
[BLINKY] Veces que gana cada acción:
       28  BLINKY cerco
        5  BLINKY cortar_pp
        3  BLINKY huir
        3  BLINKY huir_disperso
       11  BLINKY perseguir
[PINKY] 40 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        1  RULE 2
        7  RULE 3
        0  RULE 4   <-- NUNCA
        0  RULE 5   <-- NUNCA
        1  RULE 6
        6  RULE 7
        0  RULE 8   <-- NUNCA
       31  RULE 9
        3  RULE 10
       10  RULE 11
       14  RULE 12
        5  RULE 13
        0  RULE 14   <-- NUNCA
[PINKY] Veces que gana cada acción:
       24  PINKY cerco
        6  PINKY cortar_pp
        2  PINKY huir
        7  PINKY huir_disperso
        1  PINKY perseguir
[INKY] 40 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        0  RULE 2   <-- NUNCA
        1  RULE 3
        0  RULE 4   <-- NUNCA
        0  RULE 5   <-- NUNCA
        2  RULE 6
        5  RULE 7
        0  RULE 8   <-- NUNCA
       26  RULE 9
       13  RULE 10
       17  RULE 11
        6  RULE 12
        3  RULE 13
        0  RULE 14   <-- NUNCA
[INKY] Veces que gana cada acción:
       22  INKY cerco
        5  INKY cortar_pp
        2  INKY huir
        1  INKY huir_disperso
        1  INKY interceptar
        9  INKY perseguir
[SUE] 31 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        0  RULE 2   <-- NUNCA
        7  RULE 3
        0  RULE 4   <-- NUNCA
        4  RULE 5
        2  RULE 6
        5  RULE 7
        0  RULE 8   <-- NUNCA
       14  RULE 9
       10  RULE 10
        5  RULE 11
        5  RULE 12
        4  RULE 13
        0  RULE 14   <-- NUNCA
[SUE] Veces que gana cada acción:
       11  SUE cerco
        5  SUE cortar_pp
        2  SUE huir
        7  SUE huir_disperso
        4  SUE interceptar
        2  SUE perseguir

# **Versión V2**
Mismas entradas, términos y niveles que la v1, mismo Input (GhostsInput). Cambia qué acción ejecutan 4 reglas. La v2 tiene 12 salidas y las 3 nuevas se registran en GhostsExt, que es como Ghosts con las acciones añadidas. Las acciones antiguas siguen declaradas y registradas para poder comparar.

Problema de la v1. Los niveles ordenaban bien las reglas, pero algunas acciones se movían mal:

- HuirAction huye en línea recta con getApproximateNextMoveAwayFromTarget y puede acabar en un callejón.
- InterceptarAction apunta 4 nodos en línea recta e ignora los cruces.
- PatrullarAction va a la PP más lejana del propio fantasma, sin objetivo táctico, o se mueve al azar.

Cambios:

- HuirSeguroAction (huir_seguro). Sustituye a huir en las reglas 2 (comestible en pánico) y 6 (peligro de PP). Para cada dirección mira el siguiente cruce, que es donde se decide en este motor, y calcula el margen distancia de Ms. Pac-Man al cruce − pasos que yo tardo. Penaliza los cruces donde ella llega antes y suma un bonus de separación respecto a otros comestibles.
- InterceptarCruceAction (interceptar_cruce). Sustituye a interceptar en la regla 11. Va al siguiente cruce de Ms. Pac-Man en su dirección actual solo si llega estrictamente antes que ella. Si no, persigue.
- GuardiaPPAction (guardia_pp). Sustituye a patrullar en la regla 13. Se coloca a menos de 4 pasos de la PP más cercana a Ms. Pac-Man y presiona desde ahí.

**Tests** 
== puntos: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico                2097 ± 50        2012 ± 46       -84      137  ruido
Intermedio           4947 ± 112       4639 ± 119      -307      327  ruido
Avanzado              7835 ± 96       7770 ± 107       -65      287  ruido
------------------------------------------------------------------------
MEDIA (3)             4959 ± 52        4807 ± 55      -152      152  mejor
v2 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.


== turnos por vida: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico                 575 ± 48         544 ± 44       -31      130  ruido
Intermedio            1774 ± 72        1669 ± 72      -105      203  ruido
Avanzado              3065 ± 70        2824 ± 75      -241      204  mejor
------------------------------------------------------------------------
MEDIA (3)             1805 ± 37        1679 ± 37      -126      105  mejor
v2 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.


== fantasmas comidos: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico              1,94 ± 0,09      1,82 ± 0,08     -0,12     0,23  ruido
Intermedio          5,07 ± 0,16      4,58 ± 0,16     -0,49     0,46  mejor
Avanzado            9,44 ± 0,14      9,65 ± 0,15     +0,21     0,40  ruido
------------------------------------------------------------------------
MEDIA (3)           5,48 ± 0,08      5,35 ± 0,08     -0,13     0,22  ruido
v2 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.


Conclusión: la v2 mejora en la media de puntos (−152) y de turnos por vida (−126). Es la mejor de las tres, pero con matices:

Puntos: la mejora en la media está justo en el límite (D = −152 y 2·ET_D = 152) y ningún rival por separado lo confirma. El efecto es pequeño y no concluyente.
Turnos por vida: la mejora es más clara. Contra Avanzado, el rival más difícil, acabamos con Ms. Pac-Man 241 turnos antes por vida.
Fantasmas comidos: no hay diferencia en la media. Solo mejora contra Intermedio (−0,49), y contra Avanzado sube ligeramente (+0,21, ruido). Esperábamos que huir_seguro redujera más los fantasmas comidos y no se ha visto con claridad.

La v1 no se distingue de la v0 en puntos, pero la v2 acumula una mejora pequeña sobre la v1 en puntos y turnos. Nos quedamos con la v2.

Trazas v2:
[BLINKY] 76 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        0  RULE 2   <-- NUNCA
        5  RULE 3
        0  RULE 4   <-- NUNCA
        0  RULE 5   <-- NUNCA
        1  RULE 6
        9  RULE 7
        0  RULE 8   <-- NUNCA
       58  RULE 9
       18  RULE 10
       19  RULE 11
       12  RULE 12
       22  RULE 13
        0  RULE 14   <-- NUNCA
[BLINKY] Veces que gana cada acción:
       51  BLINKY cerco
        9  BLINKY cortar_pp
        1  BLINKY huir
        5  BLINKY huir_disperso
        2  BLINKY interceptar
        1  BLINKY patrullar
        7  BLINKY perseguir
[PINKY] 62 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        0  RULE 2   <-- NUNCA
        4  RULE 3
        0  RULE 4   <-- NUNCA
        1  RULE 5
        0  RULE 6   <-- NUNCA
        4  RULE 7
        0  RULE 8   <-- NUNCA
       34  RULE 9
       22  RULE 10
       14  RULE 11
       13  RULE 12
        9  RULE 13
        0  RULE 14   <-- NUNCA
[PINKY] Veces que gana cada acción:
       30  PINKY cerco
        4  PINKY cortar_pp
        4  PINKY huir_disperso
        3  PINKY interceptar
       21  PINKY perseguir
[INKY] 70 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        0  RULE 2   <-- NUNCA
        0  RULE 3   <-- NUNCA
        0  RULE 4   <-- NUNCA
        0  RULE 5   <-- NUNCA
        0  RULE 6   <-- NUNCA
        1  RULE 7
        0  RULE 8   <-- NUNCA
       43  RULE 9
       26  RULE 10
       19  RULE 11
       18  RULE 12
        7  RULE 13
        0  RULE 14   <-- NUNCA
[INKY] Veces que gana cada acción:
       43  INKY cerco
        1  INKY cortar_pp
        2  INKY emboscar
        4  INKY interceptar
        1  INKY patrullar
       19  INKY perseguir
[SUE] 69 turnos. Turnos en que se activa cada regla:
        0  RULE 1   <-- NUNCA
        0  RULE 2   <-- NUNCA
        5  RULE 3
        0  RULE 4   <-- NUNCA
        0  RULE 5   <-- NUNCA
        1  RULE 6
        2  RULE 7
        0  RULE 8   <-- NUNCA
       51  RULE 9
        2  RULE 10
       39  RULE 11
       18  RULE 12
        5  RULE 13
        0  RULE 14   <-- NUNCA
[SUE] Veces que gana cada acción:
       48  SUE cerco
        2  SUE cortar_pp
        2  SUE emboscar
        1  SUE huir
        5  SUE huir_disperso
       10  SUE interceptar
        1  SUE perseguir

# 16/12/2026
Misión: *Fantasmas sin restos*

Se han eliminado la entrada correspondiente a el estado de dentro de la cárcel, así como las salidas que no se usaban, es decir: salir_carcel, interceptar, patrullar y huir. Con esto, se ha hecho una prueba con la versión 2, que ha dado estos resultados (en la tabla pone v0, pero es la versión 2):
300 partidas por versión y rival, semillas 1 a 300, comparando fantasmas.

== puntos: v3 frente a v0 (menos es mejor) ==
rival                        v0               v3         D   2·ET_D
Basico                2365 ± 70        2084 ± 50      -281      173  mejor
Intermedio            1854 ± 59       4385 ± 123     +2531      272  peor
Avanzado            10384 ± 174       8487 ± 127     -1897      431  mejor
------------------------------------------------------------------------
MEDIA (3)             4868 ± 65        4985 ± 61      +117      179  ruido
v3 es mejor contra 2 rivales, peor contra 1 y no se distingue contra 0.

== turnos por vida: v3 frente a v0 (menos es mejor) ==
rival                        v0               v3         D   2·ET_D
Basico                 800 ± 72         469 ± 39      -331      164  mejor
Intermedio            3829 ± 37        1708 ± 73     -2121      164  mejor
Avanzado              2819 ± 75        2917 ± 71       +98      208  ruido
------------------------------------------------------------------------
MEDIA (3)             2483 ± 37        1698 ± 36      -785      104  mejor
v3 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 1.

== fantasmas comidos: v3 frente a v0 (menos es mejor) ==
rival                        v0               v3         D   2·ET_D
Basico              2,71 ± 0,11      1,95 ± 0,09     -0,76     0,27  mejor
Intermedio          1,07 ± 0,09      4,40 ± 0,17     +3,33     0,39  peor
Avanzado           14,34 ± 0,25     10,84 ± 0,18     -3,51     0,61  mejor
------------------------------------------------------------------------
MEDIA (3)           6,04 ± 0,09      5,73 ± 0,09     -0,31     0,26  mejor
v3 es mejor contra 2 rivales, peor contra 1 y no se distingue contra 0.

Como se esperaba, el cambio no ha mejorado ni empeorado, simplemente ha resultado en ruido.

Misión: *Aliados cerca de verdad*
Se ha cambiado la variable amigosCercar por distAliado, ya que contar aliados libres a menos de 200 nodos, que era lo que hacía distAliado, activaba el término *varios* prácticamente siempre que quedaba otro fantasma fuera de la cárcel, haciendo que la acción *cerco* ganara por encima de los roles por defecto incluso con el aliado al otro lado del laberinto. Con esta nueva variable, se ha creado una nueva versión de la lógica difusa que implemente un criterio de distancias de tal forma que se clasifiquen según la siguiente lógica:
- *cerca* (0, 1) (35, 1) (60, 0): Hasta 35 pasos (1–2 pasillos de distancia) el aliado está en posición real de cerrar una salida mientras tú te aproximas (distPacman IS media); entre 35 y 60 pasos pierde pertenencia de forma progresiva.

- *media* trian 45 95 145: Está en el mismo sector del mapa (45–145 pasos), pero demasiado lejos para cerrar una pinza inmediata en este turno.

- *lejos* (120, 0) (160, 1) (300, 1): A partir de 120–160 pasos (o sin aliados libres disponibles) no hay coordinación posible

Una vez se ha implementado dicha lógica, se ha creado una nueva clase Input que sea capaz de leer esa información, y al realizar las pruebas han dado estos resultados:

BIEN  R1: comestible y pacman en panico            gana huir_seguro       (esperaba huir_seguro)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=8,7 interceptar_cruce=0,0 perseguir=0,0
      reglas:  R1:1,00
BIEN  R2: comestible y pacman a dist media         gana huir_disperso     (esperaba huir_disperso)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=8,7 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=0,0
      reglas:  R2:1,00
BIEN  R3: poco comestible y pacman lejos           gana perseguir         (esperaba perseguir)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=8,7
      reglas:  R3:1,00
BIEN  R4: mucho comestible y pacman lejos          gana huir_disperso     (esperaba huir_disperso)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=8,7 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=0,0
      reglas:  R4:1,00
BIEN  R5: pacman pegada a PP sin ventaja           gana huir_seguro       (esperaba huir_seguro)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=8,7 interceptar_cruce=0,0 perseguir=1,3
      reglas:  R5:1,00 R9:1,00
BIEN  R6: pacman cerca de PP con ventaja           gana cortar_pp         (esperaba cortar_pp)
      salidas: cerco=0,0 cortar_pp=8,7 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=1,3
      reglas:  R6:1,00 R9:1,00
BIEN  R7: pocas pills y cero PP                    gana perseguir         (esperaba perseguir)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=1,3 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=8,7
      reglas:  R7:1,00 R11:1,00
BIEN  R8: dist media y aliado cerca -> cerco       gana cerco             (esperaba cerco)
      salidas: cerco=5,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0
      reglas:  R8:0,86 R10:1,00
BIEN  R9: primero en ranking                       gana perseguir         (esperaba perseguir)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=1,3
      reglas:  R9:1,00
BIEN  R10: segundo en ranking                      gana interceptar_cruce (esperaba interceptar_cruce)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0
      reglas:  R10:1,00
BIEN  R11: tercero en ranking                      gana emboscar          (esperaba emboscar)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=1,3 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=0,0
      reglas:  R11:1,00
BIEN  R12: cuarto en ranking y quedan PP           gana guardia_pp        (esperaba guardia_pp)
      salidas: cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=1,3 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=0,0
      reglas:  R12:1,00
BIEN  R13: cuarto en ranking y cero PP             gana cerco             (esperaba cerco)
      salidas: cerco=1,3 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=0,0 perseguir=0,0
      reglas:  R13:1,00

distAliado  salidas -> gana
         0  cerco=5,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> cerco
        10  cerco=5,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> cerco
        20  cerco=5,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> cerco
        30  cerco=5,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> cerco
        40  cerco=5,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> cerco
        50  cerco=5,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> cerco
        60  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
        70  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
        80  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
        90  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
       100  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
       110  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
       120  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
       130  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
       140  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce
       150  cerco=0,0 cortar_pp=0,0 emboscar=0,0 guardia_pp=0,0 huir_disperso=0,0 huir_seguro=0,0 interceptar_cruce=1,3 perseguir=0,0 -> interceptar_cruce

Todos los casos bien.

Misión: *Roles que cambian poco a poco*

Se ha cambiado la variable ranking por difCercano, ya que ranking era un entero de 0 a 3 y el rol de cada fantasma saltaba de golpe: el fantasma que estaba a 20 pasos de Ms. Pac-Man y el que estaba a 21 tenían roles distintos sin nada en medio. Con la nueva variable, el rol sale de cuántos pasos más lejos de Ms. Pac-Man está el fantasma respecto al fantasma libre (y no comestible) más cercano a ella, con un 0 si el más cercano es él mismo (o si no hay otro libre) y un tope de 60. Se ha creado una nueva clase Input (GhostsInputv2) que calcula esa información, y los términos se solapan para que el rol cambie poco a poco:

- elMasCercano: es el más cercano a Ms. Pac-Man, o va pegado a él (hasta unos 4 pasos de diferencia), y pierde pertenencia de forma progresiva hasta los 14.
- cerca: va por detrás del más cercano, a una distancia intermedia, y puede cortarle el cruce a Ms. Pac-Man.
- lejos: a partir de 22-40 pasos de diferencia queda muy atrás, y lo mejor que puede hacer es emboscar.

Con esto, las reglas de los roles pasan a depender de esta variable: elMasCercano activa perseguir, cerca activa interceptar_cruce y lejos activa emboscar. 

En ProbarBorrosoFantasma ha salido el siguiente resultado:

==================== GhostsRolesFuzzyv5.fcl ====================
-- emergencias (las mismas que en v4)
BIEN  comestible y pacman en panico                  gana huir_seguro        (esperaba huir_seguro)
      salidas: huir_seguro=8,663
      reglas:  R1:1,00
BIEN  comestible y pacman a dist media               gana huir_disperso      (esperaba huir_disperso)
      salidas: huir_disperso=8,663
      reglas:  R2:1,00
BIEN  poco comestible y pacman lejos                 gana perseguir          (esperaba perseguir)
      salidas: perseguir=8,663
      reglas:  R3:1,00
BIEN  mucho comestible y pacman lejos                gana huir_disperso      (esperaba huir_disperso)
      salidas: huir_disperso=8,663
      reglas:  R4:1,00
BIEN  pacman pegada a PP sin ventaja                 gana huir_seguro        (esperaba huir_seguro)
      salidas: huir_seguro=8,663 interceptar_cruce=2,651
      reglas:  R5:1,00 R10:0,88
BIEN  pacman cerca de PP con ventaja                 gana cortar_pp          (esperaba cortar_pp)
      salidas: cortar_pp=8,663 interceptar_cruce=2,651
      reglas:  R6:1,00 R10:0,88
BIEN  ventaja pero PP lejos: manda el rol            gana perseguir          (esperaba perseguir)
      salidas: perseguir=2,670
      reglas:  R9:1,00
BIEN  pocas pills y cero PP (aunque lejos)           gana perseguir          (esperaba perseguir)
      salidas: emboscar=2,670 perseguir=8,663
      reglas:  R7:1,00 R11:1,00
-- cerco (nivel algo) frente a los roles
BIEN  dist media y aliado a 20: cerco                gana cerco              (esperaba cerco)
      salidas: cerco=5,000 interceptar_cruce=2,651
      reglas:  R8:1,00 R10:0,88
BIEN  aliado a 95: ya no cierra cerco                gana interceptar_cruce  (esperaba interceptar_cruce)
      salidas: interceptar_cruce=2,651
      reglas:  R10:0,88
BIEN  aliado a 250: manda el rol                     gana interceptar_cruce  (esperaba interceptar_cruce)
      salidas: interceptar_cruce=2,651
      reglas:  R10:0,88
-- roles por difCercano (libre, no comestible)
BIEN  soy el más cercano (0)                         gana perseguir          (esperaba perseguir)
      salidas: perseguir=2,670
      reglas:  R9:1,00
BIEN  a 20 pasos, el más cercano                     gana perseguir          (esperaba perseguir)
      salidas: perseguir=2,670
      reglas:  R9:1,00
BIEN  a 21 pasos, el más cercano a 20 (1)            gana perseguir          (esperaba perseguir)
      salidas: perseguir=2,670
      reglas:  R9:1,00
BIEN  5 pasos más lejos                              gana perseguir          (esperaba perseguir)
      salidas: perseguir=2,658
      reglas:  R9:0,90
BIEN  8 pasos más lejos                              gana perseguir          (esperaba perseguir)
      salidas: interceptar_cruce=2,164 perseguir=2,517
      reglas:  R9:0,60 R10:0,17
BIEN  12 pasos más lejos                             gana interceptar_cruce  (esperaba interceptar_cruce)
      salidas: interceptar_cruce=2,447 perseguir=2,195
      reglas:  R9:0,20 R10:0,50
BIEN  18 pasos más lejos                             gana interceptar_cruce  (esperaba interceptar_cruce)
      salidas: interceptar_cruce=2,670
      reglas:  R10:1,00
BIEN  25 pasos más lejos                             gana interceptar_cruce  (esperaba interceptar_cruce)
      salidas: emboscar=2,164 interceptar_cruce=2,492
      reglas:  R10:0,56 R11:0,17
BIEN  30 pasos más lejos                             gana emboscar           (esperaba emboscar)
      salidas: emboscar=2,405 interceptar_cruce=2,241
      reglas:  R10:0,25 R11:0,44
BIEN  45 pasos más lejos                             gana emboscar           (esperaba emboscar)
      salidas: emboscar=2,670
      reglas:  R11:1,00
BIEN  60 pasos más lejos (tope)                      gana emboscar           (esperaba emboscar)
      salidas: emboscar=2,670
      reglas:  R11:1,00
BIEN  continuidad de roles 0..60: 2 cambios de ganador: perseguir→interceptar_cruce en 11; interceptar_cruce→emboscar en 29;

difCercano (libre)  salidas → gana
    0   perseguir=2,670 → perseguir
    5   perseguir=2,658 → perseguir
   10   interceptar_cruce=2,314 perseguir=2,369 → perseguir
   15   interceptar_cruce=2,603 → interceptar_cruce
   20   interceptar_cruce=2,651 → interceptar_cruce
   25   emboscar=2,164 interceptar_cruce=2,492 → interceptar_cruce
   30   emboscar=2,405 interceptar_cruce=2,241 → emboscar
   35   emboscar=2,589 → emboscar
   40   emboscar=2,670 → emboscar
   45   emboscar=2,670 → emboscar
   50   emboscar=2,670 → emboscar
   55   emboscar=2,670 → emboscar
   60   emboscar=2,670 → emboscar

distAliado (dist media, libre, difCercano=20)  salidas → gana
    0   cerco=5,000 interceptar_cruce=2,651 → cerco
   10   cerco=5,000 interceptar_cruce=2,651 → cerco
   20   cerco=5,000 interceptar_cruce=2,651 → cerco
   30   cerco=5,000 interceptar_cruce=2,651 → cerco
   40   cerco=5,000 interceptar_cruce=2,651 → cerco
   50   cerco=5,000 interceptar_cruce=2,651 → cerco
   60   interceptar_cruce=2,651 → interceptar_cruce
   70   interceptar_cruce=2,651 → interceptar_cruce
   80   interceptar_cruce=2,651 → interceptar_cruce
   90   interceptar_cruce=2,651 → interceptar_cruce
  100   interceptar_cruce=2,651 → interceptar_cruce
  110   interceptar_cruce=2,651 → interceptar_cruce
  120   interceptar_cruce=2,651 → interceptar_cruce
  130   interceptar_cruce=2,651 → interceptar_cruce
  140   interceptar_cruce=2,651 → interceptar_cruce
  150   interceptar_cruce=2,651 → interceptar_cruce

Todos los casos bien en GhostsRolesFuzzyv5.fcl.

Y probando 50 partidas se ha tenido el siguiente resultado en las trazas:

[FANTASMAS] 194765 turnos. Turnos en que se activa cada regla:
   107216  RULE 1
    63472  RULE 2
   107216  RULE 3
    65974  RULE 4
    63472  RULE 5
    41801  RULE 6
     2365  RULE 7
     2167  RULE 8
    19858  RULE 9
     4016  RULE 10
    25020  RULE 11
      474  RULE 12
    41946  RULE 13
   141340  RULE 14
   101100  RULE 15
      235  RULE 16
    34495  RULE 17
     8269  RULE 18
   166415  RULE 19
      559  RULE 20
   194034  RULE 21
      731  RULE 22
    14948  RULE 23
   179734  RULE 24
    16753  RULE 25
   177639  RULE 26
     6310  RULE 27
     2311  RULE 28
     2311  RULE 29
     2311  RULE 30
   192454  RULE 31
[FANTASMAS] Veces que gana cada acción:
    14820  CazarEnCadena
      199  EsperarPastillaDePoderHastaCombo
    95969  HuirDelFantasmaMasCercano
      544  HuirHaciaPastillaDePoder
    10045  InterceptarFantasmaComestible
     7805  IrAPorPastillaDePoder
     2310  MuerteSegura
    47584  PastillaMasCercana
    15489  PerseguirFantasmaComestibleMasCercano
    
Las comparaciones se hacen con 300 partidas por rival.

== puntos: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico                2112 ± 52        2044 ± 55       -68      151  ruido
Intermedio           4477 ± 114       4062 ± 117      -415      327  mejor
Avanzado             7860 ± 103       7712 ± 106      -148      296  ruido
------------------------------------------------------------------------
MEDIA (3)             4817 ± 54        4606 ± 56      -211      156  mejor
v5 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.

== turnos por vida: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico                 521 ± 41         758 ± 63      +237      150  peor
Intermedio            1636 ± 72        2043 ± 82      +407      218  peor
Avanzado              2798 ± 76        2832 ± 73       +34      211  ruido
------------------------------------------------------------------------
MEDIA (3)             1652 ± 38        1878 ± 42      +226      113  peor
v5 es mejor contra 0 rivales, peor contra 2 y no se distingue contra 1.

== fantasmas comidos: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico              1,91 ± 0,09      1,84 ± 0,09     -0,07     0,25  ruido
Intermedio          4,47 ± 0,16      3,95 ± 0,15     -0,52     0,44  mejor
Avanzado            9,79 ± 0,15      9,67 ± 0,15     -0,12     0,42  ruido
------------------------------------------------------------------------
MEDIA (3)           5,39 ± 0,08      5,15 ± 0,08     -0,24     0,23  mejor
v5 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.

Por lo que se aprecia en los resultados, entre versiones no hay cambios notables y en la mayor parte es ruido, pero parece que la v5 tarda más en quitarle vidas a pacman.
