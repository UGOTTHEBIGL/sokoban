package com.sokoban;
import java.util.Scanner;

public class Game {
    public static void main(String[] args) {
        System.out.println("Sokobani starts!");

        String levelName = "/level1.txt";
        int width = 7;
        int height = 7;

        GameMap map = new GameMap(width, height);

        try {
            map.loadFromResource("/level1.txt");
        }
        catch (InvalidLevelFormatException e) {
            System.out.println("Failed to load level: " + e.getMessage());
            System.out.println("Exiting game.");
            return;
        }
        
        InputHandler inputHandler = new InputHandler(map, levelName);
        Scanner scanner = new Scanner(System.in);
        boolean playingSokobani = true;

        map.addListener(e -> {
    if (e.getType() == GameEventType.INVALID_MOVE && e.getNote() != null) {
        System.out.println("You bumped into: " + e.getNote());}});
    

        while (inputHandler.isPlaying()) {
            System.out.println("Enter:\n w -> up\n s -> down\n a -> left \n d -> right\n q -> quit");

            int dx = 0;
            int dy = 0;
            boolean quitGame = false;
            String input = scanner.nextLine();
            

            char c = Character.toLowerCase(input.charAt(0));

            switch (c) {
                case 'w' -> inputHandler.fireMoveUp();
                case 'a' -> inputHandler.fireMoveLeft();
                case 's' -> inputHandler.fireMoveDown();
                case 'd' -> inputHandler.fireMoveRight();
                case 'r' -> inputHandler.fireRestart();
                case 'q' -> inputHandler.fireQuit();
                default  -> System.out.println("Invalid input.");
            }


            map.movePlayer(dx, dy);
            if (c == 'q') {}
            else {
                map.draw();
            }

            if (map.checkWinCondition()) {
                inputHandler.fireQuit();
            }
        }
    }
}