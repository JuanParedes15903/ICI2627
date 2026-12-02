# Uso de LLMs - Práctica 3

| | |
|---|---|
| **Grupo** | JPC_SBV_APF_DGR |
| **Modelo** | Claude Opus 5.5 (Claude Code) |

---

## 1. Traer las acciones de Ms. Pac-Man de la Práctica 2

> **Nosotros**
>
> En C:\MA\IA-Pacman, copia las acciones de Ms PacMan de la P2 al paquete de la P3 (practica3/grupo_JPC_SBV_APF_DGR/), junto con BaseAction, Funciones, Movimientos y MsPacManInput, cambiando el package y los imports. Si algún fichero ya existe en el destino, pregúntame antes de sobrescribirlo.
>
> En BaseAction, cambia "implements Action" por "implements RulesAction" y añade un parseFact(Fact actionFact) vacío. Deja getActionId como está. Las acciones no se tocan.
>
> No copies la FSM ni las transiciones. No toques MsPacManEngine. No hagas commit. Compila y dime los errores y la lista de ids de las acciones.

> **Claude**
>
> Copia las 14 clases de `mspacman/actions` (las 12 acciones, `PacManAction` y `JugarSinPeligroAction`), `BaseAction`, `Funciones`, `Movimientos` y `MsPacManInput`, cambiando solo el package y los imports. `MsPacManInput` ya existía en la P3 (el del ejemplo de la wiki), así que pregunta antes de sobrescribirlo: le pedimos renombrar el de la wiki a `MsPacmanInputWiki` (con su uso en `MsPacMan.java`) y copiar también `BaseInput`, del que hereda el de la P2. Cambia `BaseAction` a `RulesAction` con un `parseFact` vacío. Compila sin errores y da la lista de ids, que salen del nombre de cada clase sin "Action".

## 2. v1: la máquina de estados de la Práctica 2 pasada a reglas

> **Nosotros**
>
> Pasa la máquina de estados de Ms. Pac-Man de la P2 a reglas en un fichero nuevo, `mspacman-v1.clp`. Haz una regla por acción, 13 en total, ordenadas por bloques de prioridad:
> - Lo normal (10): `pastillaMasCercana`, que se cumple siempre.
> - Oportunidades: `comerPasillo` (20), `ultimasPastillas` (30) y `esperarCombo` (50).
> - Ataque, solo si no hay fantasmas cerca: `perseguirComestible` (60), `interceptar` (62), `cazarEnCadena` (65) y `comboListo` (70), que va a la pastilla de poder cuando hay combo.
> - Supervivencia: `huirDelMasCercano` (80), `huirDeVarios` (82), `correrALaPastilla` (85), `huirHaciaPastilla` (88) y `muerteSegura` (95).
>
> Solo hay un hecho, MSPACMAN. Sus entradas vienen del Input de la P2, como `fantasmasCerca`, `pastillaDePoderCerca` y `hayCombo`. Las condiciones de cada regla son las transiciones de la FSM. El peligro se mira con `fantasmasCerca`.
>
> Añade `getFacts()` a `MsPacManInput` para que sea un `RulesInput`. Registra las 12 acciones en `MsPacMan`. No cambies los cálculos del Input ni de las acciones.
>
> Escribe en `ProbarReglas` un caso por regla y otros donde se cumplan varias a la vez. Compara la v1 con la MsPacMan de la P2 en `Comparar`, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v1.clp` con las 13 reglas, añade `getFacts()` a `MsPacManInput` y registra las 12 acciones. `ProbarReglas` tiene 14 casos y todos dan BIEN. Frente a la P2, la v1 saca +611 puntos (mejor) y +2,01 fantasmas comidos (mejor). En turnos por vida la diferencia es ruido.

## 3. v2: un hecho por fantasma

> **Nosotros**
>
> Crea `mspacman-v2.clp` a partir de la v1 sin tocar la v1. 16 reglas.
>
> En Java, haz un `MsPacManInputV2` que aserte un hecho FANTASMA por fantasma con `comestible`, `distancia` y `tiempo`. Un fantasma en la cárcel tiene distancia 1000. Añade a MSPACMAN los slots `distFantasma` y `distPPill`.
>
> Reglas nuevas:
> - `peligro` aserta el hecho PELIGRO si hay un fantasma no comestible a menos de 15.
> - `variosPeligros` aserta VARIOSPELIGROS si hay dos.
> - `rematar` (86) va a por un comestible a menos de 10 aunque haya peligro.
>
> `peligro` y `variosPeligros` deben ir antes que las reglas que leen sus hechos.
>
> Reglas que cambian:
> - Las que miraban `fantasmasCerca` ahora usan PELIGRO, VARIOSPELIGROS o `(not (PELIGRO))`.
> - `esperarCombo` y `huirHaciaPastilla` tengan en cuenta si `distPPill < 20`.
>
> Añade casos en `ProbarReglas` para las reglas nuevas. Compara con la v1, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v2.clp` con 16 reglas. `peligro` y `variosPeligros` llevan salience 10 para ir antes que las reglas que leen sus hechos. Frente a la v1, la v2 es peor en las tres métricas: 9110 puntos frente a 9527, 2184 turnos por vida frente a 2286 y 12,27 fantasmas frente a 12,76.

