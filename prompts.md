Los prompts usados para la clase mcts-heur son los siguientes:
# Primer prompt
quiero incluir en los modelos de mcts una heurística que incentive las jugadas que toman posesión del centro del tablero, y penaliza las jugadas que dejan material expuesto a que lo capture el rival, cómo lo podría hacer si quiero añadirla en la declaración de los modelos de la clase que ejecuta la simulación, sabiendo que el constructor de la clase mcts tiene este aspecto:
def __init__(self, nombre="grupoYY", c=1.4, profundidad=10, iteraciones=None, recompensa=recompensa):
        self.nombre = nombre
        self.c = c
        self.profundidad = profundidad
        self.iteraciones = iteraciones
        self.recompensa = recompensa    # la heurística: otra función con la misma forma, para probar la vuestra
        self.estadisticas = []      # (jugada, visitas, valor medio) de la raíz: la ventana las pinta

# Lo que devuelve

VALOR = {chess.PAWN: 1, chess.KNIGHT: 3, chess.BISHOP: 3, chess.ROOK: 5, chess.QUEEN: 9, chess.KING: 100}
CENTRO = (chess.D4, chess.E4, chess.D5, chess.E5)


def puntos_centro(tablero, color):
    """Ocupar y atacar las 4 casillas centrales, mío menos del rival."""
    p = 0.0
    for casilla in CENTRO:
        pieza = tablero.piece_at(casilla)
        if pieza:
            p += 0.3 if pieza.color == color else -0.3
        p += 0.1 * (len(tablero.attackers(color, casilla)) - len(tablero.attackers(not color, casilla)))
    return p


def perdida_max(tablero, bando):
    """Lo máximo que perdería `bando` si el rival capturara ahora la pieza que mejor le convenga."""
    peor = 0
    for casilla, pieza in tablero.piece_map().items():
        if pieza.color != bando or pieza.piece_type == chess.KING:
            continue
        atacantes = tablero.attackers(not bando, casilla)
        if not atacantes:
            continue
        valor = VALOR[pieza.piece_type]
        if tablero.is_attacked_by(bando, casilla):          # está defendida: sólo pierdo si el atacante vale menos
            menor = min(VALOR[tablero.piece_type_at(a)] for a in atacantes)
            perdida = max(0, valor - menor)
        else:                                               # colgada
            perdida = valor
        peor = max(peor, perdida)
    return peor


def hacer_recompensa(w_centro=1.0, w_expuesto=1.0):
    def f(tablero, color):
        if tablero.is_checkmate() or tablero.is_stalemate() or tablero.is_insufficient_material():
            return recompensa(tablero, color)               # los finales ya están resueltos en la base
        puntos = material(tablero, color)
        puntos += w_centro * puntos_centro(tablero, color)
        # Sólo captura el bando al que le toca, así que su mejor captura cuenta a su favor
        ganancia = perdida_max(tablero, not tablero.turn)
        puntos += ganancia if tablero.turn == color else -ganancia
        return 1 / (1 + math.exp(-puntos / 3))
    return f

# Segundo prompt
qué hace w_expuesto en la función? porque dentro de la función hacer recompensa no se usa

# Lo que devuelve
def hacer_recompensa(w_centro=1.0, w_expuesto=1.0):
    def f(tablero, color):
        if tablero.is_checkmate() or tablero.is_stalemate() or tablero.is_insufficient_material():
            return recompensa(tablero, color)
        puntos = material(tablero, color)
        if w_centro:
            puntos += w_centro * puntos_centro(tablero, color)
        if w_expuesto:
            # Sólo captura el bando al que le toca, así que su mejor captura cuenta a su favor
            ganancia = perdida_max(tablero, not tablero.turn)
            puntos += w_expuesto * (ganancia if tablero.turn == color else -ganancia)
        return 1 / (1 + math.exp(-puntos / 3))
    return f

# Tercer prompt
podrías modificar la función perdida_max para que, aunque el caballo y el alfil valgan lo mismo, se penalice más la pérdida de un alfil, ya que, al tener más alcance que un caballo, tiene más valor estratégico que el caballo, aunque en puntuación valgan lo mismo?

# Lo que devuelve
Basta con subir un poco el valor del alfil en el diccionario VALOR

Esta interacción no se usa, ya que lo que proponía el LLM no era lo que estabamos buscando, y no se ajusta a la realidad de las puntuaciones de las piezas

# Cuarto prompt
puedes hacer entonces cambios en las diferentes funciones para que se ajusten a las siguientes características:
que los peones más avanzados tengan cada vez más valor, sobretodo en situaciones en las que no tengan más piezas delante de ellos, es decir, sean lo que se conocen como "peón aislado", y que además esto se potencie a medida que vayan quedando cada vez menos piezas en el tablero, ya que eso implica que hay cada vez menos amenazas para esos peones que luego se pueden transformar en damas

# Lo que devuelve
* Todo lo que está en el apartado de heurística de la clase mcts-heur