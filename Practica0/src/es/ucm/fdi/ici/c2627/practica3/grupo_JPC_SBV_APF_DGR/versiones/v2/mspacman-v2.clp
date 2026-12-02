;; ---- Plantillas -------------------------------------------------------
(deftemplate MSPACMAN
   (slot distFantasma (type NUMBER))   ; al peligroso más cercano; 1000 si no hay
   (slot distPPill    (type NUMBER))   ; a la PPill más cercana; 1000 si no quedan
   (slot movimientosSeguros           (type NUMBER))
   (slot cadenaPosible                (type SYMBOL))
   (slot intercepcionPosible          (type SYMBOL))
   (slot hayCombo                     (type SYMBOL))
   (slot riesgoDeEncierro             (type SYMBOL))
   (slot llegaAntesAPastillaDePoder   (type SYMBOL))
   (slot quedanPocosPasillos          (type SYMBOL))
   (slot pasillosConMismasPastillas   (type SYMBOL)))

(deftemplate FANTASMA
   (slot nombre     (type SYMBOL))
   (slot comestible (type SYMBOL))
   (slot distancia  (type NUMBER))
   (slot tiempo     (type NUMBER)))

(deftemplate PELIGRO)         ; hay un fantasma peligroso cerca
(deftemplate VARIOSPELIGROS)  ; hay al menos dos

(deftemplate ACTION
   (slot id) (slot info (default "")) (slot priority (type NUMBER))
   (slot fantasma (type SYMBOL)))

;; ---- Hechos intermedios (salience: antes que las reglas que los leen) --
(defrule peligro
   (declare (salience 10))
   (FANTASMA (comestible false) (distancia ?d&:(< ?d 15)))
   =>
   (assert (PELIGRO)))

(defrule variosPeligros
   (declare (salience 10))
   (FANTASMA (nombre ?a) (comestible false) (distancia ?d1&:(< ?d1 15)))
   (FANTASMA (nombre ?b&~?a) (comestible false) (distancia ?d2&:(< ?d2 15)))
   =>
   (assert (VARIOSPELIGROS)))

;; ---- Lo normal (0-19) -------------------------------------------------
(defrule pastillaMasCercana
   (MSPACMAN)
   =>
   (assert (ACTION (id PastillaMasCercana) (priority 10) (info "por defecto"))))

;; ---- Oportunidades (20-59) --------------------------------------------
(defrule comerPasillo
   (MSPACMAN (pasillosConMismasPastillas false))
   =>
   (assert (ACTION (id ComerPasilloConMasPastillas) (priority 20)
                   (info "pasillos con distinto numero de pastillas"))))

(defrule ultimasPastillas
   (MSPACMAN (quedanPocosPasillos true))
   =>
   (assert (ACTION (id IrAPorLasUltimasPastillas) (priority 30)
                   (info "quedan pocos pasillos con pastillas"))))

(defrule esperarCombo
   (not (PELIGRO))
   (MSPACMAN (distPPill ?p&:(< ?p 20)) (hayCombo false))
   =>
   (assert (ACTION (id EsperarPastillaDePoderHastaCombo) (priority 50)
                   (info "pastilla de poder cerca, esperar al combo"))))

;; ---- Ataque (60-79) ---------------------------------------------------
(defrule perseguirComestible
   (not (PELIGRO))
   (FANTASMA (comestible true) (distancia ?d) (tiempo ?t&:(> ?t ?d)))
   =>
   (assert (ACTION (id PerseguirFantasmaComestibleMasCercano) (priority 60)
                   (info "comestible al que llego"))))

(defrule interceptar
   (not (PELIGRO))
   (MSPACMAN (intercepcionPosible true))
   =>
   (assert (ACTION (id InterceptarFantasmaComestible) (priority 62)
                   (info "llego al cruce de un comestible"))))

(defrule cazarEnCadena
   (not (PELIGRO))
   (MSPACMAN (cadenaPosible true))
   =>
   (assert (ACTION (id CazarEnCadena) (priority 65)
                   (info "cadena de comestibles posible"))))

(defrule comboListo
   (not (PELIGRO))
   (MSPACMAN (hayCombo true))
   =>
   (assert (ACTION (id IrAPorPastillaDePoder) (priority 70)
                   (info "hay combo: comerse la pastilla"))))

;; ---- Supervivencia (80-99) --------------------------------------------
(defrule huirDelMasCercano
   (PELIGRO)
   (not (VARIOSPELIGROS))
   =>
   (assert (ACTION (id HuirDelFantasmaMasCercano) (priority 80)
                   (info "un fantasma peligroso cerca"))))

(defrule huirDeVarios
   (VARIOSPELIGROS)
   =>
   (assert (ACTION (id HuirDeVariosFantasmas) (priority 82)
                   (info "varios fantasmas peligrosos cerca"))))

(defrule correrALaPastilla
   (PELIGRO)
   (MSPACMAN (llegaAntesAPastillaDePoder true))
   =>
   (assert (ACTION (id IrAPorPastillaDePoder) (priority 85)
                   (info "peligro y llego antes a la pastilla de poder"))))

(defrule rematar
   (FANTASMA (comestible true) (distancia ?d&:(< ?d 10)) (tiempo ?t&:(> ?t ?d)))
   =>
   (assert (ACTION (id PerseguirFantasmaComestibleMasCercano) (priority 86)
                   (info "comestible a menos de 10: rematar, aunque haya peligro"))))

(defrule huirHaciaPastilla
   (PELIGRO)
   (MSPACMAN (riesgoDeEncierro true) (distPPill ?p&:(< ?p 20)))
   =>
   (assert (ACTION (id HuirHaciaPastillaDePoder) (priority 88)
                   (info "riesgo de encierro con pastilla de poder cerca"))))

(defrule muerteSegura
   (MSPACMAN (movimientosSeguros 0))
   =>
   (assert (ACTION (id MuerteSegura) (priority 95)
                   (info "ningun movimiento seguro"))))