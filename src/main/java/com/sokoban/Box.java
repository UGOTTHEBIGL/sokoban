package com.sokoban;

public class Box extends GameObject implements Movable {
    public Box(Position position) 
    {
        super(position);
    }

    @Override
    public char getSymbol() 
    {
        return 'B';
    }

    @Override
    public void move(int dx, int dy) {
        position.setX(position.getX() + dx);
        position.setY(position.getY() + dy);
    }

    @Override
    public String getImageName() 
    {
        return "box.png";
    }
}