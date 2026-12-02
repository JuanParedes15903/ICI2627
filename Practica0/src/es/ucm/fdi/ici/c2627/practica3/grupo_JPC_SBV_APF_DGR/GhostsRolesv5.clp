;;; v5 = v4 + el emboscador espera en el cruce por el que Ms. Pac-Man va a salir (calculado en el Input)

(deftemplate FANTASMA
   (slot nombre         (type SYMBOL))
   (slot comestible     (type SYMBOL))
   (slot tiempoComestible (type NUMBER)) 
   (slot enCarcel       (type SYMBOL))
   (slot distPacman     (type NUMBER))
   (slot distMejorPP    (type NUMBER)))  

(deftemplate MSPACMAN
   (slot distPPill      (type NUMBER))
   (slot numPP          (type NUMBER))   
   (slot numPills       (type NUMBER)))  

;; ---- Y uno más, distinto en cada motor: quién soy yo --------------------
(deftemplate YO (slot nombre (type SYMBOL)))

(deftemplate ROL (slot nombre (type SYMBOL)) (slot rol (type SYMBOL)))

(deftemplate ACTION
   (slot id) 
   (slot info (default "")) 
   (slot priority (type NUMBER))
   (slot cruce (type NUMBER) (default -1)))  ; parametro: nodo del cruce (lo lee parseFact)

;; =========================================================================
;; ---- ASIGNACIÓN DE ROLES (Nativo Jess) ----------------------------------
;; =========================================================================

;; 0 fantasmas más cercanos -> Acosador
(defrule rolAcosador
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false) (distPacman ?d))
   (not (FANTASMA (nombre ?otro&~?yo) (comestible false) (enCarcel false) (distPacman ?d2&:(< ?d2 ?d))))
   =>
   (assert (ROL (nombre ?yo) (rol acosador)))
)

;; Exactamente 1 fantasma más cercano -> Bloqueador
(defrule rolBloqueador
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false) (distPacman ?d))
   
   ;; Existe 1 fantasma distinto más cercano
   (FANTASMA (nombre ?g1&~?yo) (comestible false) (enCarcel false) (distPacman ?d1&:(< ?d1 ?d)))
   
   ;; PERO NO existe un segundo fantasma distinto más cercano
   (not (FANTASMA (nombre ?g2&~?yo&~?g1) (comestible false) (enCarcel false) (distPacman ?d2&:(< ?d2 ?d))))
   =>
   (assert (ROL (nombre ?yo) (rol bloqueador)))
)

;; Exactamente 2 fantasmas más cercanos -> Emboscador
(defrule rolEmboscador
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false) (distPacman ?d))
   
   ;; Existen 2 fantasmas distintos más cercanos
   (FANTASMA (nombre ?g1&~?yo) (comestible false) (enCarcel false) (distPacman ?d1&:(< ?d1 ?d)))
   (FANTASMA (nombre ?g2&~?yo&~?g1) (comestible false) (enCarcel false) (distPacman ?d2&:(< ?d2 ?d)))
   
   ;; PERO NO existe un tercer fantasma distinto más cercano
   (not (FANTASMA (nombre ?g3&~?yo&~?g1&~?g2) (comestible false) (enCarcel false) (distPacman ?d3&:(< ?d3 ?d))))
   =>
   (assert (ROL (nombre ?yo) (rol emboscador)))
)

;; 3 fantasmas más cercanos -> Dispersor
(defrule rolDispersor
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false) (distPacman ?d))
   
   ;; Existen 3 fantasmas distintos más cercanos
   (FANTASMA (nombre ?g1&~?yo) (comestible false) (enCarcel false) (distPacman ?d1&:(< ?d1 ?d)))
   (FANTASMA (nombre ?g2&~?yo&~?g1) (comestible false) (enCarcel false) (distPacman ?d2&:(< ?d2 ?d)))
   (FANTASMA (nombre ?g3&~?yo&~?g1&~?g2) (comestible false) (enCarcel false) (distPacman ?d3&:(< ?d3 ?d)))
   =>
   (assert (ROL (nombre ?yo) (rol dispersor)))
)

;; =========================================================================
;; ---- ACCIONES SEGÚN EL ROL (Sustituyen a G1) ----------------------------
;; =========================================================================

(defrule accionAcosador
   (YO (nombre ?yo))
   (ROL (nombre ?yo) (rol acosador))
   =>
   (assert (ACTION (id perseguir) (priority 30) (info "R1: acosador, voy a por ella")))
)

(defrule accionBloqueador
   (YO (nombre ?yo))
   (ROL (nombre ?yo) (rol bloqueador))
   =>
   (assert (ACTION (id interceptar) (priority 20) (info "R2: bloqueador, le corto el paso")))
)

