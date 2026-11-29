"""Minimax con poda alfa-beta para ajedrez. Grupo APF_DGR_JPC_SBV.

Es la primera parte de la guía. Cada función con
    raise NotImplementedError
es un hueco. Cuando rellenéis el del paso A1, A2 o A3, comprobadlo con
    python comprobar.py a1
(o, en VS Code, "Comprobar paso…" en Ejecutar y depurar).
"""
import math
import random
import time

import chess

from ajedrez import VALOR, material

MATE = 1000     # más que todo el material junto: un mate vale más que cualquier ventaja


# ---------------------------------------------------------------- paso A1
def evaluar(tablero, color, heuristica=None):
    """Cuánto le gusta el tablero a `color`, en puntos de material.

    Mate: -MATE si `color` está mateado y +MATE si lo está el rival.
    Ahogado o material insuficiente: 0, son tablas.
    Si la partida sigue: material(tablero, color).

    Es la heurística más sencilla posible: sólo cuenta piezas. Mejorarla es parte de la práctica.
    """
    if tablero.is_checkmate():
        return -MATE if tablero.turn == color else MATE
    if tablero.is_stalemate() or tablero.is_insufficient_material():
        return 0
    return material(tablero, color) + (heuristica(tablero, color) if heuristica else 0)


# ---------------------------------------------------------------- paso A2
def minimax(tablero, profundidad, color, evaluar=evaluar):
    """El valor de la posición para `color`, mirando `profundidad` medias jugadas más.

    Si la partida ha terminado o la profundidad es 0: evaluar(tablero, color).
    Si mueve `color` (tablero.turn == color), es un nodo de MAX: el mayor valor de sus hijos.
    Si mueve el rival, es de MIN: el menor.
    Para mirar un hijo: tablero.push(jugada), la llamada con profundidad - 1, y tablero.pop().
    `evaluar` es la heurística: pasadla tal cual en la llamada recursiva.
    """
    if profundidad == 0 or tablero.is_game_over():
        return evaluar(tablero, color)
    maximizar = tablero.turn == color
    mejor = -math.inf if maximizar else math.inf
    for jugada in tablero.legal_moves:
        tablero.push(jugada)
        v = minimax(tablero, profundidad - 1, color, evaluar)
        tablero.pop()
        mejor = max(mejor, v) if maximizar else min(mejor, v)
    return mejor


# ---------------------------------------------------------------- paso A3
def alfabeta(tablero, profundidad, color, alfa=-math.inf, beta=math.inf, evaluar=evaluar):
    """Lo mismo que minimax, con la poda: devuelve el mismo valor mirando menos posiciones.

    alfa: lo que MAX ya tiene asegurado por otra rama. beta: lo que MIN ya tiene asegurado.
    En un nodo de MAX, cada hijo sube alfa; en uno de MIN, baja beta.
    En cuanto alfa >= beta, el resto de hijos sobra.
    """
    if profundidad == 0 or tablero.is_game_over():
        return evaluar(tablero, color)
    maximizar = tablero.turn == color
    mejor = -math.inf if maximizar else math.inf
    for jugada in ordenar(tablero, list(tablero.legal_moves)):
        tablero.push(jugada)
        v = alfabeta(tablero, profundidad - 1, color, alfa, beta, evaluar)
        tablero.pop()
        if maximizar:
            mejor = max(mejor, v)
            alfa = max(alfa, mejor)
        else:
            mejor = min(mejor, v)
            beta = min(beta, mejor)
        if alfa >= beta:
            break
    return mejor


# ---------------------------------------------------------------- hecho: el orden y el jugador
def ordenar(tablero, jugadas):
    """Las capturas primero, y entre ellas las de la pieza más valiosa: así la poda corta antes."""
    def valor_capturado(j):
        pieza = tablero.piece_at(j.to_square)
        return VALOR[pieza.piece_type] if pieza else (1 if tablero.is_en_passant(j) else 0)
    return sorted(jugadas, key=valor_capturado, reverse=True)


class Minimax:
    """El jugador. `profundidad` son las medias jugadas que mira, contando la suya; con
    `poda=False` usa minimax a secas (para comparar lo que tardan); `evaluar` es la heurística."""

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-ab", profundidad=2, poda=True, evaluar=evaluar):
        self.nombre = nombre
        self.profundidad = profundidad
        self.poda = poda
        self.evaluar = evaluar      # la heurística: otra función con la misma forma, para probar la vuestra

    def valor(self, tablero, color):
        """El valor de la posición después de una jugada: lo que diga la búsqueda que toque."""
        if self.poda:
            return alfabeta(tablero, self.profundidad - 1, color, evaluar=self.evaluar)
        return minimax(tablero, self.profundidad - 1, color, evaluar=self.evaluar)

    def elegir(self, tablero, tiempo):
        color = tablero.turn
        mejor, mejores = -math.inf, []
        for jugada in ordenar(tablero, list(tablero.legal_moves)):
            tablero.push(jugada)
            v = self.valor(tablero, color)
            tablero.pop()
            if v > mejor:
                mejor, mejores = v, [jugada]
            elif v == mejor:
                mejores.append(jugada)
        self.mejor_valor = mejor
        return random.choice(mejores)       # entre las que empatan, una al azar: así no juega siempre igual


