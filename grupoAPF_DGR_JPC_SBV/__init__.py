"""El paquete de vuestro grupo. Cambiad YY por vuestra letra en el nombre de la carpeta."""
from .mcts import MCTS
from .minimax import Minimax, MinimaxV10b


def jugador():
    """La versión que entregáis como la vuestra: sin argumentos, y con el nombre de vuestro grupo.
    Puede ser un MCTS, un Minimax o lo vuestro: lo que mejor os haya ido en comparar.py."""
    return MinimaxV10b(nombre="grupoAPF_DGR_JPC_SBV")
