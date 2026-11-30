# Notas · Práctica 5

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