## 4. v3: amenaza, alcanzable y huidas partidas

> **Nosotros**
>
> Crea `mspacman-v3.clp` con lo mejor de la v1 y de la v2. 16 reglas.
> - `peligro` y `variosPeligros` usan `(amenaza true)` en vez de distancia < 15. Un fantasma es amenaza si hace mortal alguna salida de Pacman (llega antes a alguno de los siguientes cruces en los que esta mspacman o ya esta viniendo de frente por ese pasillo)
> - `esperarCombo` usa `enCruceDePastillaDePoder` en vez de `distPPill < 20`.
> - `perseguirComestible` usa `(alcanzable true)`, que se calcula con `tiempoDeChoque`. La acción `PerseguirFantasmaComestibleMasCercano` también usa `tiempoDeChoque`.
> - En la cadena de comestibles, el primero se calcula con `tiempoDeChoque`.
> - La distancia de un fantasma en la cárcel que sea e tiempo que le queda en la carcel más la distancia desde la salida de la carcel al punto.
> - Quita `rematar`.
> - Divide `huirHaciaPastilla` en dos reglas, las dos con la acción `HuirHaciaPastillaDePoder`:
>   - `pastillaUnicaSalida` (88): hay PELIGRO y el camino a la pastilla de poder es la única salida segura.
>   - `encerrada` (89): hay VARIOSPELIGROS, riesgo de encierro y llega antes a la pastilla.
>
> Añade casos en `ProbarReglas` para las reglas cambiadas. Compara con la v2, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v3.clp` con 16 reglas y añade los slots `amenaza` y `alcanzable` a FANTASMA. Probados uno a uno, `enCruceDePastillaDePoder` es una mejora real: +373 puntos y +0,90 fantasmas. `amenaza`, `alcanzable` y la cadena con `tiempoDeChoque` dan ruido, pero son más exactos. La v3 con los cuatro cambios, frente a la v3 con solo `enCruceDePastillaDePoder`, saca +250 puntos, +82 turnos por vida y +0,42 fantasmas. Frente a la v2 es mejor en las tres métricas: +877 puntos, +257 turnos por vida y +1,60 fantasmas comidos.

## 5. Analizar la v3

> **Nosotros**
>
> Analiza la v3 de Ms. Pac-Man. Juega 300 partidas contra cada rival y dime:
> - qué reglas ganan más y cuáles casi nunca actúan;
> - por qué muere, agrupado por causa;
> - contra qué rival va peor;
> - si hay funciones que fallan, sobran o calculan de más.

> **Claude**
>
> Juega las 1500 partidas en un banco aparte del repo, con las mismas semillas, y apunta en cada turno qué regla gana y qué pasaba antes de cada muerte.
>
> - Reglas: `comerPasillo` gana el 40% de los turnos y `comboListo` el 12,8%. Las huidas casi nunca actúan.
> - Muertes: en el 85% Ms. Pac-Man llega a un cruce sin ninguna salida segura, porque al elegir pasillo solo mira hasta el siguiente cruce.
> - Rival: contra Avanzado va peor (4698 puntos y pierde las tres vidas).
> - Funciones: el Input se calculaba dos o tres veces por turno, `corridorCollisionTime` no veía al fantasma que venía de frente a mitad de pasillo, `getNearestPill` no tenía en cuenta la dirección, y `planEncierro` y otras no se usan (son de nuestros fantasmas de la P2).

## 6. v4: sin comboListo y funciones arregladas

> **Nosotros**
>
> Crea `mspacman-v4.clp` a partir de la v3. 15 reglas.
>
> Quita `comboListo`. Así, con combo ya no va directa a la pastilla de poder y sigue comiendo.
>
> También:
> - que `getNearestPill` mida la distancia teniendo en cuenta la direccion usando el último movimiento.
> - que `corridorCollisionTime` tenga tambien en cuenta si hay algún fantasma que viene hacia pacman a mitad de pasillo.
> - que el Input se calcule una vez por turno y las acciones lo reutilicen.
>
> Repasa `ProbarReglas` para la v4. Compara con la v3, 300 partidas por rival, con la semilla 1 y con la 1001. 

> **Claude**
>
> Crea `mspacman-v4.clp` con 15 reglas y hace los tres cambios en Java. Calcular el Input una vez por turno no cambia el juego, pero el turno tarda menos. `ProbarReglas` tiene 17 casos y todos dan BIEN. El caso del combo cambia: ahora sigue comiendo. Frente a la v3, los puntos mejoran en las dos semillas: +699 con la 1 y +925 con la 1001. Los fantasmas comidos también mejoran: +0,50 y +0,80.

## 7. v5a: cuándo huye, por cruces

> **Nosotros**
>
> Crea `mspacman-v5a.clp` a partir de la v4. 15 reglas.
>
> En el Input, añade dos slots a cada FANTASMA:
> - `llegaAntes`: llega a uno de los cruces de Ms. Pac-Man antes que ella.
> - `ventaja`: cuántos turnos antes llega.
>
> Añade a MSPACMAN el slot `variosCruces`, que vale true si varios fantasmas llegan antes a cruces distintos.
>
> Cambios en las reglas:
> - `huirDeUno` sustituye a `huirDelMasCercano`. Huye por margen (`HuirDelFantasmaPorMargen`) del fantasma que llega antes con más ventaja, y lo indica en el slot `fantasma` del ACTION.
> - `huirDeVarios` se activa con `variosCruces` y huye por margen de todos (`HuirDeVariosPorMargen`).
>
> Añade a `ProbarReglas` el caso "dos llegan antes al mismo cruce: huir del primero". Compara con la v4, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v5a.clp` y las acciones `HuirDelFantasmaPorMargen` y `HuirDeVariosPorMargen`. Frente a la v4, vive más (+413 turnos por vida), pero pierde 5462 puntos y 8,12 fantasmas comidos. Huye casi el triple que la v4. Huye demasiado pronto y ya no se come a los fantasmas después de la pastilla de poder.