class MinimaxV1(Minimax):
    CENTRO = [chess.D4, chess.E4, chess.D5, chess.E5]
    TERMINOS = {}

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v1", profundidad=2, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, evaluar=self.evaluar_con_heuristica)
        for peso, valor in (pesos or {}).items():
            setattr(self, peso, valor)
        self.terminos = [getattr(self, t) for t, ps in self.TERMINOS.items() if any(getattr(self, p) for p in ps)]

    def heuristica(self, tablero, color):
        if not self.terminos:
            return 0
        return self.puntos(tablero, color) - self.puntos(tablero, not color)

    def puntos(self, tablero, color):
        return sum(termino(tablero, color) for termino in self.terminos)

    def evaluar_con_heuristica(self, tablero, color):
        return evaluar(tablero, color, self.heuristica)


class MinimaxV2(MinimaxV1):
    PESO_CENTRO_GUIA = 0.1
    TERMINOS = {"centro_guia": ("PESO_CENTRO_GUIA",)}

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v2", profundidad=2, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)

    def centro_guia(self, tablero, color):
        return self.PESO_CENTRO_GUIA * sum(1 for c in self.CENTRO if tablero.color_at(c) == color)


class MinimaxV3(MinimaxV1):
    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v3", profundidad=2, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.asesinas = {}
        self.historia = {}

    def elegir(self, tablero, tiempo):
        color = tablero.turn
        self.asesinas, self.historia = {}, {}
        mejor, mejor_jugada = -math.inf, None
        for jugada in self.ordenar(tablero, list(tablero.legal_moves), 0):
            tablero.push(jugada)
            v = self.buscar(tablero, self.profundidad - 1, color, mejor, math.inf, 1)
            tablero.pop()
            if v > mejor:
                mejor, mejor_jugada = v, jugada
        self.mejor_valor = mejor
        return mejor_jugada

    def buscar(self, tablero, profundidad, color, alfa, beta, ply):
        if profundidad == 0 or tablero.is_game_over():
            return self.evaluar(tablero, color)
        maximizar = tablero.turn == color
        mejor = -math.inf if maximizar else math.inf
        for jugada in self.ordenar(tablero, list(tablero.legal_moves), ply):
            tablero.push(jugada)
            v = self.buscar(tablero, profundidad - 1, color, alfa, beta, ply + 1)
            tablero.pop()
            if maximizar:
                mejor = max(mejor, v)
                alfa = max(alfa, mejor)
            else:
                mejor = min(mejor, v)
                beta = min(beta, mejor)
            if alfa >= beta:
                if not tablero.is_capture(jugada):
                    asesinas = self.asesinas.setdefault(ply, [])
                    if jugada not in asesinas:
                        asesinas.insert(0, jugada)
                        del asesinas[2:]
                    self.historia[jugada] = self.historia.get(jugada, 0) + profundidad * profundidad
                break
        return mejor

    def ordenar(self, tablero, jugadas, ply):
        asesinas = self.asesinas.get(ply, ())

        def clave(j):
            if tablero.is_capture(j):
                victima = tablero.piece_type_at(j.to_square) or chess.PAWN
                return 2000 + 10 * VALOR[victima] - VALOR[tablero.piece_type_at(j.from_square)]
            if j.promotion:
                return 1500
            if j in asesinas:
                return 1000
            return min(self.historia.get(j, 0), 999)
        return sorted(jugadas, key=clave, reverse=True)


class TiempoAgotado(Exception):
    pass


class MinimaxV5(MinimaxV3):
    FRACCION = 0.8
    CRECIMIENTO = 5
    CADA = 128

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v5", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.profundidad_alcanzada = 0

    def elegir(self, tablero, tiempo):
        self.fin = time.perf_counter() + tiempo * self.FRACCION
        tablero = tablero.copy()
        self.asesinas, self.historia = {}, {}
        self.nodos, self.cortar = 0, False
        color = tablero.turn
        orden = self.ordenar(tablero, list(tablero.legal_moves), 0)
        mejor_jugada, self.profundidad_alcanzada = orden[0], 0
        for p in range(1, self.profundidad + 1):
            inicio = time.perf_counter()
            try:
                valor, jugada_p = self.raiz(tablero, p, color, orden)
            except TiempoAgotado:
                break
            mejor_jugada, self.mejor_valor, self.profundidad_alcanzada = jugada_p, valor, p
            orden = [jugada_p] + [j for j in orden if j != jugada_p]
            self.cortar = True
            ahora = time.perf_counter()
            if abs(valor) >= MATE or ahora + (ahora - inicio) * self.CRECIMIENTO > self.fin:
                break
        return mejor_jugada

    def raiz(self, tablero, profundidad, color, orden):
        mejor, mejor_jugada = -math.inf, None
        for jugada in orden:
            tablero.push(jugada)
            try:
                v = self.buscar(tablero, profundidad - 1, color, mejor, math.inf, 1)
            finally:
                tablero.pop()
            if v > mejor:
                mejor, mejor_jugada = v, jugada
        return mejor, mejor_jugada

    def buscar(self, tablero, profundidad, color, alfa, beta, ply):
        self.nodos += 1
        if self.cortar and self.nodos % self.CADA == 0 and time.perf_counter() > self.fin:
            raise TiempoAgotado
        return super().buscar(tablero, profundidad, color, alfa, beta, ply)


