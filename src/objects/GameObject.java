package objects;

import pt.iscte.poo.gui.ImageTile;
import pt.iscte.poo.utils.Point2D;

public abstract class GameObject implements ImageTile {

    private Point2D position;
    private String imageName;
    private final int layer;

    public GameObject(Point2D position, String imageName, int layer) {
        this.position = position;
        this.imageName = imageName;
        this.layer = layer;
        if (position == null) {
            throw new IllegalArgumentException("Posicao nao pode ser null");
        }
        if (imageName == null || imageName.isBlank()) {
            throw new IllegalArgumentException("Nome da imagem invalido");
        }
    }

    @Override
    public Point2D getPosition() {
        return position;
    }

    public void setPosition(Point2D position) {
        this.position = position;
    }

    @Override
    public String getName() {
        return imageName;
    }

    @Override
    public int getLayer() {
        return layer;
    }

    //talvez pudesse ser uma interface
    public boolean isPassable() {
        return true;
    }

    public void setName(String imageName) {
        this.imageName = imageName;
    }

}