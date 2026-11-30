# Uso de LLMs - Práctica 5

| | |
|---|---|
| **Grupo** | APF_DGR_JPC_SBV |
| **Modelo** | Claude Opus 5.5 (Claude Code) |

---

## 1. Paquete y entorno

> **Nosotros**
>
> Estamos haciendo la Práctica 5 de ICI: un jugador de ajedrez en Python con python-chess.
>
> Está todo lo relevante de la práctica en la carpeta ICI-Practica5/.
>
> 1. Crea un entorno virtual .venv en esa carpeta e instala lo que necesita la práctica (python-chess y el resto de dependencias).
> 2. Renombra el paquete grupoYY a grupoAPF_DGR_JPC_SBV y cambia los imports en todos los scripts que lo usan.

> **Claude**
>
> Crea el `.venv` con python-chess y renombra el paquete a `grupoAPF_DGR_JPC_SBV`, cambiando los imports de todos los scripts. Pasa la comprobación del enunciado (`import grupoAPF_DGR_JPC_SBV` y `...jugador().nombre`).

## 2. Rivales: Stockfish

> **Nosotros**
>
> Descarga Stockfish y prepara en ICI-Practica5/motores/ tres rivales que jueguen con 1320, 1600 y 2000 de Elo (opciones UCI_LimitStrength y UCI_Elo), cada uno con su propio wrapper que lo maneje por UCI desde python-chess y se pueda usar como un jugador más de la práctica.
>
> Los vamos a usar para jugar contra nuestros modelos y estimar su Elo aproximado.

> **Claude**
>
> Prepara Stockfish 19 en `motores/`, que se descarga solo la primera vez, y un wrapper por rival (Stockfish 1320, 1600 y 2000) que juega por UCI con `UCI_Elo`.

## 3. Torneo

> **Nosotros**
>
> Haz un torneo.py para medir nuestras versiones:
> - cada versión juega contra AlfaBeta2, AlfaBeta3, Sunfish y los tres Stockfish, desde 8 aperturas con blancas y con negras, a 0,3 s por jugada y en varios procesos a la vez;
> - guarda las partidas en resultados/partidas.json y solo juega las que falten;
> - nadie pierde por tiempo: las jugadas lentas solo se marcan;
> - saca tablas con victorias, empates y derrotas, el Elo, cómo acaban las partidas y la profundidad a la que llega;
> - con --entre, las versiones también juegan entre sí.

> **Claude**
>
> Hace `torneo.py` con 28 procesos y la caché en `resultados/partidas.json`. Descarga también Sunfish en `motores/`. Para el Elo, los tres Stockfish tienen el suyo fijo (1320, 1600 y 2000), y el de los demás jugadores, nuestras versiones incluidas, se ajusta con todas las partidas hasta que los resultados que predice cuadran con los que de verdad han salido: quien gana más de lo esperado contra un rival sube, y quien gana menos baja.

## 4. v1 y v2: la base de la guía de la web y su heurística de ejemplo

> **Nosotros**
>
> En grupoAPF_DGR_JPC_SBV/minimax.py:
>
> 1. Crea MinimaxV1 como la versión base de minimax que viene en la guía de la web, sin cambios.
> 2. Crea MinimaxV2, que herede de MinimaxV1 y use la heurística de ejemplo de la guía de la web.
>
> Cuando termines, juega partidas de la v1 y la v2 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Crea las dos clases. Elo a profundidad 2: v1 ≈887 y v2 ≈783. A profundidad 3: v1 ≈1095 y v2 ≈1180. Solo la v2 a profundidad 3 pasa del tiempo normal, en 8 jugadas (0,2 %), y ninguna pasa de 1,5 veces. La heurística de la guía de la web no aporta nada claro.

## 5. v3: poda en la raíz y ordenación

> **Nosotros**
>
> Crea MinimaxV3, que herede de MinimaxV1, con dos mejoras.
>
> 1. Poda en la raíz: busca cada jugada de la raíz con alfa igual al mejor valor encontrado hasta entonces, y quédate con la primera jugada que lo alcance.
>
> 2. Ordenación de jugadas, en este orden:
>    - capturas: primero las de la víctima con más puntuación, y entre ellas las del atacante con menos puntuación
>    - promociones
>    - jugadas asesinas: en cada nivel del árbol, las 2 últimas jugadas sin captura que provocaron una poda
>    - el resto, por historial: cada jugada sin captura que provoca una poda suma la profundidad que quedaba al cuadrado
>
> Cuando termines, juega partidas de la v3 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> A profundidad 2 mira 90 posiciones en vez de 939. Elo: ≈755 a profundidad 2, ≈1102 a profundidad 3 y ≈1095 a profundidad 4. Solo la profundidad 4 se pasa: 127 jugadas del tiempo normal (3,7 %) y 9 de 1,5 veces, que le cuestan 8 partidas por tiempo.

