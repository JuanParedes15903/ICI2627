# **Diario Práctica 3 Grupo JPC\_SBV\_APF\_DGR**

Integrantes:Juan Paredes Cruz, Sergio Barbas Vázquez, Adrián Prieto Fernández y Diego González del Castillo Ramírez de Arellano  
Versión a concurso: MsPacMan con mspacman-v4.clp y Ghosts con GhostsRolesv2.clp.

#**MsPacMan**

# **Ejecución**

1. **vie 30 oct** \- Copiamos de la Práctica 2 el Input, las funciones comunes (Funciones y Movimientos) y las 12 acciones de MsPacMan. BaseAction pasa a implementar RulesAction, con un parseFact vacío.  
2. **vie 30 oct** \- Pasamos la máquina de estados de MsPacMan a reglas en mspacman-v1.clp: 13 reglas, una por acción, ordenadas por bloques de prioridad.  
3. **vie 30 oct** \- Añadimos getFacts() a MsPacManInput, que pasa a ser un RulesInput, y registramos las 12 acciones en MsPacMan.  
4. **vie 30 oc**t \- Adaptamos ProbarReglas a la v1: 14 casos, todos bien.  
5. **vie 30 oct** \- Contamos cuántas veces se dispara cada regla y cuántas gana cada acción.  
6. **vie 30 oct** \- Comparamos la v1 con la MsPacMan de la Práctica 2\.  
7. **dom 1 nov** \- Hicimos la v2, con un hecho FANTASMA por fantasma, y probamos cuatro variantes: con y sin rematar, y con su cálculo de si llega a un comestible o con el exacto.  
8. **dom 1 nov** \- Hicimos la v3 con lo mejor de la v1 y de la v2. Probamos una a una las constantes (K1-K4) y las mejoras de funciones (F1-F6). Nos quedamos con K1, K2, F1 y F4.  
9. **dom 1 nov** \- Analizamos la v3 en 1500 partidas: qué reglas se disparan, qué acciones ganan y la causa de cada muerte.  
10. **dom 1 nov** \- Probamos una a una las mejoras que salieron del análisis y pasamos a la v4: el Input una sola vez por turno, getNearestPill con dirección, corridorCollisionTime con el fantasma que viene de frente y sin la regla comboListo.  
11. **dom 1 nov** \- ProbarReglas para la v3 y la v4: 17 casos cada una.  
12. **dom 1 nov** \- Medimos v1, v3 y v4 con la semilla 1 y con la 1001\.

# **Métricas**

Medimos siempre con Comparar, contra los mismos rivales y con las mismas semillas, 300 partidas por rival:

* Rivales: los cinco fantasmas de referencia (Random, Aggressive, Basico, Intermedio y Avanzado).  
* Versión de partida: nuestra MsPacMan de la Práctica 2 (máquina de estados). No usamos la v0 del ejemplo.

Métricas que usamos:

* Media de puntos por partida y error típico.  
* Turnos por vida.  
* Fantasmas comidos por partida.  
* Veces que ocurre cada regla y veces que gana cada acción, con TrazaReglas.

En el banco añadimos como sexto rival nuestros fantasmas de la Práctica 2, que intentan encerrar a Ms. Pac-Man. Su resultado va aparte y no entra en la media de los cinco.

# **Versión v1: la máquina de estados de la Práctica 2 pasada a reglas**

Reutilizamos el Input y las acciones de la Práctica 2 sin cambiar los cálculos. Los estados y las 17 transiciones se convierten en 13 reglas, una por acción, ordenadas por bloques de prioridad:

* Lo normal (10): PastillaMasCercana, que se cumple siempre.  
* Oportunidades (20-59): ComerPasilloConMasPastillas, IrAPorLasUltimasPastillas y EsperarPastillaDePoderHastaCombo.  
* Ataque (60-79), solo si no hay fantasmas peligrosos cerca: PerseguirFantasmaComestibleMasCercano, InterceptarFantasmaComestible, CazarEnCadena e IrAPorPastillaDePoder cuando hay combo.  
* Supervivencia (80-99): HuirDelFantasmaMasCercano, HuirDeVariosFantasmas, IrAPorPastillaDePoder si llega antes que los fantasmas, HuirHaciaPastillaDePoder y MuerteSegura.

ProbarReglas: 14 casos, uno por regla y varios en los que se cumplen varias a la vez (interceptar frente a perseguir, comestibles con un peligroso cerca, muerte segura frente a huir). Todos BIEN.

# **Tests**

Comparar, 300 partidas por rival y las mismas semillas para las dos versiones.  
**Puntos:**

| Rival | Práctica 2 | v1 | D | 2·ET\_D |
| :---- | :---- | :---- | :---- | :---- |
| Random | 9079 ± 100 | 9847 ± 109 | \+768 | 296 |
| Aggressive | 13597 ± 311 | 14186 ± 369 | \+589 | 966 |
| Basico | 9059 ± 146 | 9628 ± 170 | \+569 | 448 |
| Intermedio | 8511 ± 203 | 9433 ± 228 | \+922 | 610 |
| Avanzado | 4144 ± 99 | 4353 ± 89 | \+209 | 267 |
| **Media de los cinco** | **8878 ± 85** | **9489 ± 97** | **\+611** | **258** |

La v1 es mejor contra 3 rivales y 2 (por ruido). Mejora real.  
**Turnos por vida:**

