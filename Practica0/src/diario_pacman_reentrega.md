# Reentrega Práctica 3

Medimos siempre con Comparar: 300 partidas por rival, los 5 rivales de referencia, semilla 1. Una diferencia es ruido si |D| ≤ 2·ET_D (unos 300 puntos).

# Versiones que se puedan volver a jugar

## Qué vemos

La v1 da 9489 puntos al principio del diario y 10498 al final, con el mismo mspacman-v1.clp. Creemos que es porque la v4 cambió getNearestPill, corridorCollisionTime y el Input, que usan todas las versiones. Además, no estaba mspacman-v2.clp.

## Lo que hicimos (mié 2 dic)

* Hemos hecho checkout del último commit de cada versión para sacar su código.
* Cada versión tiene ahora su propia copia de todo su código en versiones/vN: MsPacMan, Funciones, BaseAction, BaseInput, MsPacManInput, las acciones y su .clp.
* Comparar usa estas copias para la v1, v2, v3 y v4.

## Resultado

| Versión | Puntos ahora | Puntos en el diario | Turnos por vida | Fantasmas comidos |
| :---- | :---- | :---- | :---- | :---- |
| v1 | 9709 | 9489 | 2284 (antes 2288) | 12,92 (antes 12,70) |
| v2 | 9212 | 9110 | 2169 (antes 2184) | 12,31 (antes 12,27) |
| v3 | 10089 | 10384 | 2426 (antes 2523) | 13,92 (antes 14,28) |
| v4 | 11329 | 11083 | 2616 (antes 2595) | 15,05 (antes 14,78) |

La v1, la v2 y la v4 repiten lo que pone el diario.

## Números del diario que cambian

En la tabla "Tests con Comparar: v1, v3 y v4" medimos la v1 y la v3 cuando ya usaban las funciones de la v4. Esos números no son de la v1 ni de la v3 como las hicimos:

* v1: el diario dice 10498 (semilla 1) y 10550 (semilla 1001). Como la hicimos, da 9709.
* v3: el diario dice 10384 (semilla 1) y 10508 (semilla 1001). Como la hicimos, da 10089.
* Con las versiones de verdad, la v3 es mejor que la v1 (+380 puntos), y no ruido como decía el diario. La v4 es mejor que la v3 (+1240 puntos), más de lo que decía el diario (+699).

## Ruido

La v4, sin cambiar nada, dio entre 11014 y 11329 puntos en siete pasadas. La causa es que la posición inicial de MsPacMan sale de Math.random.

# Huidas que se distingan

## Qué vemos

* huirDelMasCercano y huirDeVarios acaban las dos en comerSeguro. Cambia la regla, pero Ms. Pac-Man hace lo mismo.
* encerrada y pastillaUnicaSalida solo ganan cuando queda una salida segura. Creemos que es la misma que elegiría cualquier huida.
* En la traza de la v4, huirDelMasCercano se dispara 7685 veces y gana 1400. huirDeVarios se dispara 4248 y gana 1735. muerteSegura gana 6360.

## Lo que probamos (mié 2 dic)

Cada versión parte de la v4 y se compara con ella. Están en el orden en que las hicimos.

| Versión | Qué cambia | Caso en ProbarReglas | Puntos | Turnos por vida | Fantasmas comidos |
| :---- | :---- | :---- | :---- | :---- | :---- |
| v5a | Cuándo huye. Huye si un fantasma llega antes que ella a uno de sus cruces. Si varios llegan antes a cruces distintos, huye de todos. Si no, huye solo del que llega primero. | Dos llegan antes al mismo cruce: huir del primero | −5462 (peor) | +413 (mejor) | −8,12 (peor) |
| v5b | La v5a. Además, si varios llegan antes a cruces siguientes distintos, huye de todos comiendo. | Varios llegan antes a cruces siguientes distintos | −6327 (peor) | +517 (mejor) | −9,21 (peor) |
| v5c | Cómo huye. De uno: por margen frente a ese fantasma (slot fantasma). De varios: por margen frente a todos. | Huir de uno; Huir de varios | −504 (peor) | +108 (mejor) | −0,66 (peor) |
| Umbrales | La v5c, pero con margen de sobra coge el pasillo con más pastillas. Umbrales de 0 a 30. No está en el código. | - | de −391 a −632 (peor) | ruido | peor |
| v5d | La v5c, pero si hay comestibles huye con comerSeguro (regla huirComiendo). | Huir de varios con comestible | −153 (ruido) | +100 (mejor) | −0,19 (ruido) |
| v6 | Una sola regla de huida: quitamos huirDeVarios. | Huir de varios | +99 (ruido) | +32 (ruido) | +0,17 (ruido) |

## Traza

TrazaReglas, 25 partidas contra cada rival (125 por versión). En todas las versiones se disparan todas las reglas: ninguna está a 0. Veces que gana cada huida:

| Versión | Turnos | Huir de uno | Huir de varios | HuirHaciaPastillaDePoder | IrAPorPastillaDePoder | MuerteSegura |
| :---- | :---- | :---- | :---- | :---- | :---- | :---- |
| v4 | 435658 | 1400 | 1735 | 1706 | 768 | 6360 |
| v5a | 453158 | 8220 | 92 | 3436 | 1461 | 4257 |
| v5b | 454986 | 8276 | 56 + 14644 comiendo | 3613 | 1167 | 3751 |
| v5c | 434437 | 1631 | 2426 | 1745 | 758 | 5819 |
| v5d | 447890 | 1583 + 382 huirComiendo | 2481 | 1647 | 716 | 6196 |
| v6 | 451289 | 3830 (huir) | - | 1874 | 816 | 6810 |

* En la v5a se huye casi el triple que en la v4, y en la v5b unas 7 veces más. Por eso viven más y comen menos.
* En la v6, huir gana 3830 veces, más o menos lo que ganaban las dos huidas de la v4 juntas (3135).

## Por qué

* v5a y v5b huyen demasiado pronto. Viven más, pero ya no se comen a los fantasmas después de la pastilla de poder.
* v5c pierde puntos porque, con comestibles cerca, huir por margen corta la cadena de fantasmas comidos. La v5d lo arregla.
* Aun así, en la v5d las dos huidas casi no se distinguen. Huir es el 1 % de los turnos. En 125 partidas, solo 913 turnos de huida tienen más de una salida segura: unos 7 por partida. En esos turnos, las dos huidas eligen lo mismo el 63-72 % de las veces.

## Decisión

Primero nos quedamos con la v6: una sola regla, huir, que usa HuirDelFantasmaMasCercano (comerSeguro). Juega igual que la v4 con una regla menos.

## v7: sin encerrada ni pastillaUnicaSalida

La v7 es la v6 sin encerrada ni pastillaUnicaSalida. En 125 partidas, en los 1758 turnos en que ganaba una de las dos, la v7 elige el mismo movimiento: ahora gana correrALaPastilla o huir, que también van por la única salida segura. Comparar frente a la v6 da ruido en todo (−43 puntos, +36 turnos por vida, −0,08 fantasmas comidos). Nos quedamos con la v7: juega igual con dos reglas menos. Sus casos en ProbarReglas son «Pastilla unica salida» y «Encerrada: huir hacia la pastilla».
