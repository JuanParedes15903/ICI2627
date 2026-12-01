# Notas · Práctica 5
# Alfabeta
Medimos con torneo.py y las reglas del concurso: 1 s por jugada, 60 s de reloj por partida, 200 medias jugadas y derrota por tiempo. 16 partidas contra cada rival (8 aperturas, con los dos colores). Rivales: AlfaBeta2 y AlfaBeta3 de la plantilla, Stockfish 19 con UCI_Elo 1320, 1600 y 2000, y Sunfish. El Elo de los Stockfish es el suyo; el resto lo estimamos con las partidas. Con 96 partidas por versión, menos de unos 80 Elo de diferencia es ruido.

## Experimentos

### Profundidad de alfa-beta (Minimax de la guía)
Con comparar.py, contra Aleatorio, Voraz y AlfaBeta2 (48 partidas por versión, 0,3 s por jugada): ab1 56 %, ab2 86 %, ab3 100 % y ab4 96 %, pero ab4 tarda 1,4 s por jugada y pasa de 0,5 s en el 82 % de las jugadas. Con 0,3 s, la mejor profundidad fija es 3.

### v1 · la base de la guía
El Minimax con alfa-beta de la guía, a profundidad fija: mira todas las jugadas hasta esa profundidad y valora las posiciones solo por el material. Sirve de base para el resto, que heredan de ella. Nunca pasa del tiempo normal.

**Elo aproximado:** ≈887 a profundidad 2 y ≈1095 a profundidad 3.

### v2 · heurística del centro de la guía
La v1 más la heurística de ejemplo de la guía: suma 0,1 por cada pieza propia en d4, e4, d5 y e5, y resta lo mismo por las del rival. A profundidad 2 sale peor que la v1 y a profundidad 3 mejor, así que no aporta nada claro.

**Elo aproximado:** ≈783 a profundidad 2 y ≈1180 a profundidad 3.

### v3 · poda en la raíz y ordenación
Dos mejoras de la búsqueda. Cada jugada de la raíz se busca sabiendo ya el mejor valor encontrado, así que se poda en cuanto se ve que no lo supera. Y las jugadas se ordenan para podar antes: primero las capturas (la pieza comida más valiosa con el atacante más barato), luego las promociones, luego las jugadas que ya provocaron una poda en ese mismo nivel y por último las que más podas han provocado en la búsqueda. Elige la misma jugada evaluando de 939 a 90 posiciones a profundidad 2. A profundidad 4 es la única que pierde partidas por tiempo (8, con jugadas de hasta 2,25 s).

**Elo aproximado:** ≈755 a profundidad 2, ≈1102 a profundidad 3 y ≈1095 a profundidad 4.

### v4 · tabla de transposiciones
A una misma posición se llega por caminos distintos, así que se guarda en un diccionario lo que valió cada posición, a qué profundidad se buscó, si el valor es exacto o solo una cota, y cuál fue su mejor jugada. Si la posición vuelve a salir y ya se buscó igual de hondo, se usa ese valor; si no, al menos se prueba primero la jugada guardada. A profundidad fija evalúa un 9 % menos y tarda lo mismo, y a profundidad 4 ya no pierde ninguna partida por tiempo.

**Elo aproximado:** ≈1117 a profundidad 3 y ≈1173 a profundidad 4.

### v5 · profundización iterativa
En vez de una profundidad fija, busca a profundidad 1, luego 2, luego 3… mientras le quede tiempo (como mucho el 80 %), y cada vuelta empieza por la mejor jugada de la anterior. Si el tiempo se acaba a mitad de una vuelta, juega lo de la última vuelta completa. Nunca se queda sin reloj ni pierde por tiempo, pero solo usa 0,42 s por jugada.

**Elo aproximado:** ≈1200.

### v5b · todo el tiempo y vueltas a medias
La v5 aprovechando mejor el tiempo: usa el segundo entero, y hasta 1,3 veces si la mejor jugada empeora mucho al mirar más hondo. Si una vuelta se corta a medias, no la tira: juega la mejor de las jugadas que ya terminó de mirar. Llega más hondo que la v5 (4,28 de media frente a 3,94), pero se queda sin reloj en 11 de 96 partidas y empata el 25 % repitiendo jugadas.

**Elo aproximado:** ≈1200.

### v6 · v4 + v5b
Junta la tabla de transposiciones de la v4 con la profundización iterativa de la v5b, así que lo calculado en una vuelta sirve en la siguiente y en la jugada siguiente. Pero la tabla no sabe que repetir una posición son tablas, y empata el 22 % de las partidas repitiendo jugadas.

**Elo aproximado:** ≈1260.

### v6b · las repeticiones son tablas
Si durante la búsqueda se llega a una posición que ya salió antes, vale 0 (tablas), sin seguir buscando y sin guardarla en la tabla. Así, ganando evita repetir y perdiendo lo busca. Las tablas por repetición bajan del 22 % al 8 %.

**Elo aproximado:** ≈1286.

