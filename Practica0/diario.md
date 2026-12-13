# 12/12/2026
Se ha seguido la guía paso a paso de la wiki para hacer la primera versión, y se ha entrenado 1 vez antes de realizar la primera comparación, que ha dado estos resultados:
300 partidas por versión y rival, semillas 1 a 300, comparando Ms. Pac-Man.

== puntos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                3564 ± 92        3642 ± 94       +78      264  ruido
Aggressive           3113 ± 104       3242 ± 116      +129      312  ruido
Basico                2086 ± 54        2186 ± 52      +101      150  ruido
Intermedio            1912 ± 54        2148 ± 62      +236      165  mejor
Avanzado              1650 ± 38        1722 ± 34       +72      102  ruido
------------------------------------------------------------------------
MEDIA (5)             2465 ± 33        2588 ± 35      +123       95  mejor
v1 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 4.

== turnos por vida: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                 652 ± 21         633 ± 21       -18       59  ruido
Aggressive             368 ± 17         364 ± 17        -4       48  ruido
Basico                  336 ± 8          333 ± 7        -3       22  ruido
Intermedio              274 ± 7          285 ± 6       +11       18  ruido
Avanzado                262 ± 6          278 ± 6       +16       16  ruido
------------------------------------------------------------------------
MEDIA (5)               379 ± 6          379 ± 6        +0       16  ruido
v1 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 5.

== fantasmas comidos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random              3,18 ± 0,12      3,20 ± 0,12     +0,02     0,34  ruido
Aggressive          3,34 ± 0,14      3,63 ± 0,15     +0,29     0,42  ruido
Basico              1,36 ± 0,08      1,59 ± 0,08     +0,23     0,23  ruido
Intermedio          1,38 ± 0,09      1,73 ± 0,11     +0,35     0,27  mejor
Avanzado            0,89 ± 0,07      0,80 ± 0,06     -0,09     0,18  ruido
------------------------------------------------------------------------
MEDIA (5)           2,03 ± 0,05      2,19 ± 0,05     +0,16     0,13  mejor
v1 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 4.

Como se puede comprobar, ahora mismo no se observa una diferencia significativa entre la v0 (movimientos aleatorios) y la v1 y, mirando la curva se ve algo curioso, que es que en los tres casos las primeras partidas obtienen más puntuación de media que las últimas. Por supuesto, esto puede deberse a mala suerte por parte del controlador sin más.
                       primeras          últimas         D   2·ET_D
Aggressive           3185 ± 639       2820 ± 371      -365     1478  ruido
                      primeras          últimas         D   2·ET_D
Aggressive          4876 ± 1063       4101 ± 610      -775     2451  ruido
                       primeras          últimas         D   2·ET_D
Aggressive           3197 ± 459       3027 ± 605      -170     1519  ruido

Lo que almacena esta versión según lo que pone en la tabla de la guía es lo siguiente:
- El caso: una descripición compuesta por 5 atributos extraídos en el cruce: score (puntuación actual), time (tiempo de partida), nearestPPill (distancia por camino a la power pill más cercana, topada a 650), nearestGhost (distancia al fantasma activo más cercano fuera de la cárcel, topada a 650) y edibleGhost (si ese fantasma es comestible), un valor de los que están el enumerado Accion y un entero con la diferencia de los puntos ganados tras tomar la decisión.
- La base: guarda cada partida por rival, es decir, hay un archivo por cada rival al que se enfrenta el modelo, con cada decisión que se toma.
- Recuperar: Interval(15000) para score, Interval(4000) para time, Interval(650) para nearestPPill y nearestGhost, y Equal() para edibleGhost y todos tienen peso 1, que se combinan con una media aritmética simple. Considera 1 vecino, y exige una similitud mínima de 0.7, además de un resultado histórico mínimo de 100 puntos.
- Reutilizar: copia directamente la Accion del caso más similar si cumple similitud >= 0.7 y resultado >= 100 y la adapta a un movimiento válido usando rutas mínimas en el estado actual
- Revisar: Resta la puntuación del momento de la decisión a la actual (game.getScore() - oldScore). Solo cuenta puntos; no mide vidas perdidas ni fantasmas comidos directamente.
- Retener: Si aprender es true, se guardan todos los casos revisados en memoria y se vuelcan al .csv al acabar la partida. Actualmente no filtra repetidos ni casos con mala puntuación, ni aplica límite de tamaño o política de olvido.

# 13/12/2026
Se ha implementado una política de olvido basada en lógica Top-N y con un filtrado de redundancia y umbral de puntos, es decir, hay un máximo de casos que se van a almacenar, inicialmente 1000, y antes de guardarlos se evalúa si ya existe un caso con una similitud del 85% o más. En caso de que así sea, se mira cuál de los dos saca una mayor puntuación, si el nuevo obtiene más, se guarda ese, si el viejo tiene más, no se toca nada. Además de esto, también se asegura de que todos los casos que se almacenan superen los 150 puntos.