class MinimaxV5b(MinimaxV5):
    FRACCION = 1.0
    FRACCION_EXTRA = 1.3
    CAIDA = 0.5

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v5b", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)

    def elegir(self, tablero, tiempo):
        inicio = time.perf_counter()
        self.fin_normal = inicio + tiempo * self.FRACCION
        self.fin_extra = inicio + tiempo * self.FRACCION_EXTRA
        self.fin = self.fin_normal
        tablero = tablero.copy()
        self.asesinas, self.historia = {}, {}
        self.nodos, self.cortar = 0, False
        color = tablero.turn
        orden = self.ordenar(tablero, list(tablero.legal_moves), 0)
        mejor_jugada, valor_anterior, self.profundidad_alcanzada = orden[0], None, 0
        for p in range(1, self.profundidad + 1):
            if self.cortar and time.perf_counter() > self.fin_normal:
                break
            self.parcial = None
            try:
                valor, jugada_p = self.raiz(tablero, p, color, orden, valor_anterior)
            except TiempoAgotado:
                if self.parcial:
                    self.mejor_valor, mejor_jugada = self.parcial
                    self.profundidad_alcanzada = p - 0.5
                break
            mejor_jugada, self.mejor_valor, self.profundidad_alcanzada = jugada_p, valor, p
            valor_anterior = valor
            orden = [jugada_p] + [j for j in orden if j != jugada_p]
            self.cortar = True
            if abs(valor) >= MATE:
                break
        return mejor_jugada

    def raiz(self, tablero, profundidad, color, orden, valor_anterior=None):
        mejor, mejor_jugada = -math.inf, None
        self.fin = self.fin_normal
        for i, jugada in enumerate(orden):
            tablero.push(jugada)
            try:
                v = self.buscar(tablero, profundidad - 1, color, mejor, math.inf, 1)
            finally:
                tablero.pop()
            if v > mejor:
                mejor, mejor_jugada = v, jugada
            self.parcial = (mejor, mejor_jugada)
            if i == 0 and valor_anterior is not None and v < valor_anterior - self.CAIDA:
                self.fin = self.fin_extra
        return mejor, mejor_jugada


EXACTO, COTA_INFERIOR, COTA_SUPERIOR = 0, 1, 2


class MinimaxV4(MinimaxV3):
    MAX_ENTRADAS = 300000

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v4", profundidad=2, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.tabla = {}

    def elegir(self, tablero, tiempo):
        self.color_raiz = tablero.turn
        self.limpiar_tabla(tablero)
        return super().elegir(tablero, tiempo)

    def clave(self, tablero, color):
        return tablero._transposition_key(), color

    def limpiar_tabla(self, tablero):
        if len(self.tabla) > self.MAX_ENTRADAS:
            self.tabla = {}
            return
        piezas = tablero.occupied.bit_count()
        self.tabla = {k: e for k, e in self.tabla.items() if (k[0][6] | k[0][7]).bit_count() <= piezas}

    def sirve(self, profundidad_guardada, profundidad):
        return profundidad_guardada >= profundidad

    def buscar(self, tablero, profundidad, color, alfa, beta, ply):
        if profundidad == 0 or tablero.is_game_over():
            return self.evaluar(tablero, color)
        clave = self.clave(tablero, color)
        entrada = self.tabla.get(clave)
        if entrada and self.sirve(entrada[0], profundidad):
            _, valor, tipo, _ = entrada
            if tipo == EXACTO:
                return valor
            if tipo == COTA_INFERIOR:
                alfa = max(alfa, valor)
            else:
                beta = min(beta, valor)
            if alfa >= beta:
                return valor
        alfa0, beta0 = alfa, beta
        maximizar = tablero.turn == color
        mejor = -math.inf if maximizar else math.inf
        mejor_jugada = None
        for jugada in self.ordenar(tablero, list(tablero.legal_moves), ply):
            tablero.push(jugada)
            v = self.buscar(tablero, profundidad - 1, color, alfa, beta, ply + 1)
            tablero.pop()
            if (v > mejor) if maximizar else (v < mejor):
                mejor, mejor_jugada = v, jugada
            if maximizar:
                alfa = max(alfa, mejor)
            else:
                beta = min(beta, mejor)
            if alfa >= beta:
                if not tablero.is_capture(jugada):
                    asesinas = self.asesinas.setdefault(ply, [])
                    if jugada not in asesinas:
                        asesinas.insert(0, jugada)
                        del asesinas[2:]
                    self.historia[jugada] = self.historia.get(jugada, 0) + profundidad * profundidad
                break
        if mejor <= alfa0:
            tipo = COTA_SUPERIOR
        elif mejor >= beta0:
            tipo = COTA_INFERIOR
        else:
            tipo = EXACTO
        self.tabla[clave] = (profundidad, mejor, tipo, mejor_jugada)
        return mejor

    def ordenar(self, tablero, jugadas, ply):
        ordenadas = super().ordenar(tablero, jugadas, ply)
        entrada = self.tabla.get(self.clave(tablero, self.color_raiz))
        if entrada and entrada[3] in ordenadas:
            ordenadas.remove(entrada[3])
            ordenadas.insert(0, entrada[3])
        return ordenadas


