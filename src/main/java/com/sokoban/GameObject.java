package com.sokoban;

import javafx.scene.image.ImageView;

public abstract class GameObject {
    protected Position position;

    public GameObject(Position position)
    {
        this.position = position;
    }

    public Position getPosition()
    {
        return position;
    }

    public abstract char getSymbol();

    public boolean isAt(int x, int y)
    {
        return position.getX() == x && position.getY() == y;
    }

    public abstract String getImageName();

    public ImageView getImageView() {
        ImageView view = new ImageView(ImageLoader.load(getImageName()));
        view.setFitWidth(64);
        view.setFitHeight(64);
        return view;
    }
}