package com.sokoban;

public class InputHandler {
    private GameMap map;
    private boolean playing;
    private String levelName;

    public InputHandler(GameMap map, String levelName) {
        this.map = map;
        this.playing = true;
        this.levelName = levelName;
    }

    public void fireMoveUp() 
    {
        map.movePlayer(0, -1);
    }

    public void fireMoveDown() 
    {
        map.movePlayer(0, 1);
    }

    public void fireMoveLeft() 
    {
        map.movePlayer(-1, 0);
    }

    public void fireMoveRight() 
    {
        map.movePlayer(1, 0);
    }

    public void fireRestart() 
    {
        map.resetLevel();
    }

    public void fireQuit() {
        if (map.checkWinCondition() == true) {
            System.out.println("You have placed box on a target. YOU WIN!");
        }
        System.out.println("Thank you for playing!");
        this.playing = false;
    }

    public boolean isPlaying() 
    {
        return playing;
    }
}