| Rival | Práctica 2 | v1 | D | 2·ET\_D |
| :---- | :---- | :---- | :---- | :---- |
| Random | 3168 ± 68 | 2967 ± 72 | −201 | 198 |
| Aggressive | 3381 ± 66 | 3253 ± 69 | −128 | 191 |
| Basico | 2068 ± 74 | 1947 ± 74 | −121 | 209 |
| Intermedio | 2317 ± 83 | 2531 ± 81 | \+214 | 232 |
| Avanzado | 679 ± 24 | 743 ± 37 | \+64 | 87 |
| **Media de los cinco** | **2323 ± 30** | **2288 ± 31** | **−35** | **85** |

La v1 es peor contra Random y los otros 4 (ruido). Ruido  
**Fantasmas comidos:**

| Rival | Práctica 2 | v1 | D | 2·ET\_D |
| :---- | :---- | :---- | :---- | :---- |
| Random | 10,63 ± 0,16 | 13,09 ± 0,17 | \+2,46 | 0,47 |
| Aggressive | 16,05 ± 0,36 | 18,44 ± 0,44 | \+2,40 | 1,14 |
| Basico | 11,15 ± 0,20 | 13,11 ± 0,22 | \+1,95 | 0,60 |
| Intermedio | 10,68 ± 0,26 | 12,67 ± 0,29 | \+1,99 | 0,77 |
| Avanzado | 4,96 ± 0,16 | 6,20 ± 0,14 | \+1,24 | 0,42 |
| **Media de los cinco** | **10,69 ± 0,11** | **12,70 ± 0,12** | **\+2,01** | **0,33** |

La v1 es mejor contra todos.

# **Traza de la v1**

10 partidas contra los fantasmas del ejemplo de la wiki (36312 turnos). Veces que se dispara cada regla y, entre paréntesis, veces que gana su acción:

* Lo norma:  
  * pastillaMasCercana 36312 (273)  
  * comerPasillo 35515 (12345)  
  * ultimasPastillas 4054 (1270)  
  * esperarCombo 328 (296).  
* Ataque:  
  * perseguirComestible 8132 (3664)  
  * interceptar 3257 (1751)  
  * cazarEnCadena 2897 (2897)  
  * comboListo 2613 y correrALaPastilla 2339 (4914 entre las dos, son la misma acción).  
* Supervivencia:  
  * huirDelMasCercano 10084 (8102)  
  * huirDeVarios 1001 (576)  
  * muerteSegura 223 (223)  
  * huirHaciaPastilla 1 (1).

Se disparan las 13 reglas y ningún turno se queda sin acción, pero huirHaciaPastilla solo se dispara una vez. comerPasillo se cumple casi siempre, porque los pasillos casi nunca tienen las mismas pastillas, así que PastillaMasCercana prácticamente solo se ejecuta cuando no quedan pastillas cerca.

# **Versión v2: un hecho por fantasma**

16 reglas. Los datos de los fantasmas salen de MSPACMAN (en getFacts) y pasan a un FANTASMA por cada fantasma (comestible, distancia y tiempo). Las reglas peligro y variosPeligros crean los hechos PELIGRO y VARIOSPELIGROS, que usan las demás reglas.  
Regla nueva: rematar: ir a por un comestible a menos de 10 aunque haya peligro.  
Para probarla, a los fantasmas de la cárcel les dimos distancia 1000 (si no, parecen pegados a Ms. Pac-Man). Probamos cuatro variantes: con y sin rematar, y con el cálculo de la v2 para saber si llega a un comestible (tiempo \> distancia) o con el exacto de la Práctica 2 (2·(d − EAT\_DISTANCE) \< tiempo).  
**Media de los cinco, frente a la v1 (300 partidas por rival):**

| Versión | Reglas | Puntos | Turnos por vida | Fantasmas comidos |
| :---- | :---- | :---- | :---- | :---- |
| v1 | 13 | 9527 | 2286 | 12,76 |
| v2 tal cual | 16 | 9110, peor | 2184, peor | 12,27, peor |
| v2 sin rematar | 15 | 9316, ruido | 2111, peor | 12,45, ruido |
| v2 con el cálculo exacto | 16 | 9640, ruido | 2236, ruido | 12,91, ruido |
| v2 exacta sin rematar | 15 | 9683, ruido | 2316, ruido | 12,96, ruido |

El cálculo exacto es una mejora real frente al de la v2 (+530 puntos con 2·ET\_D \= 274, y \+0,64 fantasmas). Quitar rematar no se distingue. Ninguna variante supera a la v1, así que la v2 se descarta tal cual y nos quedamos con sus ideas para la v3.

# **Versión v3: lo mejor de la v1 y de la v2**

16 reglas. De la v2, los hechos FANTASMA y los hechos intermedios PELIGRO y VARIOSPELIGROS. De la v1, las acciones y las reglas de pastillas y de ataque. Además:

* Cálculo exacto para saber si llega a un comestible.  
* La distancia de un fantasma en la cárcel es lo que le falta para salir (getGhostLairTime) más la distancia desde la salida (getGhostInitialNodeIndex), como en ghostTimeTo.

Después, probamos a sustituir todas las constantes por un cálculo exacto en vez de un umbral y todas las funciones que se podían hacer exactas se probaron  
300 partidas por rival, media de los cinco:  
**Constantes (K) y funciones (F):**

