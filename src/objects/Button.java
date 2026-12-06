package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Point2D;

public class Button extends GameObject implements Interactive{


    public Button(Point2D position) {
        super(position, "button", 15);
    }

    @Override
    public void onPlayerEnter(Room room) {
        room.activatePlane();
    }
}