Para implementar estos cambios se han usado consultas a Hydrogen de Gemini, específicamente se han usado estos prompts: 
- introduce una política de olvido que use como criterio de evaluación un sistema de redundancia y umbral de puntos y top-n, es decir, que haya un máximo de casos posibles, digamos unos 1000 casos como máximo, y que se haga un filtrado preventivo por redundancia y utilidad mínima, y que el umbral de similitud sea del 0.85, es decir, que todo caso que tenga una similitud del 85% o más con algún caso ya existente, no se guarde, así como aquellos que no consigan una puntuación mínima de 150
- modifica el storage manager para que, en caso de que la similitud del caso que se está evaluando esté por encima del umbral, es decir, no vaya a entrar, se evalúe cuál de los dos casos merece más la pena guardar por puntos

Inicialmente, se entrenó tres veces el modelo con los valores planteados originalmente, pero al ver que no almacenaba una gran cantidad de jugadas, siendo que para ciertos rivales almacenaba 6 jugadas únicamente, se redujo el mínimo de puntuación a 100 y se aumentó el porcentaje de similitud a un 90%, dando como resultado estas tablas de comparación:
300 partidas por versión y rival, semillas 1 a 300, comparando Ms. Pac-Man.

== puntos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                3439 ± 84       3411 ± 104       -28      267  ruido
Aggressive            2908 ± 92       3331 ± 180      +422      405  mejor
Basico                2104 ± 56        2319 ± 75      +215      187  mejor
Intermedio            1898 ± 51       2639 ± 102      +740      228  mejor
Avanzado              1621 ± 35        1399 ± 31      -222       94  peor
------------------------------------------------------------------------
MEDIA (5)             2394 ± 30        2620 ± 49      +226      115  mejor
v1 es mejor contra 3 rivales, peor contra 1 y no se distingue contra 1.

== turnos por vida: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                 615 ± 17         566 ± 18       -49       50  ruido
Aggressive              335 ± 9          243 ± 8       -92       24  peor
Basico                  341 ± 8          256 ± 6       -86       21  peor
Intermedio              282 ± 6          214 ± 5       -68       16  peor
Avanzado                258 ± 5          222 ± 5       -36       15  peor
------------------------------------------------------------------------
MEDIA (5)               366 ± 5          300 ± 4       -66       13  peor
v1 es mejor contra 0 rivales, peor contra 4 y no se distingue contra 1.

== fantasmas comidos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random              3,11 ± 0,12      2,27 ± 0,11     -0,84     0,32  peor
Aggressive          3,12 ± 0,13      3,52 ± 0,22     +0,40     0,50  ruido
Basico              1,29 ± 0,09      2,38 ± 0,12     +1,09     0,29  mejor
Intermedio          1,26 ± 0,09      2,74 ± 0,14     +1,49     0,34  mejor
Avanzado            0,87 ± 0,06      0,45 ± 0,05     -0,42     0,15  peor
------------------------------------------------------------------------
MEDIA (5)           1,93 ± 0,04      2,27 ± 0,06     +0,34     0,15  mejor
v1 es mejor contra 2 rivales, peor contra 2 y no se distingue contra 1.

Como se puede ver, en relación a la puntuación que consigue el modelo consigue mejorar la puntuación contra 3 de los rivales, mientras que empeora esencialmente contra todos los rivales en los turnos, y mejora ligeramente los fantasmas comidos. Se han hecho otras pruebas subiendo una vez más el porcentaje de similitud al 95% y se ha vuelto a entrenar el modelo 3 veces, dando estos resultados:
300 partidas por versión y rival, semillas 1 a 300, comparando Ms. Pac-Man.

== puntos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                3212 ± 78        2522 ± 36      -690      172  peor
Aggressive            2982 ± 94        2563 ± 80      -418      246  peor
Basico                2139 ± 56        2511 ± 92      +372      215  mejor
Intermedio            1894 ± 52        1666 ± 42      -228      133  peor
Avanzado              1633 ± 36        2346 ± 20      +714       82  mejor
------------------------------------------------------------------------
MEDIA (5)             2372 ± 30        2322 ± 27       -50       80  ruido
v1 es mejor contra 2 rivales, peor contra 3 y no se distingue contra 0.

== turnos por vida: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                 591 ± 21         784 ± 27      +193       68  mejor
Aggressive             354 ± 16         838 ± 70      +484      143  mejor
Basico                  334 ± 8          244 ± 6       -91       20  peor
Intermedio              283 ± 6          261 ± 6       -22       17  peor
Avanzado                253 ± 6          325 ± 2       +72       12  mejor
------------------------------------------------------------------------
MEDIA (5)               363 ± 6         490 ± 15      +127       32  mejor
v1 es mejor contra 3 rivales, peor contra 2 y no se distingue contra 0.