| Cambio | Antes | Ahora | Puntos | Turnos/vida | Fantasmas comidos | Se aplica el cambio |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| K2 pastilla cerca | a menos de 20 | en el cruce de la pastilla | \+373 (271) mejor | \+16 (86) | \+0,90 (0,35) mejor | Sí |
| K1 peligro | distancia \< 15 | un fantasma hace mortal alguna salida | \+104 (272) | \+41 (82) | \+0,12 (0,35) | Sí |
| K3 combo | 3 fantasmas | todos que no están en la cárcel | −1450 (273) peor | −88 (84) peor | −2,37 (0,35) peor | No |
| K4 espera máxima | 150 ticks | lo que tarda el fantasma más lejano | 0 | 0 | 0 | No |
| F1 llegar a un comestible | 2·(d − EAT\_DISTANCE) \< tiempo | tiempoDeChoque | \+109 (270) | −11 (83) | \+0,23 (0,35) | Sí |
| F2 peligro | distancia actual | la mitad si va de frente | −182 (264) | −18 (84) | −0,24 (0,34) | No |
| F3 combo | distancia actual | ghostTimeTo menos lo que tarda ella | −234 (257) | \+45 (83) | −0,29 (0,33) | No |
| F4 cadena | 2·(d − EAT\_DISTANCE) | tiempoDeChoque en el primero | \+119 (269) | −5 (84) | \+0,17 (0,35) | Sí |
| F5 llega antes a la pastilla | solo a la pastilla | todo el camino | −17 (267) | \+4 (83) | −0,02 (0,35) | No |
| F6 huir de varios | comerSeguro | por margen | −832 (263) peor | \+174 (85) mejor | −1,04 (0,34) | No |

K2 es la única mejora real por sí sola. Nos quedamos también con K1, que quita la constante 15 sin empeorar, y con F1 y F4, que son más exactas y mejoran en general.  
La v3 final (K2, K1, F1 y F4) frente a la v3 con solo K2: \+250 puntos, \+82 turnos por vida (81) y \+0,42 fantasmas (0,36). Vive más y come más.

# **Análisis de la v3**

Hecho por Claude:  
1500 partidas con la traza enganchada, 300 contra cada rival:

* comerPasillo gana el 40% de los turnos: en mitad de un pasillo, con un solo movimiento posible, los pasillos nunca tienen las mismas pastillas. comboListo gana el 12,8%.  
* Las huidas casi no actúan (entre el 0,1% y el 0,5% de los turnos). Cuando hay peligro, muerteSegura les gana más veces de las que ganan ellas: el peligro llega tarde.  
* Muertes (2621): en el 85% Ms. Pac-Man llega a un cruce sin ninguna salida segura. Como no puede darse la vuelta, la trampa empieza antes, al elegir un pasillo: sureDeath y corridorCollisionTime solo miran el siguiente cruce. Ninguna muerte se debe a una acción que devuelva null.  
* Contra Random y Aggressive casi todas las partidas acaban por tiempo (94-97%), así que ahí solo se gana comiendo más rápido. Contra Avanzado pierde las tres vidas en unos 2000 ticks. Contra nuestros fantasmas de la Práctica 2, el 95% de las muertes son encierros.  
* El Input se calculaba dos o tres veces por turno, porque clasificarMovimientos creaba otro MsPacManInput en cada acción. Y corridorCollisionTime no veía al fantasma que venía de frente cuando Ms. Pac-Man estaba a mitad de pasillo.  
* planEncierro y planEncierroPosible no los usa Ms. Pac-Man: son de nuestros fantasmas de la Práctica 2, que los usan para encerrarla, y llegaron con Funciones.

# **Versión v4**

15 reglas. La v3 con cuatro cambios, probados uno a uno en el banco:

* El Input se calcula una vez por turno(antes ocurría varias veces por accidente) y las acciones lo reutilizan. Juega exactamente igual y el turno tarda menos.  
* getNearestPill mide la distancia con dirección (getShortestPathDistance con el último movimiento), sin darse la vuelta (antes no lo hacía).  
* corridorCollisionTime ve al fantasma que viene de frente también a mitad de pasillo (antes no lo hacía).  
* Sin la regla comboListo: con combo ya no va directa a la pastilla de poder y sigue comiendo (mejora clara).

**Pruebas en el banco, una a una (300 partidas por rival). D frente a la versión anterior, media de los cinco, y los fantasmas de la Práctica 2 aparte:**

| Cambio | Puntos | Turnos/vida | Fantasmas | Puntos contra P2 | Se queda |
| :---- | :---- | :---- | :---- | :---- | :---- |
| getNearestPill con dirección | \+213 (284) | −88 (79) peor | \+0,24 (0,37) | \+351 (341) mejor | Sí |
| Fantasma de frente en corridorCollisionTime | \+3 (286) | \+111 (78) mejor | 0,00 (0,37) | \+41 (329) | Sí |
| Las dos juntas | \+251 (284) | \+39 (77) | \+0,29 (0,37) | \+288 (339) | Sí |
| Sin comboListo, sobre las dos | \+699 (295) mejor | \+59 (78) | \+0,47 (0,37) mejor | −216 (342) | Sí |
| Evitar las salidas donde pueden encerrarla, si hay otra | −2110 (256) peor | \+701 (71) mejor | −2,65 (0,34) peor | \+945 (377) mejor | No |
| Lo mismo, sin excepción | −2462 (260) peor | −152 (82) peor | −3,13 (0,34) peor | \+596 (361) mejor | No |
| Mirar dos pasillos, si hay otra salida | −1086 (271) peor | \+611 (73) mejor | −1,52 (0,36) peor | sin medir | No |
| Mirar dos pasillos, solo con peligro | −193 (283) | \+162 (79) mejor | −0,24 (0,37) | \+153 (345) | No |
| Combo con 2 fantasmas | −371 (274) peor | −124 (80) peor | −0,38 (0,36) peor | sin medir | No |
| Combo con 4 fantasmas | −182 (296) | −12 (79) | −0,63 (0,38) peor | sin medir | No |
| Pocos pasillos \= 3 | −314 (287) peor | \+42 (78) | −0,41 (0,38) peor | sin medir | No |
| Pocos pasillos \= 10 | \+92 (285) | −4 (79) | \+0,10 (0,37) | sin medir | No |
| Combo con la vuelta de los fantasmas | −403 (295) peor | \+178 (77) mejor | −1,51 (0,38) peor | −684 (336) peor | No |
| ghostSteps exacto en corridorCollisionTime | 0 | 0 | 0 | 0 | No |