class MinimaxV6(MinimaxV5b, MinimaxV4):
    MAX_ENTRADAS = 100000

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v6", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)

    def elegir(self, tablero, tiempo):
        inicio = time.perf_counter()
        self.color_raiz = tablero.turn
        self.limpiar_tabla(tablero)
        return MinimaxV5b.elegir(self, tablero, tiempo - (time.perf_counter() - inicio))


class MinimaxV6b(MinimaxV6):
    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v6b", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)

    def buscar(self, tablero, profundidad, color, alfa, beta, ply):
        if tablero.is_repetition(2):
            return 0
        return super().buscar(tablero, profundidad, color, alfa, beta, ply)


class MinimaxV7(MinimaxV6b):
    VALOR_CABALLO = 3.0
    VALOR_ALFIL = 3.0
    VALOR_TORRE = 5.0
    VALOR_DAMA = 9.0
    PESO_CENTRO = 0.03
    PESO_ENROCADO = 0.3
    PESO_SIN_ENROQUE = 0.3
    PESO_CONECTADO = 0.05
    PESO_DOBLADO = 0.1
    PESO_AISLADO = 0.1
    PESO_COLUMNA_ABIERTA = 0.2
    PESO_COLUMNA_SEMIABIERTA = 0.1
    PESO_DEFENDIDA = 0.03
    PESO_SIN_DEFENSA = 0.05
    PESO_REY_EXPUESTO = 0.02
    PESO_SALTO_REY = 0.02
    PESO_MOVILIDAD = 0.01
    PESO_DESARROLLO = 0.1
    ESCALAS = {"VALOR_CABALLO": 0.1, "VALOR_ALFIL": 0.1, "VALOR_TORRE": 0.1, "VALOR_DAMA": 0.1,
               "PESO_CENTRO": 0.5, "PESO_ENROCADO": 0.5, "PESO_SIN_ENROQUE": 0.5, "PESO_CONECTADO": 0.5,
               "PESO_DOBLADO": 0.5, "PESO_AISLADO": 0.5, "PESO_COLUMNA_ABIERTA": 0.5, "PESO_COLUMNA_SEMIABIERTA": 0.5,
               "PESO_DEFENDIDA": 0.5, "PESO_SIN_DEFENSA": 0.5, "PESO_REY_EXPUESTO": 0.5, "PESO_SALTO_REY": 0.5,
               "PESO_MOVILIDAD": 0.5, "PESO_DESARROLLO": 0.5}
    TERMINOS = {
        "centro": ("PESO_CENTRO",),
        "enroque": ("PESO_ENROCADO", "PESO_SIN_ENROQUE"),
        "peones": ("PESO_CONECTADO", "PESO_DOBLADO", "PESO_AISLADO"),
        "columnas": ("PESO_COLUMNA_ABIERTA", "PESO_COLUMNA_SEMIABIERTA"),
        "piezas": ("PESO_DEFENDIDA", "PESO_SIN_DEFENSA", "PESO_MOVILIDAD", "PESO_DESARROLLO"),
        "rey": ("PESO_REY_EXPUESTO", "PESO_SALTO_REY"),
    }

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v7", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.valores = {chess.PAWN: 1.0, chess.KNIGHT: self.VALOR_CABALLO, chess.BISHOP: self.VALOR_ALFIL,
                        chess.ROOK: self.VALOR_TORRE, chess.QUEEN: self.VALOR_DAMA, chess.KING: 0.0}

    def evaluar_con_heuristica(self, tablero, color):
        if tablero.is_checkmate():
            return -MATE if tablero.turn == color else MATE
        if tablero.is_stalemate() or tablero.is_insufficient_material():
            return 0
        total = 0.0
        for tipo, valor in self.valores.items():
            total += valor * (len(tablero.pieces(tipo, color)) - len(tablero.pieces(tipo, not color)))
        return total + self.heuristica(tablero, color)

    def centro(self, tablero, color):
        return self.PESO_CENTRO * sum(tablero.attackers_mask(color, c).bit_count() for c in self.CENTRO)

    def enroque(self, tablero, color):
        rey = tablero.king(color)
        fila = 0 if color == chess.WHITE else 7
        if rey is not None and chess.square_rank(rey) == fila and chess.square_file(rey) in (0, 1, 2, 6, 7):
            return self.PESO_ENROCADO
        if not tablero.has_castling_rights(color):
            return -self.PESO_SIN_ENROQUE
        return 0

    def peones(self, tablero, color):
        p = tablero.pieces_mask(chess.PAWN, color)
        if not p:
            return 0
        lados = ((p & ~chess.BB_FILE_A) >> 1) | ((p & ~chess.BB_FILE_H) << 1)
        if color == chess.WHITE:
            defendidos = (((p & ~chess.BB_FILE_A) << 7) | ((p & ~chess.BB_FILE_H) << 9)) & chess.BB_ALL
        else:
            defendidos = ((p & ~chess.BB_FILE_H) >> 7) | ((p & ~chess.BB_FILE_A) >> 9)
        conectados = (p & (lados | defendidos)).bit_count()
        doblados = aislados = 0
        for f in range(8):
            n = (p & chess.BB_FILES[f]).bit_count()
            if n:
                doblados += n - 1
                vecinas = (chess.BB_FILES[f - 1] if f > 0 else 0) | (chess.BB_FILES[f + 1] if f < 7 else 0)
                if not p & vecinas:
                    aislados += n
        return self.PESO_CONECTADO * conectados - self.PESO_DOBLADO * doblados - self.PESO_AISLADO * aislados

    def columnas(self, tablero, color):
        mios = tablero.pieces_mask(chess.PAWN, color)
        suyos = tablero.pieces_mask(chess.PAWN, not color)
        total = 0.0
        for c in chess.scan_forward((tablero.rooks | tablero.queens) & tablero.occupied_co[color]):
            columna = chess.BB_FILES[chess.square_file(c)]
            if not columna & mios:
                total += self.PESO_COLUMNA_SEMIABIERTA if columna & suyos else self.PESO_COLUMNA_ABIERTA
        return total

    def piezas(self, tablero, color):
        mias = tablero.occupied_co[color]
        p = tablero.pieces_mask(chess.PAWN, color)
        if color == chess.WHITE:
            cubiertas = (((p & ~chess.BB_FILE_A) << 7) | ((p & ~chess.BB_FILE_H) << 9)) & chess.BB_ALL
        else:
            cubiertas = ((p & ~chess.BB_FILE_H) >> 7) | ((p & ~chess.BB_FILE_A) >> 9)
        fila = chess.BB_RANK_1 if color == chess.WHITE else chess.BB_RANK_8
        movilidad = desarrolladas = 0
        for c in chess.scan_forward(mias & ~tablero.pawns):
            ataques = tablero.attacks_mask(c)
            cubiertas |= ataques
            if not tablero.kings & chess.BB_SQUARES[c]:
                movilidad += (ataques & ~mias).bit_count()
        desarrolladas = ((tablero.knights | tablero.bishops) & mias & ~fila).bit_count()
        protegibles = mias & ~tablero.kings
        defendidas = (protegibles & cubiertas).bit_count()
        solas = protegibles.bit_count() - defendidas
        return (self.PESO_DEFENDIDA * defendidas - self.PESO_SIN_DEFENSA * solas
                + self.PESO_MOVILIDAD * movilidad + self.PESO_DESARROLLO * desarrolladas)

    def rey(self, tablero, color):
        rey = tablero.king(color)
        if rey is None:
            return 0
        rival = tablero.occupied_co[not color]
        fase = min(1.0, (4 * (tablero.queens & rival).bit_count() + 2 * (tablero.rooks & rival).bit_count()
                         + ((tablero.bishops | tablero.knights) & rival).bit_count()) / 12)
        if fase == 0:
            return 0
        mias = tablero.occupied_co[color]
        ocupadas = tablero.occupied
        lineas = (chess.BB_DIAG_ATTACKS[rey][chess.BB_DIAG_MASKS[rey] & ocupadas]
                  | chess.BB_FILE_ATTACKS[rey][chess.BB_FILE_MASKS[rey] & ocupadas]
                  | chess.BB_RANK_ATTACKS[rey][chess.BB_RANK_MASKS[rey] & ocupadas]) & ~mias
        saltos = (chess.BB_KNIGHT_ATTACKS[rey] & ~mias).bit_count() if tablero.knights & rival else 0
        return -fase * (self.PESO_REY_EXPUESTO * lineas.bit_count() + self.PESO_SALTO_REY * saltos)


