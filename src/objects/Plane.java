package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Plane extends GameObject{

    private boolean isActive = false;
    private int ticksSinceStep = 0;
    private static final int TICKS_PER_STEP = 1;
    private int steps;

    public Plane(Point2D position) {
        super(position, "plane", 30);
    }

    public void setActive(){
        isActive = true;
    }

    // move o aviao e manda as bombas
    public void ticks(Room r) {
        if (r == null || !isActive || !r.getObjects().contains(this)) {
            return;
        }
        ticksSinceStep++;
        if (ticksSinceStep < TICKS_PER_STEP) {
            return;
        }
        ticksSinceStep = 0;
        Point2D current = getPosition();
        Point2D next = new Point2D(current.getX() + 1, current.getY());
        if (!r.isWithinBounds(next)) {
            r.removeObject(this);
            return;
        }

        setPosition(next);
        steps++;
        // ativa a bomba a cada tres movimentos
        if (steps % 3 == 0) {
            Bomb bomb = new Bomb(current);
            r.addObject(bomb);
            bomb.onPushed(true);
        }
    }
}