(defrule accionDispersor
   (YO (nombre ?yo))
   (ROL (nombre ?yo) (rol dispersor))
   =>
   (assert (ACTION (id patrullar) (priority 10) (info "R3: dispersor, cubro otra zona")))
)

(defrule accionEmboscador
   (YO (nombre ?yo))
   (ROL (nombre ?yo) (rol emboscador))
   (salidaPacman ?c)   ; hecho ordenado que genera GhostsInput: proximo cruce en la direccion de Ms. Pac-Man
   =>
   (assert (ACTION (id emboscar) (priority 15) (cruce ?c)
                   (info "R4: emboscador, espero en el cruce por el que ella va a salir"))))

;; =========================================================================
;; ---- SUPERVIVENCIA Y ESTADOS CRÍTICOS (Mandan sobre el rol) -------------
;; =========================================================================

;; ---- G2: Supervivencia de fantasmas comestibles -------------------------

;; G2a · Peligro inminente: la prioridad absoluta es alejarse de Ms. Pac-Man
(defrule huirComestiblePanico
   (declare (salience 50))
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) 
             (comestible true) 
             (tiempoComestible ?t&:(> ?t 5))
             (distPacman ?d&:(< ?d 20)))
   =>
   (bind ?prio (+ 50 (- 20 ?d)))
   (assert (ACTION (id huir) 
                   (info (str-cat "G2a: panico, dist=" ?d " t_comestible=" ?t)) 
                   (priority ?prio)))
)

;; G2b · Distancia de seguridad: huir intentando no agruparse con otros fantasmas
(defrule huirComestibleDisperso
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible true) (distPacman ?d&:(>= ?d 40)))
   =>
   (assert (ACTION (id huir_disperso) (info "G2b: comestible, huir separandose del grupo") (priority 50)))
)

;; G2c · Deja de huir si está lo suficientemente lejos de Ms. Pac-man
(defrule comestibleSeguro
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible true)
             (tiempoComestible ?t) (distPacman ?d&:(> ?d (+ ?t 10))))
   =>
   (assert (ACTION (id perseguir) (priority 55) (info "G2c: seguro hasta que acabe el efecto"))))

;; G3 · si Ms. Pac-Man está junto a una píldora de poder, no acercarse (Prioridad 40)
;; Solo aplica si estoy libre y no soy comestible
(defrule huirDeLaPPill
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (enCarcel false) (comestible false))
   (MSPACMAN (distPPill ?d&:(< ?d 15)))
   =>
   (assert (ACTION (id huir) (priority 40) (info "G3: Ms. Pac-Man junto a una PPill")))
)

;; Si quedan pocas pildoras y no quedan pildoras de poder van todos a por Ms. PacMan
(defrule finalSinPP
   (YO (nombre ?yo))
   (MSPACMAN (numPills ?n&:(< ?n 20)) (numPP 0))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false))
   =>
   (assert (ACTION (id perseguir) (priority 35) (info "Fase final: presión total"))))
;; =========================================================================
;; ---- SITUACIONES NUEVAS (sustituyen a accionCarcel y seleccionar-mejor-accion)
;; =========================================================================
;; El motor ya se queda con la ACTION de mayor prioridad, no hace falta limpiar.

;; R5 · Quedan pocas pastillas pero aun hay PP: la PP es lo unico que salva a
;; Ms. Pac-Man, asi que el no-comestible mas cercano a la PP que ella buscaria la vigila.
(defrule vigilarUltimasPP
   (YO (nombre ?yo))
   (MSPACMAN (numPP ?n&:(> ?n 0)) (numPills ?p&:(< ?p 60)))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false) (distMejorPP ?dg))
   (not (FANTASMA (nombre ?otro&~?yo) (comestible false) (enCarcel false)
                  (distMejorPP ?do&:(< ?do ?dg))))
   =>
   (assert (ACTION (id vigilar_pp) (priority 36)
                   (info "R5: quedan pocas pastillas, vigilo la PP que ella buscaria"))))

;; R6 · Algun companero es comestible: ella va a estar cazandolo y no me teme a mi,
;; asi que ataco directo mientras esta distraida.
(defrule aprovecharCaza
   (YO (nombre ?yo))
   (FANTASMA (nombre ?yo) (comestible false) (enCarcel false))
   (exists (FANTASMA (nombre ?otro&~?yo) (comestible true) (enCarcel false)))
   =>
   (assert (ACTION (id perseguir) (priority 33)
                   (info "R6: ella caza a un companero, la ataco por detras"))))