class MinimaxV7b(MinimaxV7):
    PESO_SIN_DEFENSA = 0
    PESO_AMENAZA = 0.3
    PESO_TURNO = 0.5
    ESCALAS = {**{p: e for p, e in MinimaxV7.ESCALAS.items() if p != "PESO_SIN_DEFENSA"},
               "PESO_AMENAZA": 0.5, "PESO_TURNO": 0.5}
    TERMINOS = {**MinimaxV7.TERMINOS,
                "piezas": ("PESO_DEFENDIDA", "PESO_MOVILIDAD", "PESO_DESARROLLO"),
                "amenazas": ("PESO_AMENAZA",)}

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v7b", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.clave_mapas, self.mapas_guardados = None, {}

    def mapas(self, tablero, color):
        clave = (tablero.occupied_co[chess.WHITE], tablero.occupied_co[chess.BLACK], tablero.pawns, tablero.knights,
                 tablero.bishops, tablero.rooks, tablero.queens)
        if clave != self.clave_mapas:
            self.clave_mapas, self.mapas_guardados = clave, {}
        if color in self.mapas_guardados:
            return self.mapas_guardados[color]
        mias = tablero.occupied_co[color]
        p = tablero.pieces_mask(chess.PAWN, color)
        if color == chess.WHITE:
            peon = (((p & ~chess.BB_FILE_A) << 7) | ((p & ~chess.BB_FILE_H) << 9)) & chess.BB_ALL
        else:
            peon = ((p & ~chess.BB_FILE_H) >> 7) | ((p & ~chess.BB_FILE_A) >> 9)
        menor = torre = dama = rey = 0
        movilidad = 0
        for c in chess.scan_forward(mias & ~tablero.pawns):
            ataques = tablero.attacks_mask(c)
            tipo = tablero.piece_type_at(c)
            if tipo == chess.KING:
                rey = ataques
                continue
            movilidad += (ataques & ~mias).bit_count()
            if tipo == chess.QUEEN:
                dama |= ataques
            elif tipo == chess.ROOK:
                torre |= ataques
            else:
                menor |= ataques
        mapa = (peon | menor | torre | dama | rey, peon, menor, torre, dama, movilidad)
        self.mapas_guardados[color] = mapa
        return mapa

    def piezas(self, tablero, color):
        mias = tablero.occupied_co[color]
        cubiertas, _, _, _, _, movilidad = self.mapas(tablero, color)
        fila = chess.BB_RANK_1 if color == chess.WHITE else chess.BB_RANK_8
        desarrolladas = ((tablero.knights | tablero.bishops) & mias & ~fila).bit_count()
        defendidas = (mias & ~tablero.kings & cubiertas).bit_count()
        return (self.PESO_DEFENDIDA * defendidas + self.PESO_MOVILIDAD * movilidad
                + self.PESO_DESARROLLO * desarrolladas)

    def amenazas(self, tablero, color):
        atacadas, peon, menor, torre, dama, _ = self.mapas(tablero, not color)
        objetivo = tablero.occupied_co[color] & ~tablero.kings & atacadas
        if not objetivo:
            return 0
        cubiertas = self.mapas(tablero, color)[0]
        valor_menor = min(self.VALOR_CABALLO, self.VALOR_ALFIL)
        riesgo = 0.0
        for c in chess.scan_forward(objetivo):
            casilla = chess.BB_SQUARES[c]
            valor = self.valores[tablero.piece_type_at(c)]
            if not cubiertas & casilla:
                riesgo += valor
            elif peon & casilla:
                riesgo += max(0.0, valor - 1.0)
            elif menor & casilla:
                riesgo += max(0.0, valor - valor_menor)
            elif torre & casilla:
                riesgo += max(0.0, valor - self.VALOR_TORRE)
        factor = max(0.0, 1 - self.PESO_TURNO) if tablero.turn == color else 1 + self.PESO_TURNO
        return -self.PESO_AMENAZA * factor * riesgo