## 6. v4: tabla de transposiciones

> **Nosotros**
>
> Crea MinimaxV4, que herede de MinimaxV3, con una tabla de transposiciones:
> - por cada posición y color guarda la profundidad, el valor, si es exacto o una cota, y la mejor jugada
> - úsala solo si esa posición ya se buscó a la misma profundidad o más
> - la jugada guardada se prueba la primera
> - la tabla se conserva entre jugadas, pero quita las posiciones con más piezas que la actual, que ya no pueden volver a salir
>
> Cuando termines, juega partidas de la v4 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Guarda el tipo como `EXACTO`, `COTA_INFERIOR` o `COTA_SUPERIOR`: si es exacto devuelve el valor, y si es una cota ajusta alfa o beta. `limpiar_tabla` quita las posiciones que sobran. Elo: ≈1117 a profundidad 3 y ≈1173 a profundidad 4. La profundidad 3 nunca pasa del tiempo normal, y la 4 lo pasa en 32 jugadas (0,9 %); ninguna pasa de 1,5 veces.

## 7. v5: profundización iterativa

> **Nosotros**
>
> Crea MinimaxV5, que herede de MinimaxV3. En vez de buscar a una profundidad fija, que busque a profundidad 1, 2, 3… hasta 8, usando como mucho el 80 % del tiempo de la jugada. Cada vuelta empieza por la mejor jugada de la anterior. Si se acaba el tiempo, que juegue lo de la última vuelta completa.
>
> Cuando termines, juega partidas de la v5 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Mira el reloj cada 128 nodos y, si se acaba, corta la vuelta. Elo ≈1200. Usa 0,42 s de media por jugada y ninguna pasa del tiempo normal.

## 8. v5b: todo el tiempo y vueltas a medias

> **Nosotros**
>
> Crea MinimaxV5b, que herede de MinimaxV5:
> - que use todo el tiempo de la jugada, y un poco más (pero siempre menos que 1,5x tiempo limite) si la mejor jugada empeora mucho respecto a la vuelta anterior
> - si una vuelta se corta, que no la tire: que juegue la mejor de las jugadas que ya terminó
>
> Cuando termines, juega partidas de la v5b contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Usa el 100 % del tiempo, y hasta 1,3 veces si la mejor jugada cae más de medio peón. Una vuelta a medias cuenta como profundidad p − 0,5. Elo ≈1200. Como usa todo el tiempo, el 95 % de las jugadas pasan un poco del tiempo normal, y 6 de 1,5 veces, sin perder ninguna partida por los 0,05 s de margen. Con el reloj de 60 s se queda sin reloj en 11 de 96 partidas.

## 9. v6: juntar v4 y v5b

> **Nosotros**
>
> Crea MinimaxV6, que herede de MinimaxV5b y de MinimaxV4, para juntar la tabla de transposiciones con la profundización iterativa.
>
> Cuando termines, juega partidas de la v6 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Pone un tope de 100 000 entradas a la tabla. Elo ≈1260, pero empata el 22 % de las partidas repitiendo jugadas, porque la tabla no sabe que repetir posición son tablas. El 95 % de las jugadas pasan del tiempo normal y 1 de 1,5 veces.

## 10. v6b: las repeticiones son tablas

> **Nosotros**
>
> Crea MinimaxV6b, que herede de MinimaxV6: si la posición ya se ha repetido, la búsqueda devuelve 0 (tablas) sin seguir buscando y sin guardarla en la tabla.
>
> Cuando termines, juega partidas de la v6b contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Usa `tablero.is_repetition(2)`. Elo ≈1286, y las tablas por repetición bajan al 8 %. El 95 % de las jugadas pasan del tiempo normal y 6 de 1,5 veces.

## 11. v7: nuestra heurística