== fantasmas comidos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random              2,83 ± 0,11      1,94 ± 0,07     -0,89     0,26  peor
Aggressive          3,29 ± 0,14      2,82 ± 0,12     -0,48     0,36  peor
Basico              1,54 ± 0,09      2,77 ± 0,14     +1,23     0,34  mejor
Intermedio          1,28 ± 0,08      0,70 ± 0,06     -0,58     0,20  peor
Avanzado            0,90 ± 0,06      1,96 ± 0,05     +1,06     0,16  mejor
------------------------------------------------------------------------
MEDIA (5)           1,97 ± 0,04      2,04 ± 0,04     +0,07     0,12  ruido
v1 es mejor contra 2 rivales, peor contra 3 y no se distingue contra 0.

Como se puede comprobar, en general no mejora nada salvo los turnos por vida, por lo que se revierte a los valores que estaban anteriormente. Las curvas con el umbral al 90% da estos resultados:
1.  Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
    Aggressive           3102 ± 653       3808 ± 828      +706     2109  ruido
    Cada partida, en curva-Aggressive.csv.
2.  Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
    Aggressive           4304 ± 703       4356 ± 748       +52     2053  ruido
    Cada partida, en curva-Aggressive.csv.
3.  Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
    Aggressive           2906 ± 289       2823 ± 371       -83      942  ruido
    Cada partida, en curva-Aggressive.csv.
Como se puede comprobar, aunque el valor de la D varía mucho entre las ejecuciones, las tres entran dentro del "ruido", por lo que tiene una consistencia válida.

Por último, se implementa una restricción para que los casos que se guarden no tarden más de 40 ms por tick, dando estos resultados:

300 partidas por versión y rival, semillas 1 a 300, comparando Ms. Pac-Man.

== puntos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                3451 ± 90       5018 ± 115     +1566      293  mejor
Aggressive            2977 ± 94        2822 ± 96      -155      268  ruido
Basico                1991 ± 47        2294 ± 34      +303      116  mejor
Intermedio            1872 ± 55        1816 ± 46       -56      143  ruido
Avanzado              1704 ± 39        1760 ± 39       +56      110  ruido
------------------------------------------------------------------------
MEDIA (5)             2399 ± 31        2742 ± 33      +343       90  mejor
v1 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 3.

== turnos por vida: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random                 642 ± 25         551 ± 12       -91       55  peor
Aggressive             353 ± 13          311 ± 9       -42       32  peor
Basico                  331 ± 8          369 ± 5       +38       19  mejor
Intermedio              276 ± 7          260 ± 5       -16       17  ruido
Avanzado                271 ± 6         436 ± 39      +165       78  mejor
------------------------------------------------------------------------
MEDIA (5)               375 ± 6          386 ± 8       +11       21  ruido
v1 es mejor contra 2 rivales, peor contra 2 y no se distingue contra 1.

== fantasmas comidos: v1 frente a v0 (más es mejor) ==
rival                        v0               v1         D   2·ET_D
Random              3,09 ± 0,12      7,05 ± 0,17     +3,96     0,41  mejor
Aggressive          3,28 ± 0,13      2,92 ± 0,13     -0,37     0,37  peor
Basico              1,24 ± 0,08      0,83 ± 0,06     -0,41     0,19  peor
Intermedio          1,30 ± 0,09      1,52 ± 0,09     +0,22     0,25  ruido
Avanzado            0,92 ± 0,06      0,98 ± 0,07     +0,06     0,18  ruido
------------------------------------------------------------------------
MEDIA (5)           1,97 ± 0,04      2,66 ± 0,05     +0,69     0,13  mejor
v1 es mejor contra 1 rivales, peor contra 2 y no se distingue contra 2.

En general, salvo los turnos, que los mantiene más o menos similares, mejora todo lo demás, y da estas curvas:
Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
Aggressive           2801 ± 362       2123 ± 150      -678      784  ruido
Cada partida, en curva-Aggressive.csv.

Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
Aggressive           4639 ± 812       4503 ± 610      -136     2031  ruido
Cada partida, en curva-Aggressive.csv.

Puntos contra Aggressive, las 10 primeras partidas frente a las 10 últimas:
                       primeras          últimas         D   2·ET_D
Aggressive           3161 ± 591       2215 ± 211      -946     1255  ruido
Cada partida, en curva-Aggressive.csv.

Son más o menos similares entre sí, por lo que sucede como en el caso anterior y mantienen la consistencia entre sí. 

Los cambios se almacenan en MsPacManStorageManagerv1.java y en MsPacManCBREnginev1.java (hubo que modificar una línea de este archivo).