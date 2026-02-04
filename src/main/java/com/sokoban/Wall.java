package com.sokoban;

public class Wall extends GameObject {
    public Wall(Position position) 
    {
        super(position);
    }

    @Override
    public char getSymbol() 
    {
        return '#';
    }

    @Override
    public String getImageName() 
    {
        return "wall.png";
    }
}