### v7 · nuestra heurística
Además del material, valora la posición con 6 términos, siempre lo propio menos lo del rival: ataques al centro, enroque, estructura de peones (conectados, doblados y aislados), torres y damas en columnas abiertas, piezas (defendidas, movilidad y desarrollo) y seguridad del rey (líneas abiertas y saltos de caballo hacia él). Son 18 parámetros con pesos puestos a mano, en puntos de peón.

**Elo aproximado:** ≈1319.

### v7b · amenazas
Añade un término que resta por cada pieza propia atacada: todo su valor si no está defendida, o la diferencia si la ataca una pieza más barata. Pesa más si le toca mover al rival, que puede comérsela ya, y menos si nos toca a nosotros, que aún podemos salvarla.

**Elo aproximado:** ≈1529.

### v8 · pesos ajustados con calibración
Los 19 pesos de la v7b ajustados jugando: en cada paso se juegan 2 partidas entre los pesos un poco por encima y un poco por debajo, y los pesos se mueven hacia los que ganan. Fueron 15 136 parejas de partidas en unas 12 h. La calibración anula el centro, baja el enroque y los peones doblados y aislados, y sube el desarrollo, la movilidad y las amenazas. Se queda sin reloj en 23 de 96 partidas. Analizando sus partidas con Stockfish,la mayoria de las derrotas ocurren en la apertura o el medio juego. Algunas por tacticas que no es tan bueno como para enter o pérdida de posición poco a poco.

**Elo aproximado:** ≈1592.

### v9 · búsqueda de quietud
Al llegar a profundidad 0 no valora la posición sin más: si hay capturas pendientes, sigue mirando solo las capturas hasta que la posición queda tranquila, para no valorar a mitad de un cambio de piezas. Quien mueve no está obligado a capturar, y se saltan las capturas que no pueden mejorar el resultado. Apenas cuesta profundidad (3,58 de media frente a 3,62 de la v8) y con 1 s juega igual que la v8. A 0,3 s por jugada sí la mejoraba (≈1561 frente a ≈1459, y 72 % en directo). Se queda sin reloj en 14 de 96 partidas.

**Elo aproximado:** ≈1573.

### v9b · ordenar las jugadas sin captura por la evaluación
En los nodos con 3 o más niveles por debajo, ordena las jugadas sin captura por cómo queda la posición después de hacerlas, para podar antes. No poda más (a profundidad 4 mira las mismas posiciones) y, como evaluar cuesta tiempo, con 1 s llega menos hondo (4,06 frente a 4,52). Juega igual que la v9.

**Elo aproximado:** ≈1586.

### v10 · gestión del reloj
Lleva la cuenta del reloj de partida en atributos y reparte lo que queda entre las jugadas que faltan, con 3 s de reserva. Piensa más con el rey o piezas en peligro, y menos en las primeras jugadas, en el final o con pocas jugadas posibles. Con una sola jugada legal juega al instante, y con una captura que gana mucho piensa poco. Además, guarda la respuesta que espera del rival y lo que jugaría después: si el rival la juega, piensa menos, y si lo preparado es una captura que gana mucho, la juega sin pensar. Nunca se queda sin reloj ni pasa de 1,5 veces su tiempo, pero solo gasta 27 de los 60 s. Contra la v9, 41 % (48 partidas).

**Elo aproximado:** ≈1510.

### v10b · tramos de reloj y tope
La v10 gastando más reloj. Si queda reloj de sobra para lo que puede durar la partida, usa 1,4 veces el tiempo de la jugada; si queda suficiente, el segundo entero; y si no, reparte como la v10, pero ahorrando menos. Ninguna jugada pasa de 1,4 veces su tiempo. Gasta 32 s sin quedarse nunca sin reloj ni pasar de 1,5 veces (la jugada más larga, 1,35 s). Contra la v9, 56 %, y contra la v10, 59 % (48 partidas cada una).

**Elo aproximado:** ≈1529.

## Retos

