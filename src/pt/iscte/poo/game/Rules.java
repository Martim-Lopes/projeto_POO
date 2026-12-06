package pt.iscte.poo.game;

import objects.GameObject;
import objects.WordObject;
import objects.WordType;
import pt.iscte.poo.utils.Point2D;

import java.util.ArrayList;
import java.util.List;

// Classe para leitura das palavras. Evita estar a encher o room de codigo
// sugestão de AI. Originalmente todas as funções estavam no room
// como não existia List<WordType> era mais complicado implementar o reinicio do nivel ao haver contradicoes

public class Rules {

    private List<WordType> list;

    public Rules() {
        this.list = new ArrayList<>();
    }

    public void update(Room room) {
        list.clear();
        for (GameObject obj : room.getObjects()) {
            //procuramos o IS e vemos em cima e baixo e a esquerda e a direita
            if (obj instanceof WordObject && ((WordObject) obj).getWordType() == WordType.IS) {
                Point2D p = obj.getPosition();
                // vertificar na horinzontal. Atras tem que ter box e a frente uma propriedade
                checkSentence(room, new Point2D(p.getX() - 1, p.getY()), new Point2D(p.getX() + 1, p.getY()));
                // verificar na vertical.
                checkSentence(room, new Point2D(p.getX(), p.getY() - 1), new Point2D(p.getX(), p.getY() + 1));
            }
        }
    }

    private void checkSentence(Room room, Point2D before, Point2D after) {
        WordObject first = room.getWordAt(before);
        WordObject last = room.getWordAt(after);
        if (first != null && last != null && first.getWordType() == WordType.BOX && last.getWordType().isProperty() && !list.contains(last.getWordType())) {
            list.add(last.getWordType());
        }
    }

    // verificar se uma X propriedade esta ativa
    public boolean isActive(WordType type) {
        return list.contains(type);
    }

    // ver se tem alguma contradicao. Por exemplo a caixa ser move e stop
    // se houver mais opções de contradição e so adicionar aqui
    // acho que podiamos so colocar se a lista tiver mais de 3 palavras
    public boolean hasContradiction() {
        return (isActive(WordType.STOP) && isActive(WordType.MOVE))
                || (isActive(WordType.MOVE) && isActive(WordType.WIN))
                || (isActive(WordType.STOP) && isActive(WordType.WIN));
    }
}