Evitar las salidas donde los fantasmas pueden encerrarla (planDesde y crearRama, las funciones de encierro de nuestros fantasmas de la Práctica 2, al revés) es lo único que ataca la causa principal de muerte. Contra los fantasmas de la Práctica 2 mejora en todo, pero contra los de referencia se vuelve demasiado prudente y pierde más de 2000 puntos. Queda pendiente probarla solo en algunos casos.  
La v4 en el banco: 11016 puntos y 14,61 fantasmas de media contra los cinco (Random 8274, Aggressive 19032, Basico 10801, Intermedio 11510, Avanzado 5463), y 4977 puntos contra los fantasmas de la Práctica 2\.  
ProbarReglas: 17 casos para la v3 y los mismos para la v4, con el del combo cambiado: en la v3 se come la pastilla y en la v4 sigue comiendo. Los 34 dan BIEN, y entre todos se disparan las 15 reglas de la v4.

# **Tests con Comparar: v1, v3 y v4**

Comparar, 300 partidas por rival. Fila de la media de cada métrica y recuento de rivales, tal cual los saca, con la semilla 1 y repitiendo con la 1001:  
**Puntos:**

| Comparación | Antes | Después | D | 2·ET\_D | En media | Rivales mejor / peor / ruido |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| v3 frente a v1, semilla 1 | 10498 | 10384 | −114 | 269 | ruido | 0 / 1 / 4 |
| v3 frente a v1, semilla 1001 | 10550 | 10508 | −43 | 266 | ruido | 2 / 1 / 2 |
| v4 frente a v3, semilla 1 | 10384 | 11083 | \+699 | 286 | mejor | 3 / 1 / 1 |
| v4 frente a v3, semilla 1001 | 10508 | 11433 | \+925 | 290 | mejor | 3 / 0 / 2 |

**Turnos por vida:**

| Comparación | Antes | Después | D | 2·ET\_D | En media | Rivales mejor / peor / ruido |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| v3 frente a v1, semilla 1 | 2260 | 2523 | \+263 | 80 | mejor | 5 / 0 / 0 |
| v3 frente a v1, semilla 1001 | 2260 | 2514 | \+253 | 81 | mejor | 3 / 0 / 2 |
| v4 frente a v3, semilla 1 | 2523 | 2595 | \+73 | 80 | ruido | 0 / 0 / 5 |
| v4 frente a v3, semilla 1001 | 2514 | 2605 | \+92 | 79 | mejor | 1 / 0 / 4 |

**Fantasmas comidos:**

| Comparación | Antes | Después | D | 2·ET\_D | En media | Rivales mejor / peor / ruido |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| v3 frente a v1, semilla 1 | 14,13 | 14,28 | \+0,15 | 0,34 | ruido | 2 / 1 / 2 |
| v3 frente a v1, semilla 1001 | 14,17 | 14,37 | \+0,20 | 0,34 | ruido | 3 / 1 / 1 |
| v4 frente a v3, semilla 1 | 14,28 | 14,78 | \+0,50 | 0,36 | mejor | 2 / 1 / 2 |
| v4 frente a v3, semilla 1001 | 14,37 | 15,17 | \+0,80 | 0,37 | mejor | 2 / 1 / 2 |

# **Traza de la v4**

125 partidas, 25 contra cada rival (438489 turnos). Se disparan las 15 reglas y ningún turno se queda sin acción. Disparos por cada 100 turnos (perseguirComestible se dispara una vez por cada comestible al que llega):

* Lo normal y oportunidades: pastillaMasCercana 100, comerPasillo 97,4, ultimasPastillas 27,5, esperarCombo 0,20.  
* Ataque: perseguirComestible 56,1, interceptar 8,7, cazarEnCadena 10,2.  
* Supervivencia: peligro 4,7, variosPeligros 6,1, huirDelMasCercano 1,75, huirDeVarios 1,07, correrALaPastilla 0,56, pastillaUnicaSalida 0,34, encerrada 0,12, muerteSegura 1,43.

esperarCombo y encerrada son las que menos se disparan, pero se disparan en todas las tandas.

# **Uso de IA generativa**

Modelo: Claude Opus 5.5 (Claude Code), trabajando directamente sobre el repositorio.  
Los prompts están en el archivo *p3_prompts_pacman.md*.

# **Ghosts**
# **Ejecución**
# **Métricas**

Medimos siempre con Comparar, contra los mismos rivales y con las mismas semillas, 300 partidas por rival:

* Rivales: los tres MsPacMan de la wiki
* Versión de partida: ghosts-v1 del ejemplo

Métricas que usamos:

* Media de puntos por partida y error típico.  
* Turnos por vida.  
* Fantasmas comidos por partida.  
* Veces que ocurre cada regla y veces que gana cada acción, con TrazaReglas.

# **Versión v1: la máquina de estados de la Práctica 2 pasada a reglas**

En esta primera versión se tradujeron los estados que teníamos en los fantasmas de la práctica 2 a lógica con reglas, lo que resultó en la asignación por roles que teníamos ateriormente haciéndose de forma nativa en Jess, una regla que define el comportamiento de los fantasmas al salir de la cárcel (modo neutral), otras dos que definen las condiciones para huir de ms pacman, haciendo que si se está muy cerca de ella la prioridad sea alejarse como sea, o que si se está lo suficientemente lejos, se huya de tal forma que los fantasmas se alejen entre sí también, para no facilitar que ms pacman pueda comerse varios fantasmas seguidos, y, por último, una regla preventiva que hace que los fantasmas no se acerquen a ms pacman si está a una cierta distancia de una PP.

