package pt.iscte.poo.game;

import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import objects.*;
import pt.iscte.poo.utils.Direction;
import pt.iscte.poo.utils.Point2D;

public class Room {

    private final List<GameObject> objects;
    private String roomName;
    private Baba player;
    private int cols;
    private int rows;
    private boolean win = false;
    private boolean guiNeedsUpdate = false;
    private final Rules rules = new Rules();

    public Room() {
        objects = new ArrayList<>();
    }

    private void setName(String name) {
        roomName = name;
    }

    public String getName() {
        return roomName;
    }

    public void addObject(GameObject obj) {
        objects.add(obj);
        guiNeedsUpdate = true;
    }

    public void removeObject(GameObject obj) {
        objects.remove(obj);
        guiNeedsUpdate = true;
    }

    // Funcao para se ver e preciso atualizar o mapa. Assim nao precisamos de estar sempre a atualizar a mapa
    public boolean needsGuiUpdate() {
        return guiNeedsUpdate;
    }

    public void clearGuiUpdate() {
        guiNeedsUpdate = false;
    }

    public List<GameObject> getObjects() {
        return new ArrayList<>(objects);
    }

    public static Room readRoom(File f) {
        if (f == null || !f.exists()) {
            throw new IllegalArgumentException("Ficheiro do nivel nao encontrado: " + f);
        }
        Room r = new Room();
        r.setName(f.getName());
        try(Scanner sc = new Scanner(f)) {
            if (!sc.hasNextLine()) {
                throw new IllegalArgumentException("Ficheiro do nivel vazio: " + f.getName());
            }
            String[] s = sc.nextLine().split(",");
            if (s.length != 2) {
                throw new IllegalArgumentException("Dimensoes invalidas em: " + f.getName());
            }
            try {
                r.cols = Integer.parseInt(s[0].trim());
                r.rows = Integer.parseInt(s[1].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Dimensoes nao numericas em: " + f.getName(), e);
            }
            if (r.cols <= 0 || r.rows <= 0) {
                throw new IllegalArgumentException("Dimensoes tem de ser positivas em: " + f.getName());
            }

            for (int i = 0; i < r.cols; i++) {
                for (int j = 0; j < r.rows; j++) {
                    GameObject dirt = new Dirt(new Point2D(i, j));
                    r.addObject(dirt);
                }
            }
            int j = 0;
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.isBlank()) {
                    break;
                }
                if (line.length() != r.cols) {
                    throw new IllegalArgumentException("Linha " + j + " com largura invalida em: " + f.getName());
                }
                for (int i = 0; i < line.length(); i++) {
                    char c = line.charAt(i);
                    MapElements elements = MapElements.fromChar(c);
                    if (elements != null) {
                        r.addObject(elements.create(new Point2D(i, j)));
                    }
                }
                j++;
            }
            if (j != r.rows) {
                throw new IllegalArgumentException("Numero de linhas invalido em: " + f.getName());
            }
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                GameObject obj = RoomObjects.createFromLine(line);
                // excessao se o objeto esta dentro do mapa
                if (!r.isWithinBounds(obj.getPosition())) {
                    throw new IllegalArgumentException("Objeto fora do mapa: " + line);
                }
                r.addObject(obj);
                if (obj instanceof Baba) {
                    if (r.player != null) {
                        throw new IllegalArgumentException("So pode haver um baba: " + line);
                    }
                    r.player = (Baba) obj;
                }
            }
            if (r.player == null) {
                throw new IllegalStateException("Nivel sem jogador: " + f.getName());
            }
            r.updateRules();
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("Erro ao ler o quarto: " + f.getName(), e);
        }
        return r;
    }

    public Baba getPlayer() {
        return player;
    }

    public List<GameObject> getObject(Point2D position) {
        List<GameObject> get = new ArrayList<>();
        for (GameObject obj : new ArrayList<>(objects)) {
            if (obj.getPosition().equals(position) && !(obj instanceof Dirt)) {
                get.add(obj);
            }
        }
        return get;
    }

    // verifica se esta dentro do mapa e se o objeto e passavel
    public boolean canMove(Point2D position) {
        if (!isWithinBounds(position)) {
            return false;
        }
        for (GameObject obj : getObject(position)) {
            if (!obj.isPassable()) {
                return false;
            }
        }
        return true;
    }

    // ve se o fantasma pode passar
    public boolean canGhostPass(Point2D position) {
        if (!isWithinBounds(position)) {
            return false;
        }
        for (GameObject obj : getObject(position)) {
            if (obj instanceof Box && !obj.isPassable() && !((Box) obj).canBePushed(this)) {
                return false;
            }
        }
        return true;
    }

    // trata das interacoes do fantas. matar o player e matar o ghost se ele entrar num buraco
    public void handleGhostInteractions(Ghost ghost) {
        for (GameObject obj : getObject(ghost.getPosition())) {
            if (obj instanceof Hole) {
                removeObject(ghost);
                return;
            }
            if (obj instanceof Baba || obj instanceof Flag) {
                killPlayer();
                return;
            }
        }
    }

    // movimenta o fantasma
    public void moveGhosts(Direction playerDir) {
        for (GameObject obj : new ArrayList<>(objects)) {
            if (obj instanceof Ghost) {
                ((Ghost) obj).move(playerDir, this);
            }
        }
    }

    // verifica se esta dentro do mapa
    public boolean isWithinBounds(Point2D p) {
        return p.getX() >= 0 && p.getX() < cols && p.getY() >= 0 && p.getY() < rows;
    }

    // retorna objetos que se podem empurrar
    public Pushable getPushableObject(Point2D position) {
        for (GameObject obj : getObject(position)) {
            if (obj instanceof Pushable) {
                if (((Pushable) obj).canBePushed(this)) {
                    return (Pushable) obj;
                }
            }
        }
        return null;
    }

    // verifica se podemos empurrar o objeto
    public boolean canPush(Point2D position) {
        return getPushableObject(position) != null;
    }

    // da a vitoria ao player
    public void setWin(boolean win) {
        this.win = win;
    }

    // ve se este mapa foi vencido
    public boolean isWin() {
        if (player == null || !player.isAlive()) {
            return false;
        }
        return win;
    }

    // mata o player
    public void killPlayer() {
        if (player != null) {
            player.kill();
            removeObject(player);
        }
    }

    // faz acontecer as interacoes dos objetos
    public void triggerInteractions(Point2D position) {
        for (GameObject obj : getObject(position)) {
            if (obj instanceof Interactive) {
                ((Interactive) obj).onPlayerEnter(this);
            }
        }
    }

    // trata dos acontecimentos do buraco
    public void handleHoleInteractions(List<Pushable> pushedObjs) {
        for (Pushable pushed : pushedObjs) {
            for (GameObject atPos : getObject(pushed.getPosition())) {
                if (atPos instanceof Hole) {
                    (pushed).onFallInHole((Hole) atPos, this);
                    break;
                }
            }
        }
    }

    // trata dos acontecimentos do fantasma
    public void handleAcidInteractions(List <Pushable> pushedObjs) {
        for(Pushable p : pushedObjs) {
            if(!(p instanceof Acid)){
                continue;
            }
            Acid a = (Acid) p;
            if(a.wasDirectPush()) {
                killPlayer();
                return;
            }
            for(GameObject o : getObject(a.getPosition())) {
                if(o instanceof Rock) {
                    removeObject(o);
                }
            }
        }
    }


    // funcao para o aviao comecar a andar
    public void activatePlane(){
        for (GameObject obj : new ArrayList<>(objects)){
            if(obj instanceof Plane){
                ((Plane) obj).setActive();
            }
        }
    }

    // Parte das palavras

    public WordObject getWordAt(Point2D position) {
        for (GameObject obj : getObject(position)) {
            if (obj instanceof WordObject) {
                return (WordObject) obj;
            }
        }
        return null;
    }

    // da update usando a class rules e depois percorre a lista das rules
    public void updateRules() {
        rules.update(this);
        applyRuleToBoxes();
    }

    // A funcao apply fica no room para ser mais facil atualizar as propriedades dos objetos
    private void applyRuleToBoxes() {
        for (GameObject obj : new ArrayList<>(objects)) {
            if (obj instanceof Box box) {
                box.setPassable(true);
                box.setPushable(false);
                box.setWin(false);
                if (rules.isActive(WordType.STOP)) {
                    box.setPassable(false);
                }
                if (rules.isActive(WordType.MOVE)) {
                    box.setPassable(false);
                    box.setPushable(true);
                }
                if (rules.isActive(WordType.WIN)) {
                    box.setWin(true);
                }
            }
        }
    }

    // verifica se ha contradicoes
    public boolean hasContradiction() {
        return rules.hasContradiction();
    }


    //funcoes para a bomba e para o monstro
    // a cada tick o monstro mexe se e verifca se a bomba foi ativada

    public void onTick() {
        for (GameObject obj : new ArrayList<>(objects)) {
            if (obj instanceof Bomb) {
                ((Bomb) obj).ticks(this);
            } else if (obj instanceof Monster) {
                ((Monster) obj).ticks(this);
            } else if (obj instanceof Plane) {
                ((Plane) obj).ticks(this);
            }
        }
    }
}