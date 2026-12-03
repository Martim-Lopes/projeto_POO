package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

// Monstro que persegue o Baba com a regra de movimento dos fantasmas do Pac-Man.
// Em cada passo, olha para as casas vizinhas e escolhe a que fica mais perto do Baba
// (distancia em linha reta). Nunca inverte a marcha, exceto num beco sem saida.
// Se duas casas empatarem, a prioridade e: cima, esquerda, baixo, direita.
// Se apanha o Baba (ou o Baba entra nele), o Baba morre.
public class Monster extends GameObject implements Interactive {

    private static final Direction[] PRIORITY = {Direction.UP, Direction.LEFT, Direction.DOWN, Direction.RIGHT};

    private static final int TICKS_PER_STEP = 1;

    private Direction direction = Direction.RIGHT;
    private int ticksSinceStep = 0;
    public Monster(Point2D position) {
        super(position, "monster-l", 30);
    }

    @Override
    public String getName() {
        return "monster-" + letterFor(direction);
    }

    @Override
    public void onPlayerEnter(Room room) {
        room.killPlayer();
    }

    // o room chama o onTick tal como na bomba
    public void onTick(Room room) {
        // if para ver se o monstro esta no mapa
        if (!room.getObjects().contains(this)) {
            return;
        }
        Baba player = room.getPlayer();
        // se nao existe player ele so morre, nao tem quem perseguir
        if (player == null || !player.isAlive()) {
            return;
        }
        ticksSinceStep++;
        if (ticksSinceStep < TICKS_PER_STEP) {
            return;
        }
        ticksSinceStep = 0;

        Direction d = chooseDirection(room, player.getPosition());
        if (d == null) {
            return;
        }
        direction = d;
        setPosition(getPosition().plus(d.asVector()));
        if (getPosition().equals(player.getPosition())) {
            room.killPlayer();
        }
    }

    private Direction chooseDirection(Room room, Point2D target) {
        Direction best = null;
        long bestDist = Long.MAX_VALUE; // maior numero long, numero gigante
        for (Direction d : PRIORITY) {
            if (d == direction.opposite()) {
                continue;
            }
            Point2D next = getPosition().plus(d.asVector());
            if (!canEnter(room, next)) {
                continue;
            }
            long dx = target.getX() - next.getX();
            long dy = target.getY() - next.getY();
            long dist = dx * dx + dy * dy;      // distancia ao quadrado (nao precisa de raiz)
            if (dist < bestDist) {              // "<" estrito: no empate fica a primeira da prioridade
                bestDist = dist;
                best = d;
            }
        }
        if (best == null) {                     // beco sem saida: so aqui pode voltar para tras
            Direction back = direction.opposite();
            if (canEnter(room, getPosition().plus(back.asVector()))) {
                best = back;
            }
        }
        return best;
    }

    // evita buracos e bater contra outro monstro se existir
    private boolean canEnter(Room room, Point2D p) {
        if (!room.canMove(p)) {
            return false;
        }
        for (GameObject obj : room.getObject(p)) {
            if (obj instanceof Hole || obj instanceof Monster) {
                return false;
            }
        }
        return true;
    }

    private static String letterFor(Direction d) {
        switch (d) {
            case UP:
                return "u";
            case DOWN:
                return "d";
            case LEFT:
                return "l";
            default:
                return "r";
        }
    }
}