package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

import java.util.ArrayList;
import java.util.List;

public class Baba extends GameObject {

    private String direction;
    private boolean alive = true;

    public Baba(Point2D position, String direction) {
        super(position, "baba-" + direction, 25);
        this.direction = direction;
        if (direction == null || !List.of("u", "d", "l", "r").contains(direction)) {
            throw new IllegalArgumentException("Direcao invalida: " + direction);
        }
    }

    @Override
    public String getName() {
        return "baba-" + direction;
    }

    public boolean isAlive() {
        return alive;
    }

    public void kill() {
        alive = false;
    }

    public boolean move(Direction d, Room room) {
        if (!alive || d == null || room == null) {
            return false;
        }
        direction = letterFor(d);
        Point2D next = getPosition().plus(d.asVector());
        // avancamos com o baba antes de empurrar, isso faz a bandeira ser empurravel indiretamente e conseguirmos entrar nela para ganhar
        // o baba entra na bandeira antes de empurrar e passa logo de nivel
        if (room.canMove(next)) {
            setPosition(next);
            room.triggerInteractions(next);
            return true;
        }
        List<Pushable> chain = new ArrayList<>();
        Point2D cursor = next;
        int consecutiveWords = 0;
        Rock melted = null;
        while (room.canPush(cursor)) {
            Pushable push = room.getPushableObject(cursor);
            //pedra seguida de acido
            if (!chain.isEmpty()) {
                Pushable previous = chain.get(chain.size() - 1);
                // Pedra contra Acido: a pedra e removida e o acido fica parado
                if (previous instanceof Rock && push instanceof Acid) {
                    melted = (Rock) chain.remove(chain.size() - 1);
                    break;
                }
                // Acido contra Pedra: a pedra e removida e o acido ocupa o seu lugar
                if (previous instanceof Acid && push instanceof Rock) {
                    melted = (Rock) push;
                    break;
                }
            }
            // impedir empurrar mais de duas palavras ao mesmo tempo
            if (push instanceof WordObject) {
                consecutiveWords++;
                if (consecutiveWords > 1) {
                    return false;
                }
            } else {
                consecutiveWords = 0;
            }
            chain.add(push);
            cursor = cursor.plus(d.asVector());
        }
        // Pedra contra acido: a pedra e removida e o acido nao se move
        if (melted != null || (!chain.isEmpty() && room.canMove(cursor))) {
            for (int i = 0; i < chain.size(); i++) {
                Pushable obj = chain.get(i);
                obj.setPosition(obj.getPosition().plus(d.asVector()));
                obj.onPushed(i == 0);
            }
            if (melted != null) {
                room.removeObject(melted);
            }
            room.handleHoleInteractions(chain);
            room.handleAcidInteractions(chain);
            if(!isAlive()) return false;
            room.updateRules();
            setPosition(next);
            room.triggerInteractions(next);
            return true;
        }
        return false;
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