# **Versión v2**
Se añaden dos reglas: ComestibleSeguro y finalSinPP. ComestibleSeguro se activa si el fantasma es comestible pero la vulnerabilidad se va a acabar antes de que pacman pueda llegar, por lo que deja de huir. FinalSinPP se activa cuando ya no quedan PP en el mapa, de esta forma los fantasmas pueden ser más agresivos sin miedo a que MsPacMan pueda comerles.

# **Tests**

Comparar, 300 partidas por rival y las mismas semillas para las dos versiones.  

== puntos: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico                1959 ± 39        1871 ± 41       -88      113  ruido
Intermedio           5154 ± 116       4941 ± 111      -213      321  ruido
Avanzado              8095 ± 79       7646 ± 102      -449      258  mejor
------------------------------------------------------------------------
MEDIA (3)             5069 ± 49        4819 ± 52      -250      142  mejor
v2 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.

== turnos por vida: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico                 722 ± 51         664 ± 46       -58      138  ruido
Intermedio            2357 ± 81        2120 ± 80      -238      227  mejor
Avanzado              3290 ± 63        3026 ± 68      -264      185  mejor
------------------------------------------------------------------------
MEDIA (3)             2123 ± 38        1936 ± 38      -187      108  mejor
v2 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 1.

== fantasmas comidos: v2 frente a v1 (menos es mejor) ==
rival                        v1               v2         D   2·ET_D
Basico              1,88 ± 0,07      1,64 ± 0,07     -0,25     0,20  mejor
Intermedio          5,34 ± 0,17      5,02 ± 0,15     -0,32     0,44  ruido
Avanzado            9,96 ± 0,12      9,48 ± 0,14     -0,49     0,37  mejor
------------------------------------------------------------------------
MEDIA (3)           5,73 ± 0,07      5,38 ± 0,07     -0,35     0,20  mejor
v2 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 1.

La segunda versión mejora tanto en supervivencia como en puntuación respecto a la primera contra rivales más avanzados, y además consigue acabar con pacman más rápido. Por esto la versión con la que nos quedamos es V2.

# **Traza de la V2**

[BLINKY] 132 turnos. Veces que se dispara cada regla:
       65  accionAcosador
       15  accionBloqueador
        0  accionCarcel   <-- NUNCA
        6  accionDispersor
       18  accionEmboscador
       10  comestibleSeguro
       27  finalSinPP
       24  huirComestibleDisperso
        4  huirComestiblePanico
        4  huirDeLaPPill
       65  rolAcosador
       15  rolBloqueador
       36  rolDispersor
       36  rolEmboscador
       41  seleccionar-mejor-accion
[BLINKY] Veces que gana cada acción:
       17  emboscar
        8  huir
       14  huir_disperso
       12  interceptar
        6  patrullar
       75  perseguir
[PINKY] 138 turnos. Veces que se dispara cada regla:
       32  accionAcosador
       48  accionBloqueador
        0  accionCarcel   <-- NUNCA
       24  accionDispersor
       16  accionEmboscador
        5  comestibleSeguro
       26  finalSinPP
       16  huirComestibleDisperso
        2  huirComestiblePanico
        5  huirDeLaPPill
       32  rolAcosador
       48  rolBloqueador
      144  rolDispersor
       32  rolEmboscador
       36  seleccionar-mejor-accion
[PINKY] Veces que gana cada acción:
       10  emboscar
        7  huir
       11  huir_disperso
       43  interceptar
        5  patrullar
       62  perseguir
[INKY] 129 turnos. Veces que se dispara cada regla:
       44  accionAcosador
       31  accionBloqueador
        0  accionCarcel   <-- NUNCA
        9  accionDispersor
       36  accionEmboscador
        2  comestibleSeguro
       32  finalSinPP
        6  huirComestibleDisperso
        3  huirComestiblePanico
        5  huirDeLaPPill
       44  rolAcosador
       31  rolBloqueador
       54  rolDispersor
       72  rolEmboscador
       39  seleccionar-mejor-accion
[INKY] Veces que gana cada acción:
       19  emboscar
        8  huir
        4  huir_disperso
       25  interceptar
        4  patrullar
       69  perseguir
[SUE] 111 turnos. Veces que se dispara cada regla:
        4  accionAcosador
       38  accionBloqueador
        0  accionCarcel   <-- NUNCA
       12  accionDispersor
       28  accionEmboscador
       12  comestibleSeguro
       24  finalSinPP
       28  huirComestibleDisperso
        1  huirComestiblePanico
        4  huirDeLaPPill
        4  rolAcosador
       38  rolBloqueador
       72  rolDispersor
       56  rolEmboscador
       40  seleccionar-mejor-accion
[SUE] Veces que gana cada acción:
       22  emboscar
        5  huir
       16  huir_disperso
       19  interceptar
       11  patrullar
       38  perseguir

# **Versión v3**
Se añaden dos reglas con dos acciones nuevas: CortarCaminoPP y Cerco. Esta versión es más agresiva respecto a las anteriores ya que hace que los fantasmas siempre estén más cerca de PacMan e intenten estar más agrupados a su alrededor.

# **Tests**

Comparación GhostRolesv2 y GhostRolesv3:

