package com.sokoban;

public class GameEvent {
    private final GameEventType type;
    private final Position from;
    private final Position to;
    private final String note;

    public GameEvent(GameEventType type, Position from, Position to, String note) {
        this.type = type;
        this.from = from;
        this.to = to;
        this.note = note;
    }

    public GameEventType getType()
    {
        return type;
    }

    public Position getFrom()
    {
        return from;
    }

    public Position getTo()
    {
        return to;
    }

    public String getNote()
    {
        return note;
    }
}