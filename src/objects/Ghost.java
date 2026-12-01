package objects;

import pt.iscte.poo.game.Room;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Ghost extends GameObject implements Interactive {

    private String direction;

    public Ghost(Point2D position, String direction) {
        super(position, "ghost-" + direction, 25);
        this.direction = direction;
    }

    @Override
    public String getName() {
        return "ghost-" + direction;
    }

    @Override
    public void onPlayerEnter(Room room) {
        room.killPlayer();
    }


    //Passa através de paredes. Não passa pela caixa se a frase “Box is Stop” estiver formada.
    // Empurra em segurança (i.e., não ativa a bomba nem morre se empurrar o ácido) todos os objetos empurráveis.
    // Move-se apenas quando  o jogador se move, e sempre na direção oposta à do jogador.
    // Não se consegue movimentar para lá dos limites da grelha de jogo. Desaparece com a explosão e se cair no buraco.
    // Mata o jogador se interagir com ele, ou com a bandeira. Objetos empurrados pelo jogador passam através do fantasma.
    public boolean move(Direction dir, Room room) {
        Direction d = dir.opposite();
        direction = letterFor(d);
        Point2D next = getPosition().plus(d.asVector());

        //finalizar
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
