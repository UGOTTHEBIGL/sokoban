package com.sokoban;

public class Floor extends GameObject {

    public Floor(Position position) 
    {
        super(position);
    }

    @Override
    public char getSymbol() 
    {
        return ' ';
    }

    @Override
    public String getImageName() 
    {
        return "floor.png";
    }
}