## 8. v5b: huir comiendo de los cruces siguientes

> **Nosotros**
>
> Crea `mspacman-v5b.clp` a partir de la v5a. 16 reglas.
>
> Añade a MSPACMAN el slot `variosCrucesLejos`. Vale true si ningún fantasma llega antes a los cruces de Ms. Pac-Man, pero varios llegan antes a cruces siguientes distintos.
>
> Añade la regla `huirDeVariosLejos`(40). Con `variosCrucesLejos`, huye de todos comiendo (`HuirDeVariosComiendo`).
>
> Añade a `ProbarReglas` el caso "varios llegan antes a cruces siguientes distintos". Compara con la v4, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v5b.clp` y la acción `HuirDeVariosComiendo`. Frente a la v4, vive más (+517 turnos por vida), pero pierde 6327 puntos y 9,21 fantasmas comidos. Huye unas 7 veces más que la v4.

## 9. v5c: cómo huye, por margen

> **Nosotros**
>
> Crea `mspacman-v5c.clp` a partir de la v4, no de la v5a. 15 reglas.
>
> Las reglas se disparen en los mismos casos que en la v4. Solo cambia como huye:
> - que `huirDelMasCercano` use `HuirDelFantasmaPorMargen` y pase en el slot `fantasma` el fantasma que sea una posible amenaza.
> - que `huirDeVarios` use `HuirDeVariosPorMargen`.
>
> Añade a `ProbarReglas` los casos "huir de uno" y "huir de varios". Compara con la v4, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v5c.clp`. Frente a la v4, vive más (+108 turnos por vida), pero pierde 504 puntos y 0,66 fantasmas comidos. Con comestibles cerca, huir por margen corta la cadena de fantasmas comidos.