- **Búsqueda de quietud, dorado (MinimaxV9)**. Al llegar a profundidad 0 sigue solo con las capturas (sin las que no pueden mejorar alfa ni las que pierden material) hasta que la posición queda tranquila. Apenas cuesta profundidad (3,58 de media frente a 3,62 de la v8), pero con las reglas del concurso no se nota en el Elo (≈1573 frente a ≈1592, dentro del ruido). A 0,3 s por jugada sí subía, de ≈1459 a ≈1561, y le ganaba a la v8 el 72 % (8-7-1).
- **Tabla de transposiciones, dorado (MinimaxV4)**. A profundidad fija evalúa un 9 % menos y tarda lo mismo: p3 ≈1117 frente a ≈1102, y p4 ≈1173 frente a ≈1095 (la v3-p4 pierde 8 partidas por tiempo y la v4-p4 ninguna). Juntándola con la v5b (MinimaxV6, v4 + v5b) sube a ≈1260, pero empata el 22 % de las partidas repitiendo jugadas; contando las repeticiones como tablas (MinimaxV6b) bajan al 8 % y sube a ≈1286.
- **Profundización iterativa, violeta (MinimaxV5 y MinimaxV5b)**. Las dos juegan contra AlfaBeta2 y AlfaBeta3 sin perder ninguna partida por tiempo. La v5 nunca se queda sin reloj, pero solo usa 0,42 s por jugada (≈1200 Elo). La v5b usa todo el tiempo y las vueltas a medias y llega más hondo (4,28 frente a 3,94), pero se queda sin reloj en 11 de 96 partidas y empata el 25 % repitiendo jugadas: el mismo Elo (≈1200).
- **Gestionar el tiempo, azul (MinimaxV10 y MinimaxV10b)**. La v9 se queda sin reloj en 14 de 96 partidas y la v8 en 23, y hacen 37 y 60 jugadas de más de 1,5 veces su tiempo, que solo se salvan por los 0,05 s de margen. La v10 lleva el reloj en atributos y reparte un presupuesto por jugada (más con el rey o piezas en peligro, menos en el final, al instante con una sola jugada legal, y menos con una captura que gana material o si el rival juega la respuesta prevista): nunca se queda sin reloj ni pasa de 1,5 veces, pero solo gasta 27 s y queda en ≈1510 Elo, con un 41 % contra la v9 (48 partidas). La v10b gasta más (32 s, nunca más de 1,35 s por jugada): ≈1529 Elo, tampoco se queda sin reloj ni pasa de 1,5 veces, y le gana a la v9 el 56 % y a la v10 el 59 % (48 partidas cada una).
- **Vuestra heurística, violeta (MinimaxV7 y MinimaxV7b)**. La v7 suma 6 términos con 18 parámetros (centro, enroque, peones, columnas, piezas y rey): ≈1319 frente a ≈1286 sin heurística (v6b), cuando la del centro de la guía no aportaba nada. La v7b añade las amenazas (piezas atacadas y mal defendidas) y sube a ≈1529.


| Modelo | SF2000 | Sunfish | SF1600 | SF1320 | AB3 | AB2 | G-E-P | Total | Elo |
|---|---:|---:|---:|---:|---:|---:|:---:|---:|---:|
| Stockfish2000 | — | 88 % | 78 % | 94 % | 100 % | 100 % | 72-3-5 | 92 % | 2000 |
| Sunfish | 12 % | — | 31 % | 75 % | 100 % | 100 % | 49-4-27 | 64 % | ≈1651 |
| Stockfish1600 | 22 % | 69 % | — | 75 % | 94 % | 97 % | 53-8-19 | 71 % | 1600 |
| v8 | 19 % | 47 % | 28 % | 84 % | 100 % | 100 % | 57-7-32 | 63 % | ≈1592 |
| v9b | 22 % | 44 % | 31 % | 78 % | 100 % | 100 % | 56-8-32 | 62 % | ≈1586 |
| v9 | 6 % | 50 % | 38 % | 75 % | 100 % | 100 % | 55-8-33 | 61 % | ≈1573 |
| v10b | 12 % | 16 % | 31 % | 88 % | 100 % | 100 % | 53-5-38 | 58 % | ≈1529 |
| v7b | 6 % | 25 % | 41 % | 75 % | 100 % | 100 % | 53-5-38 | 58 % | ≈1529 |
| v10 | 9 % | 19 % | 34 % | 75 % | 100 % | 100 % | 52-4-40 | 56 % | ≈1510 |
| Stockfish1320 | 6 % | 25 % | 25 % | — | 84 % | 97 % | 35-6-39 | 48 % | 1320 |
| v7 | 6 % | 9 % | 6 % | 31 % | 91 % | 100 % | 36-6-54 | 41 % | ≈1319 |
| v6b | 6 % | 0 % | 9 % | 47 % | 66 % | 100 % | 31-11-54 | 38 % | ≈1286 |
| v6 | 6 % | 0 % | 16 % | 47 % | 59 % | 88 % | 24-21-51 | 36 % | ≈1260 |
| v5b | 6 % | 3 % | 6 % | 28 % | 69 % | 75 % | 18-24-54 | 31 % | ≈1200 |
| v5 | 0 % | 3 % | 9 % | 31 % | 62 % | 81 % | 16-28-52 | 31 % | ≈1200 |
| v2-p3 | 3 % | 0 % | 6 % | 25 % | 56 % | 88 % | 22-13-61 | 30 % | ≈1180 |
| v4-p4 | 3 % | 0 % | 6 % | 28 % | 62 % | 75 % | 15-26-55 | 29 % | ≈1173 |
| AlfaBeta3 | 0 % | 0 % | 6 % | 16 % | — | 97 % | 16-6-58 | 24 % | ≈1130 |
| v4-p3 | 3 % | 0 % | 9 % | 12 % | 44 % | 81 % | 13-22-61 | 25 % | ≈1117 |
| v3-p3 | 0 % | 0 % | 3 % | 16 % | 44 % | 81 % | 14-18-64 | 24 % | ≈1102 |
| v3-p4 | 0 % | 0 % | 6 % | 25 % | 50 % | 59 % | 7-31-58 | 23 % | ≈1095 |
| v1-p3 | 0 % | 0 % | 0 % | 16 % | 41 % | 84 % | 20-5-71 | 23 % | ≈1095 |
| AlfaBeta2 | 0 % | 0 % | 3 % | 3 % | 3 % | — | 0-3-77 | 2 % | ≈914 |
| v1-p2 | 0 % | 0 % | 3 % | 0 % | 6 % | 53 % | 5-10-81 | 10 % | ≈887 |
| v2-p2 | 0 % | 0 % | 3 % | 3 % | 0 % | 28 % | 2-7-87 | 6 % | ≈783 |
| v3-p2 | 0 % | 0 % | 3 % | 0 % | 0 % | 22 % | 0-9-87 | 5 % | ≈755 |

