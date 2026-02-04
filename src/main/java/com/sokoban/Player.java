package com.sokoban;

public class Player extends GameObject implements Movable {
    private int gridWidth;
    private int gridHeight;

    public Player(Position startPosition, int gridWidth, int gridHeight) {
        super(startPosition);
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
    }

    @Override
    public char getSymbol() {
        return 'P';
    }

    @Override
    public void move(int dx, int dy) {
        int newX = position.getX() + dx;
        int newY = position.getY() + dy;

        if (newX >= 0 && newX < gridWidth && newY >= 0 && newY < gridHeight) {
            position.setX(newX);
            position.setY(newY);
        } else {
            System.out.println("You can't move outside the the boundaries of the map.");
        }
    }

    @Override
    public String getImageName() 
    {
        return "player.png";
    }
}