## 10. v5d: huir comiendo si hay comestibles

> **Nosotros**
>
> Crea `mspacman-v5d.clp` a partir de la v5c. 16 reglas.
>
> Las dos huidas por margen solo se disparan si no hay fantasmas comestibles.
>
> Añade la regla `huirComiendo` (81). Si hay PELIGRO y hay comestibles, huye con `HuirDelFantasmaMasCercano` (comerSeguro).
>
> Añade a `ProbarReglas` el caso "huir de varios con comestible". Compara con la v4, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v5d.clp`. Frente a la v4, vive más (+100 turnos por vida). En puntos (−153) y en fantasmas comidos (−0,19) la diferencia es ruido. Las dos huidas casi no se distinguen: huir es el 1 % de los turnos, y en 125 partidas solo 913 turnos de huida tienen más de una salida segura (unos 7 por partida). En esos turnos, las dos eligen lo mismo el 63-72 % de las veces.

## 11. v6: una sola huida

> **Nosotros**
>
> Crea `mspacman-v6.clp` a partir de la v4. 14 reglas.
>
> Quita `huirDeVarios`. Cambia el nombre de `huirDelMasCercano` a `huir`. Se dispara con PELIGRO, haya uno o varios fantasmas, y sigue usando `HuirDelFantasmaMasCercano`.
>
> Cambia el caso "huir de varios" de `ProbarReglas` para que espere `huir`. Compara con la v4, 300 partidas por rival. Sin comentarios y sin commit.

> **Claude**
>
> Crea `mspacman-v6.clp` con 14 reglas. Frente a la v4, todo es ruido: +99 puntos, +32 turnos por vida y +0,17 fantasmas comidos. `huir` gana 3830 turnos, más o menos lo que ganaban juntas las dos huidas de la v4 (3135). Juega igual con una regla menos.

## 12. v7: sin pastillaUnicaSalida ni encerrada

> **Nosotros**
>
> Crea `mspacman-v7.clp` a partir de la v6. 12 reglas.
>
> Quita `pastillaUnicaSalida` y `encerrada`. En esos turnos debe ganar `correrALaPastilla` o `huir`. Comprueba que eligen el mismo movimiento que antes.
>
> Cambia los casos "Pastilla unica salida" y "Encerrada: huir hacia la pastilla" de `ProbarReglas` para que esperen lo que gana ahora. Compara con la v6, 300 partidas por rival.

> **Claude**
>
> Crea `mspacman-v7.clp` con 12 reglas. En 125 partidas, en los 1758 turnos en que ganaba una de las dos reglas quitadas, la v7 elige el mismo movimiento. Frente a la v6, todo es ruido: −43 puntos, +36 turnos por vida y −0,08 fantasmas comidos. Juega igual con dos reglas menos.