## Tiempo con el reloj de 60 s

| Modelo | Tiempo medio por jugada | Reloj gastado (media) | Reloj gastado (máximo en una partida) | Cuántas partidas se queda sin reloj | Jugadas de más de 1,5× (sin margen) | Derrotas por tiempo | Jugada más larga | Profundidad |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| v8 | 0,89 s | 37,8 s | 62,8 s | 23/96 | 60 | 0 | 1,36 s | 3,62 |
| v9b | 0,92 s | 35,9 s | 62,6 s | 12/96 | 18 | 0 | 1,33 s | 3,64 |
| v9 | 0,93 s | 36,9 s | 62,8 s | 14/96 | 37 | 0 | 1,35 s | 3,58 |
| v10b | 0,84 s | 32,2 s | 56,8 s | 0/96 | 0 | 0 | 1,35 s | 3,34 |
| v7b | 0,95 s | 40,4 s | 63,1 s | 23/96 | 25 | 0 | 1,36 s | 3,71 |
| v10 | 0,69 s | 27,0 s | 52,9 s | 0/96 | 0 | 0 | 1,34 s | 3,15 |
| v7 | 0,98 s | 40,6 s | 62,9 s | 22/96 | 20 | 0 | 1,37 s | 3,76 |
| v6b | 0,86 s | 39,7 s | 62,3 s | 20/96 | 6 | 0 | 1,33 s | 4,28 |
| v5b | 0,92 s | 38,1 s | 62,3 s | 11/96 | 6 | 0 | 1,33 s | 4,28 |
| v5 | 0,42 s | 17,8 s | 51,2 s | 0/96 | 0 | 0 | 0,82 s | 3,94 |
| v3-p4 | 0,40 s | 14,6 s | 32,9 s | 0/96 | 9 | 8 | 2,25 s | fija |
| v4-p4 | 0,35 s | 13,5 s | 37,0 s | 0/96 | 0 | 0 | 1,41 s | fija |
| v1/v2/v3 a p2–p3 y v4-p3 | 0,01–0,33 s | 0,3–12 s | ≤34,4 s | 0/96 | 0 | 0 | ≤1,07 s | fija |

Cuántas partidas se queda sin reloj: las partidas en las que se le acaba el reloj de 60 s. Con un reloj de ajedrez normal las perdería; en el concurso sigue jugando con 0,05 s por jugada. Por eso el máximo gastado puede pasar de 60 s.


# MCTS 
Para todas las pruebas se han utilizado los siguientes rivales:
    "Aleatorio": lambda: Aleatorio(),
    "Voraz": lambda: Voraz(),
    "AlfaBeta2": lambda: AlfaBeta(2)

## Experimentos

### MCTS primera versión
Las siguientes pruebas se han realizado todas con un tiempo por jugada de 0.3 y las iteraciones por defecto con los siguientes modelos:

"mcts": lambda: MCTS(),
"mcts-c03": lambda: MCTS(c=0.3),
"mcts-voraz": lambda: MCTS(c=0.3, profundidad=0),
"mcts-profundo": lambda: MCTS(c=3, profundidad=25),
"mcts-cAlto-pBajo": lambda: MCTS(c=3, profundidad=0),
"mcts-cBajo-pAlto": lambda: MCTS(c=0.3, profundidad=25),
"ab2": lambda: Minimax(profundidad=2)

que han dado los siguientes resultados:

mcts                    100% ±0 (16-0-0)      78% ±16 (10-5-1)        3% ±6 (0-1-15)       60% ±13
mcts-c03                100% ±0 (16-0-0)      88% ±14 (13-2-1)        0% ±0 (0-0-16)       62% ±14
mcts-voraz              100% ±0 (16-0-0)      81% ±18 (12-2-2)        0% ±0 (0-0-16)       60% ±14
mcts-profundo           100% ±0 (16-0-0)      25% ±18 (2-4-10)        0% ±0 (0-0-16)       42% ±14
mcts-cAlto-pBajo        100% ±0 (16-0-0)       94% ±9 (14-2-0)       9% ±14 (1-1-14)       68% ±13
mcts-cBajo-pAlto        94% ±12 (15-0-1)       53% ±19 (5-7-4)        0% ±0 (0-0-16)       49% ±13
mctsab2                 100% ±0 (16-0-0)      100% ±0 (16-0-0)       47% ±23 (6-3-7)       82% ±11

