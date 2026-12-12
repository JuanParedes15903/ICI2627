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