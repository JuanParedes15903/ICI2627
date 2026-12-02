# Misión: Comestible, pero a salvo
Siguiendo las instrucciones proporcionadas, se han desarrollado dos nuevas versiones para las reglas de los fantasmas, una que reduce a la mitad el tiempo necesario para que el fantasma deje de huir y se ponga a perseguir de nuevo a ms pacman, y otra en la que se ha rediseñado la regla de huir. La decisión de reducir a la mitad el tiempo se ha tomado viendo varias partidas y usando la traza, determinando que, en efecto, los fantasmas empezaban la rutina de dejar de huir demasiado pronto. 
Los resultados de comparar ambas versiones son estos:
== puntos: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico                2172 ± 59        2145 ± 59       -28      168  ruido
Intermedio           4305 ± 123       4320 ± 116       +14      339  ruido
Avanzado             8289 ± 109       8230 ± 110       -59      310  ruido
------------------------------------------------------------------------
MEDIA (3)             4922 ± 58        4898 ± 57       -24      163  ruido
v5 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== turnos por vida: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico                 634 ± 50         518 ± 41      -116      129  ruido
Intermedio            2042 ± 83        1782 ± 76      -260      225  mejor
Avanzado              2835 ± 72        2732 ± 73      -103      205  ruido
------------------------------------------------------------------------
MEDIA (3)             1837 ± 40        1677 ± 38      -160      110  mejor
v5 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.

== fantasmas comidos: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico              2,18 ± 0,09      2,14 ± 0,09     -0,03     0,26  ruido
Intermedio          4,32 ± 0,17      4,32 ± 0,16     +0,00     0,47  ruido
Avanzado           10,62 ± 0,18     10,45 ± 0,16     -0,17     0,47  ruido
------------------------------------------------------------------------
MEDIA (3)           5,71 ± 0,09      5,64 ± 0,08     -0,07     0,24  ruido
v5 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.
Debido a estas comparativas, se ha determinado que ambas soluciones son igual de válidas, ya que no modifican significativamente respecto a la otra.