Ninguna variante supera claramente a la base: c03 y cAlto-pBajo obtienen mejores porcentajes frente a Voraz (88% y 94% frente a 78%), pero con intervalos solapados. Lo que pareciera que es claro es que profundidad=25 empeora el rendimiento, sobre todo con c=3 (25% frente a Voraz), lo que atribuimos al ruido de las simulaciones aleatorias largas y al menor número de iteraciones. Ninguna versión puntúa contra AlfaBeta2, lo que apunta a una limitación común del diseño: el árbol no modela al rival como adversario.

Para confirmar estas teorías, se han eliminado los modelos que parecían menos prometedores, sustituyéndolos por modelos para comprobar la teoría de si mayor profundidad implica peor rendimiento, o al contrario, si menor profundidad significa mejor rendimiento, y se han mantenido aquellos que parecían que tenían algún tipo de mejora. Estos son los modelos que se han usado para esta ronda:

"mcts": lambda: MCTS(),
"mcts-c03": lambda: MCTS(c=0.3),
"mcts-p25": lambda: MCTS(profundidad=25),
"mcts-p0": lambda: MCTS(profundidad=0),
"mcts-cAlto-pBajo": lambda: MCTS(c=3, profundidad=0),
"ab2": lambda: Minimax(profundidad=2),

que han generado estos resultados:

mcts                    100% ±0 (16-0-0)      81% ±18 (12-2-2)        3% ±6 (0-1-15)       61% ±14
mcts-c03                100% ±0 (16-0-0)      88% ±14 (13-2-1)        0% ±0 (0-0-16)       62% ±14
mcts-p25                 97% ±6 (15-1-0)        3% ±6 (0-1-15)        0% ±0 (0-0-16)       33% ±13
mcts-p0                 100% ±0 (16-0-0)      81% ±15 (11-4-1)        0% ±0 (0-0-16)       60% ±14
mcts-cAlto-pBajo        100% ±0 (16-0-0)      84% ±15 (12-3-1)        0% ±0 (0-0-16)       61% ±14
ab2                      97% ±6 (15-1-0)       97% ±6 (15-1-0)       34% ±20 (3-5-8)       76% ±11

Como se puede comprobar, sin ningún atributo adicional, aumentar la profundidad empeora considerablemente los resultados. Por otro lado, ahora mcts-cAlto-pBajo y mcts-c03 se intercambian en posiciones, siendo que mcts-c03 pasa a ser el que mejor resultados obtiene, lo que podría implicar que los resultados del experimento anterior eran debido al ruido, y ambos modelos están más empatados de lo que podría haber parecido en un principio. Con esto, se decide que en los siguientes experimentos se añadirá una heurística que incentive las jugadas que toman posesión del centro del tablero, y penaliza las jugadas que dejan material expuesto a que lo capture el rival. 
### MCTS-heur: Reto Vuestra heurística
Las funciones de puntos_centro, perdida_max y hacer_recompensa del fichero mcts.py son las funciones que componen la heurística para este experimento. Los modelos que se han usado son estos:

"mcts": lambda: MCTS(),
"mcts-heur-p0": lambda: MCTS_heur(profundidad=0, recompensa=hacer_recompensa(1.0, 1.0)),
"mcts-heur-p4": lambda: MCTS_heur(profundidad=4, recompensa=hacer_recompensa(1.0, 1.0)),
"mcts-centro-p0": lambda: MCTS_heur(profundidad=0, recompensa=hacer_recompensa(1.0, 0.0)),
"mcts-expuesto-p0": lambda: MCTS_heur(profundidad=0, recompensa=hacer_recompensa(0.0, 1.0)),
"ab2": lambda: Minimax(profundidad=2),

y los resultados que han salido son los siguientes:
mcts                    100% ±0 (16-0-0)       66% ±18 (7-7-2)        0% ±0 (0-0-16)       55% ±13
mcts-heur-p0            100% ±0 (16-0-0)      88% ±11 (12-4-0)        0% ±0 (0-0-16)       62% ±13
mcts-heur-p4            100% ±0 (16-0-0)      72% ±20 (10-3-3)        0% ±0 (0-0-16)       57% ±14
mcts-centro-p0           97% ±6 (15-1-0)      91% ±10 (13-3-0)        0% ±0 (0-0-16)       62% ±13
mcts-expuesto-p0        100% ±0 (16-0-0)       97% ±6 (15-1-0)       6% ±12 (1-0-15)       68% ±13
ab2                     100% ±0 (16-0-0)      100% ±0 (16-0-0)       47% ±21 (5-5-6)       82% ±10