class MinimaxV8(MinimaxV7b):
    VALOR_CABALLO = 2.735
    VALOR_ALFIL = 3.201
    VALOR_TORRE = 5.279
    VALOR_DAMA = 8.569
    PESO_CENTRO = 0.0016
    PESO_ENROCADO = 0.1034
    PESO_SIN_ENROQUE = 0.0819
    PESO_CONECTADO = 0.0462
    PESO_DOBLADO = 0.0481
    PESO_AISLADO = 0.0589
    PESO_COLUMNA_ABIERTA = 0.1998
    PESO_COLUMNA_SEMIABIERTA = 0.1174
    PESO_DEFENDIDA = 0.0366
    PESO_REY_EXPUESTO = 0.0300
    PESO_SALTO_REY = 0.0137
    PESO_MOVILIDAD = 0.0222
    PESO_DESARROLLO = 0.2569
    PESO_AMENAZA = 0.3973
    PESO_TURNO = 1.321

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v8", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)


class MinimaxV9(MinimaxV8):
    MAX_CAPTURAS = 8
    MARGEN_DELTA = 2.0

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v9", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)

    def buscar(self, tablero, profundidad, color, alfa, beta, ply):
        if profundidad <= 0:
            if tablero.is_repetition(2):
                return 0
            return self.tranquila(tablero, color, alfa, beta, 0)
        return super().buscar(tablero, profundidad, color, alfa, beta, ply)

    def tranquila(self, tablero, color, alfa, beta, nivel):
        self.nodos += 1
        if self.cortar and self.nodos % self.CADA == 0 and time.perf_counter() > self.fin:
            raise TiempoAgotado
        quieto = self.evaluar(tablero, color)
        if abs(quieto) >= MATE or nivel >= self.MAX_CAPTURAS:
            return quieto
        maximizar = tablero.turn == color
        if maximizar:
            if quieto >= beta:
                return quieto
            alfa = max(alfa, quieto)
        else:
            if quieto <= alfa:
                return quieto
            beta = min(beta, quieto)
        mejor = quieto
        for jugada in self.capturas(tablero, quieto, alfa, beta, maximizar):
            tablero.push(jugada)
            v = self.tranquila(tablero, color, alfa, beta, nivel + 1)
            tablero.pop()
            if maximizar:
                if v > mejor:
                    mejor = v
                    alfa = max(alfa, v)
            elif v < mejor:
                mejor = v
                beta = min(beta, v)
            if alfa >= beta:
                break
        return mejor

    def capturas(self, tablero, quieto, alfa, beta, maximizar):
        rival = not tablero.turn
        lista = []
        for jugada in tablero.generate_legal_captures():
            victima = tablero.piece_type_at(jugada.to_square) or chess.PAWN
            ganancia = self.valores[victima] + (self.VALOR_DAMA - 1 if jugada.promotion else 0)
            if maximizar and quieto + ganancia + self.MARGEN_DELTA <= alfa:
                continue
            if not maximizar and quieto - ganancia - self.MARGEN_DELTA >= beta:
                continue
            atacante = self.valores[tablero.piece_type_at(jugada.from_square)]
            if atacante > ganancia and tablero.is_attacked_by(rival, jugada.to_square):
                continue
            lista.append((ganancia * 10 - atacante, jugada))
        lista.sort(key=lambda x: x[0], reverse=True)
        return [j for _, j in lista]


