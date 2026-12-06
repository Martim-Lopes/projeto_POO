package objects;

import pt.iscte.poo.game.Room;

public interface Interactive {
    // funcao que diz o que acontece ao player ao entrar no objeto
    void onPlayerEnter(Room room);
}