Como se puede ver, salvo en el caso del modelo mcts-expuesto-p0, que es el que juega de la forma más segura posible, no hay un aumento muy significativo en relación al modelo base, aunque sí que se puede ver que, en este experimento, todos han sido ligeramente mejores que el modelo base, aunque lo más probable es que haya sido suerte y no mejoría. Aunque, viendo que todos los modelos tienen una profundidad baja, usar el modelo base no es la mejor comparativa, ya que usa profundidad 10, por lo que el siguiente experimento consistirá en repetir con los modelos de heurística, con más partidas (64 en total) y comparando con el modelo mcts-p0: 
mcts-p0                  99% ±2 (63-1-0)      84% ±7 (47-13-4)        2% ±3 (0-3-61)        62% ±7
mcts-heur-p0            100% ±0 (64-0-0)       92% ±5 (55-8-1)        1% ±2 (0-1-63)        64% ±7
mcts-heur-p4            100% ±0 (64-0-0)      81% ±8 (46-12-6)        0% ±0 (0-0-64)        60% ±7
mcts-centro-p0          100% ±0 (64-0-0)      87% ±7 (50-11-3)        2% ±3 (1-0-63)        63% ±7
mcts-expuesto-p0        100% ±0 (64-0-0)       92% ±6 (57-4-3)        2% ±2 (0-2-62)        65% ±7
ab2                      98% ±3 (61-3-0)      100% ±0 (64-0-0)     50% ±10 (22-20-22)        83% ±5

Como se puede ver en los resultados de la simulación, no hay una mejora real con ninguno de los modelos, siendo que el que mejores resultados tiene es mcts-expuesto-p0, pero está dentro de lo que se consideraría ruido, aunque eso sería mirando el total, ya que, si se miran las partidas contra los oponentes de forma individual, se puede observar que mcts-expuesto-p0 gana mucho más y de forma más consistente, contra el rival Voraz, por lo que sí que hay una mejoría en ese apartado, aunque luego todos pierdan contra AlfaBeta2. La partida que gana mcts-centro-p0 seguramente sea suerte y nada a tener en cuenta.

El siguiente y último experimento que se ha hecho con la heurística ha sido añadir que tenga en cuenta que, a medida que avanzan los peones, se van haciendo cada vez más valiosos, pues están más cerca de coronar y convertirse en damas, haciendo además que cuantas menos piezas queden en el tablero se tenga en cuenta también y aumente el valor de cada peón progresivamente. Los resultados de los diferentes experimentos han sido los siguientes:

Estos han sido los modelos a probar:
    "mcts-p0": lambda: MCTS(profundidad=0),
    "mcts-expuesto-p0": lambda: MCTS_heur(profundidad=0, recompensa=hacer_recompensa(0.0, 1.0, 0.0)),
    "mcts-peones-p0": lambda: MCTS_heur(profundidad=0, recompensa=hacer_recompensa(0.0, 0.0, 1.0)),
    "mcts-peones-expuestos": lambda: MCTS_heur(profundidad=0, recompensa=hacer_recompensa(0.0, 1.0, 1.0)),
    "mcts-heur": lambda: MCTS_heur(profundidad=0, recompensa=hacer_recompensa(1.0, 1.0, 1.0)),
    "ab2": lambda: Minimax(profundidad=2),

Y estos los resultados:
mcts-p0                       97% ±4 (61-2-1)       88% ±7 (52-8-4)        2% ±3 (0-3-61)        62% ±7
mcts-expuesto-p0              99% ±2 (63-1-0)       91% ±7 (56-4-4)        4% ±5 (2-1-61)        65% ±7
mcts-peones-p0                98% ±2 (62-2-0)       91% ±6 (55-7-2)        2% ±3 (0-3-61)        64% ±7
mcts-peones-expuestos        100% ±0 (64-0-0)       88% ±7 (52-8-4)        4% ±5 (2-1-61)        64% ±7
mcts-heur                    100% ±0 (64-0-0)      76% ±9 (42-13-9)        1% ±2 (0-1-63)        59% ±7
ab2                           99% ±2 (63-1-0)       99% ±2 (63-1-0)     48% ±10 (21-20-23)        82%±5

"mcts-p0" se ha usado como modelo de referencia sin heurística, para tener un benchmark de si se han producido mejoras al introducir la heurística o no. Viendo los resultados, ninguna de las heurísticas añadidas (material expuesto, centro, peones pasados y sus combinaciones) produjo una mejora detectable frente a mcts-p0 contra Voraz (diferencias acumuladas entre -7 y +3 puntos, con errores típicos de ~3 puntos). Contra AlfaBeta2 todas puntúan entre el 1% y el 7%. Con el tamaño de muestra empleado no pueden descartarse efectos menores de 5 puntos, y la heurística de peones apenas se ejercita en partidas que parten de aperturas. Sin embargo, se opta por adoptar mcts-expuesto-p0 como versión final. Aunque ninguna heurística mostró una mejora estadísticamente detectable frente a mcts-p0 (+3 puntos acumulados contra Voraz, con un error típico de ~3), esta es la única con una justificación previa sólida (evitar piezas expuestas), la más simple, y nunca quedó claramente por debajo de la base. La elección se basa en ese criterio y no en una ventaja demostrada.

