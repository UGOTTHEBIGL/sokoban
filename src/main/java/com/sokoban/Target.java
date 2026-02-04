package com.sokoban;

public class Target extends GameObject {
    public Target(Position position) 
    {
        super(position);
    }

    @Override
    public char getSymbol() 
    {
        return 'T';
    }

    @Override
    public String getImageName() 
    {
        return "target.png";
    }
}