> **Nosotros**
>
> Crea MinimaxV7, que herede de MinimaxV6b, con nuestra propia heurística. Que cada término tenga sus pesos y se puedan cambiar al crear el jugador.
>
> - Material: caballo 3, alfil 3, torre 5 y dama 9, como atributos de la clase y que puedan cambiar
> - centro: ataques propios a las casillas del centro
> - enroque: suma si el rey está enrocado y resta si ha perdido el derecho a enrocar
> - peones: suma por los conectados y resta por los doblados y los aislados
> - columnas: suma por torre o dama en una columna que no tenga peones propios (semi abierta) y si no tiene tampoco peones rivales (abierta)
> - piezas: suma por las defendidas, a cuantas casillas pueden moverse y el desarrollo (que no estén en la primera fila/posición inicial), y resta por las que no tienen defensa
> - rey: resta por las líneas abiertas (tanto rectas como diagonales) y los saltos de caballo posibles hacia el rey, más según la fase de la partida
>
> Cuando termines, juega partidas de la v7 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Organiza la heurística por términos: cada versión declara `TERMINOS`, los pesos son atributos de la clase que se cambian con `pesos={...}`, y solo se calculan los términos con algún peso distinto de 0. Calcula los 6 términos con bitboards, con 18 parámetros puestos a mano (centro 0,03; enroque ±0,3; peones +0,05/−0,1/−0,1; columnas +0,2/+0,1; piezas +0,03/−0,05/+0,01/+0,1; rey −0,02/−0,02). Elo ≈1319. El 95 % de las jugadas pasan del tiempo normal y 20 de 1,5 veces.

> **Nosotros**
>
> Pon en MinimaxV1 todo lo que usan las heurísticas (los términos, los pesos y las casillas del centro), para que la v2 y las versiones desde la v7 lo hereden solas sin repetir código. Las versiones que no declaren términos tienen que seguir jugando solo con el material.

> **Claude**
>
> Mueve a `MinimaxV1` la lista `TERMINOS` (vacía), el cálculo de `heuristica` y `puntos`, los `pesos=` del constructor y la lista `CENTRO`. La v2 y la v7 solo declaran sus términos y sus pesos, y de la v3 a la v6b heredan los términos vacíos, así que siguen evaluando solo el material.

## 12. v7b: amenazas

> **Nosotros**
>
> Crea MinimaxV7b, que herede de MinimaxV7, con un término de amenazas: que reste por cada pieza propia atacada. Si no está defendida, todo su valor. Si la ataca una pieza más barata, la diferencia. Que pese más si le toca mover al rival y menos si nos toca a nosotros.
>
> Cuando termines, juega partidas de la v7b contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Calcula los mapas de ataque una sola vez por posición y bando. El riesgo se multiplica por (1 + turno) si mueve el rival y por max(0, 1 − turno) si mueve nuestro bando, con turno como peso nuevo. Quita de piezas la resta por las piezas sin defensa, que ya cuenta amenazas. Elo ≈1529. El 95 % de las jugadas pasan del tiempo normal y 25 de 1,5 veces.

## 13. Calibracion pesos

> **Nosotros**
>
> Vamos a calibrar los pesos de MinimaxV7b. Haz un calibracion.py que ajuste sus pesos: que juegue partidas entre dos versiones con los pesos un poco por encima y un poco por debajo. Que use varios procesos (24 de los 32 hilos de mi procesador), que guarde cómo va después de cada pareja de partidas, que se pueda parar sin perder nada y que siga aunque falle alguna partida. Lo vamos a dejar corriendo toda la noche.

> **Claude**
>
> Hace un calibrador asíncrono con 24 procesos. Cada paso juega 2 partidas, una con cada color, entre los pesos "+" y los "−". Guarda el estado en `resultados/calibracion_v7b_*` y se para creando un archivo `PARAR_CALIBRACION`. Hizo 15 136 parejas en 12 h.

## 14. v8: pesos de la calibración

> **Nosotros**
>
> Crea MinimaxV8, igual que MinimaxV7b pero con los pesos que ha sacado la calibración.
>
> Cuando termines, juega partidas de la v8 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Copia los 19 pesos. Los cambios más grandes: caballo 2,74, alfil 3,20, torre 5,28 y dama 8,57; centro casi 0; enroque 0,10/0,08; desarrollo 0,26; amenaza 0,40; turno 1,32. Elo ≈1592. El 95 % de las jugadas pasan del tiempo normal y 60 de 1,5 veces, y se queda sin reloj en 23 de 96 partidas.

## 15. v9: búsqueda de quietud

> **Nosotros**
>
> Crea MinimaxV9, que herede de MinimaxV8, con búsqueda de quietud: al llegar a profundidad 0, en vez de evaluar sin más, que siga probando solo las capturas hasta que la posición esté "tranquila". Que no haga las capturas que no pueden mejorar el resultado.
>
> Cuando termines, juega partidas de la v9 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Primero evalúa la posición sin capturar, porque quien mueve no está obligado a capturar. Si eso no basta para cortar, prueba las capturas de la víctima más valiosa al atacante más barato, hasta 8 seguidas. Se salta las que no pueden mejorar alfa y las de una pieza grande que come algo más barato y defendido. Elo ≈1573, igual que la v8. El 95 % de las jugadas pasan del tiempo normal y 37 de 1,5 veces, y se queda sin reloj en 14 de 96 partidas.

