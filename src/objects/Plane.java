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

    public void ticks(Room r) {
        if (!r.getObjects().contains(this) || !isActive) {
            return;
        }
        ticksSinceStep++;
        if (ticksSinceStep < TICKS_PER_STEP) {
            return;
        }
        ticksSinceStep = 0;
        Point2D p = getPosition();
        setPosition(new Point2D(p.getX() + 1, p.getY()));
        steps++;
        if(steps % 3 == 0){
            Bomb bomb = new Bomb(p);
            r.addObject(bomb);
            // ativa a bomb a cada 3 movimentos
            bomb.onPushed(true);
        }
        if(!r.isWithinBounds(p)) r.removeObject(this);
    }



}