== puntos: v3 frente a v2 (menos es mejor) ==
rival                        v2               v3         D   2·ET_D
Basico                1871 ± 41        2233 ± 54      +362      135  peor
Intermedio           4941 ± 111       4154 ± 114      -787      318  mejor
Avanzado             7646 ± 102       7877 ± 117      +231      311  ruido
------------------------------------------------------------------------
MEDIA (3)             4819 ± 52        4755 ± 57       -65      155  ruido
v3 es mejor contra 1 rivales, peor contra 1 y no se distingue contra 1.


== turnos por vida: v3 frente a v2 (menos es mejor) ==
rival                        v2               v3         D   2·ET_D
Basico                 664 ± 46         531 ± 41      -133      123  mejor
Intermedio            2120 ± 80        1791 ± 79      -329      225  mejor
Avanzado              3026 ± 68        2945 ± 72       -81      198  ruido
------------------------------------------------------------------------
MEDIA (3)             1936 ± 38        1756 ± 38      -181      108  mejor
v3 es mejor contra 2 rivales, peor contra 0 y no se distingue contra 1.


== fantasmas comidos: v3 frente a v2 (menos es mejor) ==
rival                        v2               v3         D   2·ET_D
Basico              1,64 ± 0,07      2,20 ± 0,09     +0,57     0,23  peor
Intermedio          5,02 ± 0,15      4,10 ± 0,16     -0,93     0,43  mejor
Avanzado            9,48 ± 0,14      9,92 ± 0,17     +0,44     0,43  peor
------------------------------------------------------------------------
MEDIA (3)           5,38 ± 0,07      5,41 ± 0,08     +0,03     0,22  ruido
v3 es mejor contra 1 rivales, peor contra 2 y no se distingue contra 0.

Al ser más agresivo, V3 consigue acabar antes con pacman pero esa agresividad hace que haya más fantasmas comidos y en algunos casos esto perjudica a la puntuación, por lo que nos quedamos con la V2.


# **Traza de la V3**

[BLINKY] 170 turnos. Veces que se dispara cada regla:
       54  accionAcosador
       36  accionBloqueador
        0  accionCarcel   <-- NUNCA
       12  accionDispersor
       44  accionEmboscador
      129  cerrarCerco
       11  comestibleSeguro
       24  cortarCaminoPP
       36  finalSinPP
       20  huirComestibleDisperso
        4  huirComestiblePanico
        7  huirDeLaPPill
       54  rolAcosador
       36  rolBloqueador
       72  rolDispersor
       88  rolEmboscador
      207  seleccionar-mejor-accion
[BLINKY] Veces que gana cada acción:
       43  cerco
       24  cortar_pp
       11  huir
        9  huir_disperso
       83  perseguir
[PINKY] 168 turnos. Veces que se dispara cada regla:
       87  accionAcosador
       31  accionBloqueador
        0  accionCarcel   <-- NUNCA
       18  accionDispersor
       14  accionEmboscador
      140  cerrarCerco
        2  comestibleSeguro
       10  cortarCaminoPP
       34  finalSinPP
       15  huirComestibleDisperso
        3  huirComestiblePanico
        2  huirDeLaPPill
       87  rolAcosador
       31  rolBloqueador
      108  rolDispersor
       28  rolEmboscador
      188  seleccionar-mejor-accion
[PINKY] Veces que gana cada acción:
       48  cerco
       10  cortar_pp
        4  huir
       14  huir_disperso
       92  perseguir
[INKY] 159 turnos. Veces que se dispara cada regla:
       19  accionAcosador
       50  accionBloqueador
        0  accionCarcel   <-- NUNCA
       29  accionDispersor
       33  accionEmboscador
      125  cerrarCerco
       11  comestibleSeguro
        2  cortarCaminoPP
       36  finalSinPP
       27  huirComestibleDisperso
        1  huirComestiblePanico
        6  huirDeLaPPill
       19  rolAcosador
       50  rolBloqueador
      174  rolDispersor
       66  rolEmboscador
      180  seleccionar-mejor-accion
[INKY] Veces que gana cada acción:
       80  cerco
        2  cortar_pp
        7  huir
       16  huir_disperso
       54  perseguir
[SUE] 145 turnos. Veces que se dispara cada regla:
       19  accionAcosador
       37  accionBloqueador
        0  accionCarcel   <-- NUNCA
       41  accionDispersor
       26  accionEmboscador
      118  cerrarCerco
        6  comestibleSeguro
       11  cortarCaminoPP
       35  finalSinPP
       19  huirComestibleDisperso
        3  huirComestiblePanico
        6  huirDeLaPPill
       19  rolAcosador
       37  rolBloqueador
      246  rolDispersor
       52  rolEmboscador
      176  seleccionar-mejor-accion
[SUE] Veces que gana cada acción:
       55  cerco
       11  cortar_pp
        9  huir
       13  huir_disperso
       57  perseguir
       
Podemos ver que estas acciones nuevas eclipsan completamente a emboscar, interceptar y patrullar. 

#**Version V4**
Primera parte de la mision Quince reglas de fantasmas que hagan algo. Se han eliminado las reglas innecesarias y se han añadido dos reglas nuevas: VigilarUltimasPP y aprovecharCaza. VigilarUltimasPP se activa cuando hay pocas pildoras pero todavía quedan pildoras de poder y aprovechar caza cuando MsPacMan persigue a otro fantasma y el fantasma actual no es comestible.

**Tests**
Comparacion entre v2 y v4

300 partidas por versión y rival, semillas 1 a 300, comparando fantasmas.