## 16. v9b: ordenar por la evaluación

> **Nosotros**
>
> Crea MinimaxV9b, que herede de MinimaxV9: en los nodos lejos de las hojas, que ordene las jugadas sin captura por cómo queda la posición después de hacerlas.
>
> Cuando termines, juega partidas de la v9b contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Lo hace en los nodos con 3 o más de profundidad por debajo. No poda más y con 1 s llega menos hondo. Elo ≈1586, igual que la v9 (≈1573): no mejora. El 94 % de las jugadas pasan del tiempo normal y 18 de 1,5 veces.

## 17. v10: gestión del reloj de partida

> **Nosotros**
>
> En el concurso cada jugador tiene 60 s de reloj para toda la partida. Crea MinimaxV10, que herede de MinimaxV9, y que reparta bien ese reloj:
> - que lleve la cuenta del tiempo gastado y de las jugadas hechas, y reparta lo que queda entre las jugadas que faltan, guardando un poco de reserva
> - que piense menos en la apertura, en los finales y cuando hay pocas jugadas posibles, y más cuando el rey o alguna pieza están en peligro
> - si solo hay una jugada legal, que la juegue al instante, y si hay una captura que gana mucho, que piense poco
> - que aproveche lo que ya calculó en la tabla de transposiciones para la jugada anterior: que recuerde qué respuesta espera del rival y qué jugaría después. Si el rival la juega y la jugada preparada gana mucho, que la juegue sin pensar; si no, que piense menos
>
> Cuando termines, juega partidas de la v10 contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras, con las reglas del concurso. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Presupuesto: (60 − gastado − 3 s) / max(20, 70 − jugadas), nunca más que el tiempo por jugada. Factores: apertura ×0,7, final ×0,8, rey en peligro ×1,3, piezas en peligro ×1,3 y pocas jugadas ×0,8. Si la captura gana 3 o más puntos, busca con el 30 %. Si el rival juega la respuesta prevista y la preparada es una captura así, la juega sin pensar; si no, busca con la mitad. Nunca se queda sin reloj (la v9, en 14 de 96 partidas) ni pasa de 1,5 veces su tiempo, y su jugada más larga es de 1,34 s; pasa del tiempo normal en el 19 % de las jugadas. Pero solo gasta 27 de los 60 s: Elo ≈1510, frente a ≈1573 de la v9, y contra la v9 en directo saca un 41 % (13-13-22 en 48 partidas).

## 18. v10b: tramos de reloj y tope

> **Nosotros**
>
> La v10 solo gasta la mitad del reloj. Crea MinimaxV10b, que herede de MinimaxV10, para que gaste más:
> - si va muy sobrada de reloj, que use casi el máximo permitido por jugada
> - si va sobrada, que use el tiempo entero de la jugada
> - si no, que reparta como la v10 pero gastando más
> - que ninguna jugada pase nunca de 1,4 veces el tiempo normal
>
> Cuando termines, juega partidas de la v10b contra todos los modelos que tenemos para comparar, desde todas las aperturas, con blancas y con negras, con las reglas del concurso. Dame los resultados: victorias, empates y derrotas contra cada rival y en total, y el Elo aproximado según esas partidas. Dime también cuántas jugadas se pasaron del tiempo normal por jugada y cuántas del límite máximo (1,5 veces el normal).

> **Claude**
>
> Elige el tramo según el reloj que queda frente a las jugadas que faltan hasta la 100: "tope" (1,5 s o más por jugada) usa 1,4 veces el tiempo; "entero" (1 s o más) usa el tiempo entero; "reparto" usa el presupuesto de la v10 con base 45 s, sin el factor de apertura, la jugada prevista con ×0,7 y la captura evidente con ×0,5. Como la partida empieza con 57 s y 100 jugadas por delante, casi todo se juega en "reparto". Nunca se queda sin reloj ni pasa de 1,5 veces su tiempo (la más larga, 1,35 s), y pasa del tiempo normal en el 64 % de las jugadas. Gasta 32 s de media. Elo ≈1529, y en directo le gana a la v9 el 56 % (21-12-15) y a la v10 el 59 % (24-9-15), en 48 partidas cada una.
