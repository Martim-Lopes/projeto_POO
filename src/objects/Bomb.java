package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

import java.util.List;

public class Bomb extends GameObject implements Pushable {

    private static final int INIT_TICKS = 10;
    private boolean lit = false;
    private int ticksToExplode = INIT_TICKS;

    public Bomb(Point2D position) {
        super(position, "bomb", 20);
    }

    @Override
    public boolean isPassable() {
        return false;
    }

    @Override
    public void onFallInHole(Hole hole, Room room) {
        room.removeObject(this);
    }

    @Override
    public boolean canBePushed(Room room) {
        return true;
    }

    // funcao chamada a cada tick para atulizar a bomba ou para ver se ela esta ativa
    public void ticks(Room r) {
        if (!r.getObjects().contains(this) || !lit){
            return;
        }
        ticksToExplode--;
        switch (ticksToExplode) {
            case (9):
                setName("bomb1");
                break;
            case (7):
                setName("bomb2");
                break;
            case (5):
                setName("bomb3");
                break;
            case (3):
                setName("bomb4");
                break;
            case (1):
                setName("bomb5");
                break;
        }
        if (ticksToExplode <= 0) {
            explode(r);
        }
    }

    //funcao que diz se a bomba foi emupurrada diretamente pelo player
    @Override
    public void onPushed(boolean direct) {
        if (direct && !lit) {
            lit = true;
            ticksToExplode = INIT_TICKS;
        }
    }

    // funcao explodiar a bomba, remover os objetos, matar o baba e colocar wall para cracked wall
    private void explode(Room r) {
        List<Point2D> pontos = this.getPosition().getWideNeighbourhoodPoints();
        r.removeObject(this);
        for (Point2D ponto : pontos) {
            List<GameObject> objs = r.getObject(ponto);
            for (GameObject obj : r.getObject(ponto)) {
                if (obj instanceof Wall) {
                    r.removeObject((GameObject) obj);
                    r.addObject(new CrackedWall(ponto));
                } else if (obj instanceof Baba) {
                    r.killPlayer();
                } else {
                    r.removeObject((GameObject) obj);
                }
            }
        }
        r.updateRules();
    }
}