class MinimaxV9b(MinimaxV9):
    PROFUNDIDAD_ORDEN = 3

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v9b", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.profundidad_nodo = 0

    def buscar(self, tablero, profundidad, color, alfa, beta, ply):
        self.profundidad_nodo = profundidad
        return super().buscar(tablero, profundidad, color, alfa, beta, ply)

    def ordenar(self, tablero, jugadas, ply):
        ordenadas = super().ordenar(tablero, jugadas, ply)
        if ply == 0 or self.profundidad_nodo < self.PROFUNDIDAD_ORDEN:
            return ordenadas
        asesinas = self.asesinas.get(ply, ())
        primeras, tranquilas = [], []
        for i, jugada in enumerate(ordenadas):
            if i == 0 or jugada.promotion or jugada in asesinas or tablero.is_capture(jugada):
                primeras.append(jugada)
            else:
                tranquilas.append(jugada)
        mueve = tablero.turn
        valores = []
        for jugada in tranquilas:
            if self.cortar and time.perf_counter() > self.fin:
                raise TiempoAgotado
            tablero.push(jugada)
            valores.append((self.evaluar(tablero, mueve), jugada))
            tablero.pop()
        valores.sort(key=lambda x: x[0], reverse=True)
        return primeras + [j for _, j in valores]