== puntos: v4 frente a v2 (menos es mejor) ==
rival                        v2               v4         D   2·ET_D
Basico                1899 ± 40        1956 ± 48       +57      125  ruido
Intermedio           4743 ± 108       5601 ± 108      +858      306  peor
Avanzado              8010 ± 98        7706 ± 97      -304      277  mejor
------------------------------------------------------------------------
MEDIA (3)             4884 ± 50        5088 ± 51      +204      144  peor
v4 es mejor contra 1 rivales, peor contra 1 y no se distingue contra 1.

== turnos por vida: v4 frente a v2 (menos es mejor) ==
rival                        v2               v4         D   2·ET_D
Basico                 699 ± 50         578 ± 43      -121      133  ruido
Intermedio            2195 ± 81        1993 ± 76      -202      222  ruido
Avanzado              3169 ± 67        3075 ± 69       -94      194  ruido
------------------------------------------------------------------------
MEDIA (3)             2021 ± 39        1882 ± 37      -139      108  mejor
v4 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

== fantasmas comidos: v4 frente a v2 (menos es mejor) ==
rival                        v2               v4         D   2·ET_D
Basico              1,71 ± 0,07      1,80 ± 0,08     +0,10     0,21  ruido
Intermedio          4,93 ± 0,15      5,88 ± 0,15     +0,95     0,42  peor
Avanzado            9,96 ± 0,14      9,31 ± 0,14     -0,65     0,41  mejor
------------------------------------------------------------------------
MEDIA (3)           5,53 ± 0,07      5,67 ± 0,07     +0,13     0,21  ruido
v4 es mejor contra 1 rivales, peor contra 1 y no se distingue contra 1.

No hay mucha diferencia entre las dos versiones, pero contra el rival avanzado funciona mejor la v4. Sin embargo contra el rival intermedio es peor en casi todos los aspectos.

##**Traza de la V4**
Trazas a lo largo de 100 partidas

[BLINKY] 15288 turnos. Veces que se dispara cada regla:
     6258  accionAcosador
     3062  accionBloqueador
     1575  accionDispersor
     2301  accionEmboscador
      780  aprovecharCaza
      783  comestibleSeguro
     1571  finalSinPP
     1838  huirComestibleDisperso
      254  huirComestiblePanico
      433  huirDeLaPPill
     6258  rolAcosador
     3062  rolBloqueador
     9450  rolDispersor
     4602  rolEmboscador
     1588  vigilarUltimasPP
[BLINKY] Veces que gana cada acción:
     1714  emboscar
      664  huir
     1078  huir_disperso
     2256  interceptar
     1068  patrullar
     6970  perseguir
     1538  vigilar_pp
[PINKY] 14831 turnos. Veces que se dispara cada regla:
     4124  accionAcosador
     4555  accionBloqueador
     1587  accionDispersor
     2608  accionEmboscador
     1014  aprovecharCaza
      666  comestibleSeguro
     1573  finalSinPP
     1739  huirComestibleDisperso
      218  huirComestiblePanico
      423  huirDeLaPPill
     4124  rolAcosador
     4555  rolBloqueador
     9522  rolDispersor
     5216  rolEmboscador
     1379  vigilarUltimasPP
[PINKY] Veces que gana cada acción:
     2029  emboscar
      627  huir
     1087  huir_disperso
     3537  interceptar
     1237  patrullar
     4983  perseguir
     1331  vigilar_pp
[INKY] 14539 turnos. Veces que se dispara cada regla:
     3811  accionAcosador
     4054  accionBloqueador
     1645  accionDispersor
     3035  accionEmboscador
      984  aprovecharCaza
      678  comestibleSeguro
     1535  finalSinPP
     1745  huirComestibleDisperso
      249  huirComestiblePanico
      446  huirDeLaPPill
     3811  rolAcosador
     4054  rolBloqueador
     9870  rolDispersor
     6070  rolEmboscador
     1590  vigilarUltimasPP
[INKY] Veces que gana cada acción:
     2471  emboscar
      680  huir
     1082  huir_disperso
     2937  interceptar
     1258  patrullar
     4585  perseguir
     1526  vigilar_pp
[SUE] 14344 turnos. Veces que se dispara cada regla:
     3671  accionAcosador
     3773  accionBloqueador
     2077  accionDispersor
     2777  accionEmboscador
      967  aprovecharCaza
      750  comestibleSeguro
     1486  finalSinPP
     1795  huirComestibleDisperso
      251  huirComestiblePanico
      421  huirDeLaPPill
     3671  rolAcosador
     3773  rolBloqueador
    12462  rolDispersor
     5554  rolEmboscador
     1551  vigilarUltimasPP
[SUE] Veces que gana cada acción:
     2166  emboscar
      657  huir
     1060  huir_disperso
     2775  interceptar
     1453  patrullar
     4748  perseguir
     1485  vigilar_pp

#**Version V5**
La V5 termina la misión Quince reglas de fantasmas que hagan algo. Modifica la accion de emboscar para que mire los cruces a los que va a ir MsPacman.

##**Tests**
300 partidas por versión y rival, semillas 1 a 300, comparando fantasmas.

== puntos: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico                1985 ± 44        1833 ± 42      -151      122  mejor
Intermedio           5749 ± 102       5658 ± 114       -91      306  ruido
Avanzado              7770 ± 99       7467 ± 115      -303      304  ruido
------------------------------------------------------------------------
MEDIA (3)             5168 ± 50        4986 ± 56      -182      149  mejor
v5 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.


== turnos por vida: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico                 618 ± 45         408 ± 32      -210      111  mejor
Intermedio            1965 ± 73        1930 ± 74       -36      209  ruido
Avanzado              3009 ± 73        2935 ± 74       -74      208  ruido
------------------------------------------------------------------------
MEDIA (3)             1864 ± 38        1758 ± 37      -106      105  mejor
v5 es mejor contra 1 rivales, peor contra 0 y no se distingue contra 2.