### MCTSRivales: reto El rival también elige
Esta versión considera que el rival va a elegir la jugada que menos beneficie al jugador, por lo que debería hacer estimaciones más realistas a la hora de elegir los próximos movimientos.
Para elegir los mejores parámetros de MCTSRivales se han hecho las siguientes pruebas:
Para elegir el mejor c se han puesto los siguientes casos: 
    "riv-c03": lambda: MCTSRivales(c=0.3, profundidad=0),
    "riv-c05": lambda: MCTSRivales(c=0.5, profundidad=0),
    "riv-c08": lambda: MCTSRivales(c=0.8, profundidad=0),
    "riv-c14": lambda: MCTSRivales(c=1.4, profundidad=0)

Que han dado los siguientes resultados:
            
riv-c03         98% ±2 (62-2-0)       99% ±2 (63-1-0)       13% ±8 (6-5-53)        70% ±6
riv-c05         99% ±2 (63-1-0)       95% ±5 (58-5-1)       10% ±7 (5-3-56)        68% ±7
riv-c08         98% ±2 (62-2-0)      92% ±5 (54-10-0)        9% ±7 (4-4-56)        67% ±6
riv-c14        100% ±0 (64-0-0)       98% ±3 (61-3-0)        2% ±2 (0-2-62)        66% ±7

El que mejor resultado ha tenido es el c=0.3, por lo que continuamos con ese.

Después elegimos la profundidad con los siguientes casos:
    "riv-p0": lambda: MCTSRivales(c=0.3, profundidad=0),
    "riv-p2": lambda: MCTSRivales(c=0.3, profundidad=2),
    "riv-p4": lambda: MCTSRivales(c=0.3, profundidad=4),
    "riv-p6": lambda: MCTSRivales(c=0.3, profundidad=6),
    "riv-p8": lambda: MCTSRivales(c=0.3, profundidad=8)

Y han dado los siguientes resultados:
riv-p0        100% ±0 (64-0-0)       98% ±3 (61-3-0)        9% ±7 (5-2-57)        69% ±7
riv-p2        100% ±0 (64-0-0)       95% ±5 (59-3-2)        3% ±3 (0-4-60)        66% ±7
riv-p4         98% ±2 (62-2-0)       95% ±5 (59-3-2)        2% ±2 (0-2-62)        65% ±7
riv-p6         99% ±2 (63-1-0)       94% ±6 (59-2-3)        2% ±2 (0-2-62)        65% ±7
riv-p8         99% ±2 (63-1-0)       89% ±7 (55-4-5)        2% ±3 (1-1-62)        64% ±7

El que mejor resultado ha dado ha sido la profundidad 0, por lo que las próximas pruebas se harán con esta profundidad.

Por ultimo se han probado las recompensas:

    "riv-material": lambda: MCTSRivales(c=0.3, profundidad=0),
    "riv-centro": lambda: MCTSRivales(c=0.3, profundidad=0, recompensa=hacer_recompensa(1.0, 0.0)),
    "riv-expuesto": lambda: MCTSRivales(c=0.3, profundidad=0, recompensa=hacer_recompensa(0.0, 1.0)),
    "riv-ambas": lambda: MCTSRivales(c=0.3, profundidad=0, recompensa=hacer_recompensa(1.0, 1.0)),

El resultado final:
riv-material         98% ±2 (62-2-0)       93% ±4 (55-9-0)        9% ±7 (5-1-58)        67% ±7
riv-centro           98% ±2 (62-2-0)      89% ±5 (50-14-0)        6% ±5 (2-4-58)        65% ±7
riv-expuesto         99% ±2 (63-1-0)       95% ±5 (58-5-1)     26% ±10 (12-9-43)        73% ±6
riv-ambas            99% ±2 (63-1-0)       97% ±3 (60-4-0)      23% ±9 (7-15-42)        73% ±6

Finalmente nos quedamos con riv-expuesto.

Para comparar con la version anterior:
    "mcts-expuesto-p0": lambda: MCTS(profundidad=0, recompensa=hacer_recompensa(0.0, 1.0)),
    "riv-expuesto": lambda: MCTSRivales(c=0.3, profundidad=0, recompensa=hacer_recompensa(0.0, 1.0))

Resultado:
mcts-expuesto-p0         98% ±2 (62-2-0)       91% ±7 (57-3-4)        8% ±6 (2-6-56)        66% ±7
riv-expuesto               98% ±2 (62-2-0)      100% ±0 (64-0-0)      18% ±8 (6-11-47)        72% ±6

La versión con los rivales ha dado un mejor resultado, sobre todo con el rival más duro, por lo que las próximas clases implementadas heredarán de esta.

### MCTSTiempo: reto Gestionar el tiempo
Esta clase está implementada para ahorrar tiempo de selección, permitiendo así seleccionar una solución más rápidamente para el concurso y eliminando ruido de la selección.

Para probar la c se usaron los siguientes casos:
    "tiempo-c03": lambda: MCTSTiempo(c=0.3),
    "tiempo-c05": lambda: MCTSTiempo(c=0.5),
    "tiempo-c07": lambda: MCTSTiempo(c=0.7),
    "tiempo-c10": lambda: MCTSTiempo(c=1.0)

