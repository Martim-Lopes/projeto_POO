package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.ArrayList;
import java.util.List;

public class Ghost extends GameObject implements Interactive {

    private String direction;

    public Ghost(Point2D position, String direction) {
        super(position, "ghost-" + direction, 25);
        this.direction = direction;
        if (direction == null || !List.of("u", "d", "l", "r").contains(direction)) {
            throw new IllegalArgumentException("Direcao invalida: " + direction);
        }
    }

    @Override
    public String getName() {
        return "ghost-" + direction;
    }

    @Override
    public void onPlayerEnter(Room room) {
        room.killPlayer();
    }


    //praticamente igual ao move do baba
    // nao e preciso ser boleana, podia ser so void
    public boolean move(Direction dir, Room room) {
        if (dir == null || room == null) {
            return false;
        }
        Direction opposite = dir.opposite();
        direction = letterFor(opposite);
        Point2D next = getPosition().plus(opposite.asVector());

        if (!room.canGhostPass(next)) {
            return false;
        }

        List<Pushable> chain = new ArrayList<>();
        Point2D cursor = next;
        int consecutiveWords = 0;
        Rock melted = null;

        while (room.canPush(cursor)) {
            Pushable push = room.getPushableObject(cursor);
            if (!chain.isEmpty()) {
                Pushable previous = chain.get(chain.size() - 1);
                if (previous instanceof Rock && push instanceof Acid) {
                    melted = (Rock) chain.remove(chain.size() - 1);
                    break;
                }
                if (previous instanceof Acid && push instanceof Rock) {
                    melted = (Rock) push;
                    break;
                }
            }
            if (push instanceof WordObject) {
                consecutiveWords++;
                if (consecutiveWords > 1) {
                    return false;
                }
            } else {
                consecutiveWords = 0;
            }
            chain.add(push);
            cursor = cursor.plus(opposite.asVector());
        }

        if (!chain.isEmpty() || melted != null) {
            if (melted == null && !room.canMove(cursor)) {
                return false;
            }
            for (Pushable obj : chain) {
                obj.setPosition(obj.getPosition().plus(opposite.asVector()));
                obj.onPushed(false);
            }
            if (melted != null) {
                room.removeObject(melted);
            }
            room.handleHoleInteractions(chain);
            room.handleAcidInteractions(chain);
            room.updateRules();
        }

        setPosition(next);
        room.handleGhostInteractions(this);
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