== fantasmas comidos: v5 frente a v4 (menos es mejor) ==
rival                        v4               v5         D   2·ET_D
Basico              1,87 ± 0,07      1,77 ± 0,07     -0,10     0,21  ruido
Intermedio          5,94 ± 0,14      5,81 ± 0,16     -0,13     0,44  ruido
Avanzado            9,59 ± 0,14      9,19 ± 0,15     -0,40     0,42  ruido
------------------------------------------------------------------------
MEDIA (3)           5,80 ± 0,07      5,59 ± 0,08     -0,21     0,21  ruido
v5 es mejor contra 0 rivales, peor contra 0 y no se distingue contra 3.

La v5 mejora respecto a la V4 tanto en puntos como en turnos por vida.


== puntos: v5 frente a v2 (menos es mejor) ==
rival                        v2               v5         D   2·ET_D
Basico                1918 ± 46        1931 ± 47       +13      131  ruido
Intermedio           4863 ± 111       5474 ± 120      +611      327  peor
Avanzado             7675 ± 111       7881 ± 104      +206      305  ruido
------------------------------------------------------------------------
MEDIA (3)             4819 ± 55        5095 ± 55      +277      155  peor
v5 es mejor contra 0 rivales, peor contra 1 y no se distingue contra 2.

== turnos por vida: v5 frente a v2 (menos es mejor) ==
rival                        v2               v5         D   2·ET_D
Basico                 648 ± 46         455 ± 35      -193      115  mejor
Intermedio            2294 ± 79        1772 ± 68      -522      208  mejor
Avanzado              3184 ± 67        2987 ± 72      -197      196  mejor
------------------------------------------------------------------------
MEDIA (3)             2042 ± 38        1738 ± 35      -304      103  mejor
v5 es mejor contra 3 rivales, peor contra 0 y no se distingue contra 0.

== fantasmas comidos: v5 frente a v2 (menos es mejor) ==
rival                        v2               v5         D   2·ET_D
Basico              1,79 ± 0,08      1,87 ± 0,08     +0,08     0,22  ruido
Intermedio          4,94 ± 0,15      5,61 ± 0,16     +0,67     0,45  peor
Avanzado            9,55 ± 0,16      9,79 ± 0,15     +0,25     0,45  ruido
------------------------------------------------------------------------
MEDIA (3)           5,42 ± 0,08      5,76 ± 0,08     +0,33     0,22  peor
v5 es mejor contra 0 rivales, peor contra 1 y no se distingue contra 2.

Sin embargo, la V5 sigue siendo peor que la V2 

##**Traza de la V5**
Trazas a lo largo de 100 partidas.

[BLINKY] 15795 turnos. Veces que se dispara cada regla:
     5924  accionAcosador
     3564  accionBloqueador
     1785  accionDispersor
     2388  accionEmboscador
      989  aprovecharCaza
      695  comestibleSeguro
     3307  finalSinPP
     1858  huirComestibleDisperso
      276  huirComestiblePanico
      474  huirDeLaPPill
     5924  rolAcosador
     3564  rolBloqueador
    10710  rolDispersor
     4776  rolEmboscador
     1041  vigilarUltimasPP
[BLINKY] Veces que gana cada acción:
     1405  emboscar
      740  huir
     1173  huir_disperso
     2111  interceptar
     1009  patrullar
     8372  perseguir
      985  vigilar_pp
[PINKY] 15357 turnos. Veces que se dispara cada regla:
     4324  accionAcosador
     3879  accionBloqueador
     2141  accionDispersor
     2833  accionEmboscador
     1056  aprovecharCaza
      692  comestibleSeguro
     3248  finalSinPP
     1917  huirComestibleDisperso
      263  huirComestiblePanico
      473  huirDeLaPPill
     4324  rolAcosador
     3879  rolBloqueador
    12846  rolDispersor
     5666  rolEmboscador
      930  vigilarUltimasPP
[PINKY] Veces que gana cada acción:
     1858  emboscar
      729  huir
     1232  huir_disperso
     2545  interceptar
     1332  patrullar
     6791  perseguir
      870  vigilar_pp
[INKY] 15065 turnos. Veces que se dispara cada regla:
     3656  accionAcosador
     3831  accionBloqueador
     2007  accionDispersor
     3314  accionEmboscador
      953  aprovecharCaza
      750  comestibleSeguro
     3241  finalSinPP
     2021  huirComestibleDisperso
      236  huirComestiblePanico
      480  huirDeLaPPill
     3656  rolAcosador
     3831  rolBloqueador
    12042  rolDispersor
     6628  rolEmboscador
      936  vigilarUltimasPP
[INKY] Veces que gana cada acción:
     2083  emboscar
      706  huir
     1281  huir_disperso
     2632  interceptar
     1169  patrullar
     6315  perseguir
      879  vigilar_pp
[SUE] 14694 turnos. Veces que se dispara cada regla:
     3842  accionAcosador
     3487  accionBloqueador
     2566  accionDispersor
     2593  accionEmboscador
     1024  aprovecharCaza
      782  comestibleSeguro
     3193  finalSinPP
     1943  huirComestibleDisperso
      263  huirComestiblePanico
      470  huirDeLaPPill
     3842  rolAcosador
     3487  rolBloqueador
    15396  rolDispersor
     5186  rolEmboscador
      908  vigilarUltimasPP
[SUE] Veces que gana cada acción:
     1793  emboscar
      725  huir
     1169  huir_disperso
     2329  interceptar
     1260  patrullar
     6562  perseguir
      856  vigilar_pp