Y se obtuvieron los siguientes resultados:
tiempo-c03         99% ±2 (63-1-0)     72% ±10 (39-14-11)        1% ±2 (0-1-63)        57% ±7
tiempo-c05        100% ±0 (64-0-0)      81% ±8 (46-12-6)        3% ±4 (1-2-61)        61% ±7
tiempo-c07        100% ±0 (64-0-0)       88% ±7 (54-5-5)        5% ±5 (2-3-59)        65% ±7
tiempo-c10         99% ±2 (63-1-0)     62% ±11 (33-13-18)        2% ±3 (1-0-63)        54% ±7

Finalmente nos quedamos con c=0.7.

Para probar la profundidad se usaron los siguientes casos:
    "tiempo-p0": lambda: MCTSTiempo(c=0.7, profundidad=0),
    "tiempo-p1": lambda: MCTSTiempo(c=0.7, profundidad=1),
    "tiempo-p2": lambda: MCTSTiempo(c=0.7, profundidad=2),
    "tiempo-p3": lambda: MCTSTiempo(c=0.7, profundidad=3),
    "tiempo-p4": lambda: MCTSTiempo(c=0.7, profundidad=4),
    "tiempo-p5": lambda: MCTSTiempo(c=0.7, profundidad=5),
    "tiempo-p6": lambda: MCTSTiempo(c=0.7, profundidad=6),
    "tiempo-p7": lambda: MCTSTiempo(c=0.7, profundidad=7),


Se han obtenido los siguientes resultados:
tiempo-p0         98% ±2 (62-2-0)       92% ±6 (56-6-2)       15% ±9 (8-3-53)        68% ±6
tiempo-p1         99% ±2 (63-1-0)       91% ±6 (55-6-3)        8% ±6 (2-6-56)        66% ±7
tiempo-p2        100% ±0 (64-0-0)       93% ±6 (58-3-3)        5% ±5 (2-2-60)        66% ±7
tiempo-p3         98% ±2 (62-2-0)       93% ±5 (57-5-2)        2% ±3 (1-1-62)        65% ±7
tiempo-p4        100% ±0 (64-0-0)       91% ±7 (57-3-4)        1% ±2 (0-1-63)        64% ±7
tiempo-p5         99% ±2 (63-1-0)       93% ±6 (58-3-3)        5% ±5 (2-2-60)        66% ±7
tiempo-p6         98% ±3 (62-1-1)       92% ±6 (56-6-2)        2% ±3 (1-0-63)        64% ±7
tiempo-p7         99% ±2 (63-1-0)       92% ±6 (56-6-2)        2% ±3 (0-3-61)        65% ±7

Como en versiones anteriores, la profundidad que mejores resultados ha sacado es 0.

Por ultimo se han comprobado las recompensas:
    "tiempo-material": lambda: MCTSTiempo(c=0.3, profundidad=0),
    "tiempo-centro": lambda: MCTSTiempo(c=0.3, profundidad=0, recompensa=hacer_recompensa(1.0, 0.0)),
    "tiempo-expuesto": lambda: MCTSTiempo(c=0.3, profundidad=0, recompensa=hacer_recompensa(0.0, 1.0)),
    "tiempo-ambas": lambda: MCTSTiempo(c=0.3, profundidad=0, recompensa=hacer_recompensa(1.0, 1.0))

Y han dado los siguientes resultados:
tiempo-material         98% ±3 (61-3-0)       98% ±3 (61-3-0)     35% ±10 (14-17-33)        77% ±6
tiempo-centro          100% ±0 (64-0-0)       95% ±4 (58-6-0)     34% ±11 (16-11-37)        76% ±6
tiempo-expuesto         98% ±2 (62-2-0)       96% ±4 (60-3-1)      27% ±9 (10-14-40)        74% ±6
tiempo-ambas           100% ±0 (64-0-0)       99% ±2 (63-1-0)       20% ±9 (8-9-47)        73% ±6

Para comparar con las versiones anteriores usamos tanto tiempo-material como tiempo-centro ya que han conseguido resultados parecidos.
    "tiempo-material": lambda: MCTSTiempo(c=0.3, profundidad=0),
    "tiempo-centro": lambda: MCTSTiempo(c=0.3, profundidad=0, recompensa=hacer_recompensa(1.0, 0.0)),
    "riv-expuesto": lambda: MCTSRivales(c=0.3, profundidad=0, recompensa=hacer_recompensa(0.0, 1.0))

Han dado los siguientes resultados:
tiempo-material          98% ±2 (62-2-0)      100% ±0 (64-0-0)     45% ±11 (22-14-28)        81% ±5
tiempo-centro            98% ±2 (62-2-0)       98% ±3 (61-3-0)     33% ±10 (15-12-37)        76% ±6
riv-expuesto            100% ±0 (64-0-0)       98% ±2 (62-2-0)      27% ±9 (8-18-38)        75% ±

El que mejores resultados ha obtenido ha sido tiempo-material, sobre todo con el rival más complicado.

## Retos:

Los retos realizados han sido Vuestra heurística, El rival también elige y Gestionar el tiempo. 


# Concurso: 