class MinimaxV10(MinimaxV9):
    RELOJ = 60.0
    RESERVA = 3.0
    PARTIDA = 70
    MIN_FALTAN = 20
    MINIMO = 0.05
    JUGADAS_APERTURA = 4
    PIEZAS_FINAL = 4
    POCAS_JUGADAS = 8
    ATAQUES_REY = 3
    RIESGO = 1.0
    GANANCIA_EVIDENTE = 3.0
    FACTOR_APERTURA = 0.7
    FACTOR_FINAL = 0.8
    FACTOR_PELIGRO = 1.3
    FACTOR_POCAS = 0.8
    FACTOR_PREVISTA = 0.5
    FACTOR_EVIDENTE = 0.3

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v10", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.gastado = 0.0
        self.jugadas = 0
        self.esperada = None
        self.presupuesto_usado = 0.0
        self.motivo = ""

    def elegir(self, tablero, tiempo):
        inicio = time.perf_counter()
        try:
            return self.decidir(tablero, tiempo, inicio)
        finally:
            self.gastado += time.perf_counter() - inicio
            self.jugadas += 1

    def decidir(self, tablero, tiempo, inicio):
        legales = list(tablero.legal_moves)
        if len(legales) == 1:
            self.profundidad_alcanzada, self.motivo, self.esperada = 0, "única", None
            return legales[0]
        prevista = None
        if self.esperada and self.esperada[0] == tablero._transposition_key() and self.esperada[1] in legales:
            prevista = self.esperada[1]
        if prevista and self.ganancia(tablero, prevista) >= self.GANANCIA_EVIDENTE:
            self.profundidad_alcanzada, self.motivo, self.esperada = 0, "prevista", None
            return prevista
        presupuesto = self.presupuesto(tablero, tiempo, legales, prevista)
        self.presupuesto_usado = presupuesto
        jugada = super().elegir(tablero, presupuesto - (time.perf_counter() - inicio))
        self.esperada = self.siguiente(tablero, jugada)
        return jugada

    def presupuesto(self, tablero, tiempo, legales, prevista):
        restante = max(0.0, self.RELOJ - self.gastado - self.RESERVA)
        base = restante / max(self.MIN_FALTAN, self.PARTIDA - self.jugadas)
        mueve = tablero.turn
        factor, motivos = 1.0, []
        piezas = (tablero.occupied & ~tablero.pawns & ~tablero.kings).bit_count()
        if self.jugadas < self.JUGADAS_APERTURA:
            factor *= self.FACTOR_APERTURA
            motivos.append("apertura")
        elif piezas <= self.PIEZAS_FINAL:
            factor *= self.FACTOR_FINAL
            motivos.append("final")
        if tablero.is_check() or self.rey_atacado(tablero, mueve):
            factor *= self.FACTOR_PELIGRO
            motivos.append("rey")
        if self.riesgo(tablero, mueve) >= self.RIESGO:
            factor *= self.FACTOR_PELIGRO
            motivos.append("piezas")
        if len(legales) <= self.POCAS_JUGADAS:
            factor *= self.FACTOR_POCAS
            motivos.append("pocas")
        if prevista:
            factor *= self.FACTOR_PREVISTA
            motivos.append("prevista")
        if any(self.ganancia(tablero, j) >= self.GANANCIA_EVIDENTE for j in legales if tablero.is_capture(j)):
            factor *= self.FACTOR_EVIDENTE
            motivos.append("evidente")
        self.motivo = " ".join(motivos)
        return min(tiempo, max(self.MINIMO, base * factor))

    def ganancia(self, tablero, jugada):
        if not tablero.is_capture(jugada):
            return 0.0
        victima = self.valores[tablero.piece_type_at(jugada.to_square) or chess.PAWN]
        if tablero.is_attacked_by(not tablero.turn, jugada.to_square):
            return victima - self.valores[tablero.piece_type_at(jugada.from_square)]
        return victima

    def rey_atacado(self, tablero, color):
        rey = tablero.king(color)
        if rey is None:
            return False
        atacadas = self.mapas(tablero, not color)[0]
        return (atacadas & chess.BB_KING_ATTACKS[rey]).bit_count() >= self.ATAQUES_REY

    def riesgo(self, tablero, color):
        atacadas, peon, menor, torre, _, _ = self.mapas(tablero, not color)
        objetivo = tablero.occupied_co[color] & ~tablero.kings & atacadas
        cubiertas = self.mapas(tablero, color)[0]
        valor_menor = min(self.VALOR_CABALLO, self.VALOR_ALFIL)
        total = 0.0
        for c in chess.scan_forward(objetivo):
            casilla = chess.BB_SQUARES[c]
            valor = self.valores[tablero.piece_type_at(c)]
            if not cubiertas & casilla:
                total += valor
            elif peon & casilla:
                total += max(0.0, valor - 1.0)
            elif menor & casilla:
                total += max(0.0, valor - valor_menor)
            elif torre & casilla:
                total += max(0.0, valor - self.VALOR_TORRE)
        return total

    def siguiente(self, tablero, jugada):
        t = tablero.copy(stack=False)
        t.push(jugada)
        entrada = self.tabla.get(self.clave(t, self.color_raiz))
        if not entrada or entrada[3] not in t.legal_moves:
            return None
        t.push(entrada[3])
        entrada = self.tabla.get(self.clave(t, self.color_raiz))
        if not entrada or entrada[2] == COTA_SUPERIOR or entrada[3] not in t.legal_moves:
            return None
        return t._transposition_key(), entrada[3]


class MinimaxV10b(MinimaxV10):
    LIMITE_PARTIDA = 100
    TOPE = 1.4
    HOLGURA_TOPE = 1.5
    HOLGURA_ENTERO = 1.0
    PARTIDA = 45
    FACTOR_APERTURA = 1.0
    FACTOR_PREVISTA = 0.7
    FACTOR_EVIDENTE = 0.5

    def __init__(self, nombre="grupoAPF_DGR_JPC_SBV-v10b", profundidad=8, poda=True, pesos=None):
        super().__init__(nombre, profundidad, poda, pesos)
        self.tramo = ""

    def presupuesto(self, tablero, tiempo, legales, prevista):
        restante = self.RELOJ - self.gastado - self.RESERVA
        faltan = max(1, self.LIMITE_PARTIDA - self.jugadas)
        if restante >= self.HOLGURA_TOPE * faltan:
            self.tramo, self.motivo = "tope", "tope"
            presupuesto = self.TOPE * tiempo
        elif restante >= self.HOLGURA_ENTERO * faltan:
            self.tramo, self.motivo = "entero", "entero"
            self.FRACCION_EXTRA = 1.0
            return tiempo
        else:
            self.tramo = "reparto"
            presupuesto = super().presupuesto(tablero, tiempo, legales, prevista)
        self.FRACCION_EXTRA = min(MinimaxV5b.FRACCION_EXTRA, self.TOPE * tiempo / presupuesto)
        return presupuesto
