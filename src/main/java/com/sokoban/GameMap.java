package com.sokoban;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GameMap {
    private int width;
    private int height;

    private List<GameObject> staticObjects = new ArrayList<>();
    private List<GameObject> dynamicObjects = new ArrayList<>();
    private List<GameEventListener> listeners = new ArrayList<>();

    private Player player;
    
    public GameMap(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public void setPlayer(Player player) {
        this.player = player;
        dynamicObjects.add(player);
    }

    public void addDynamicObjects(GameObject object)
    {
        dynamicObjects.add(object);
    }

    public void addStaticObjects(GameObject object)
    {
        staticObjects.add(object);
    }

    public GameObject getObjectAt(int x, int y) {
        for (GameObject obj : dynamicObjects) {
            if (obj.isAt(x, y)) {
                return obj;
            }
        }

        for (GameObject obj : staticObjects) {
            if (obj.isAt(x, y)) {
                return obj;
            }
        }

        return null;
    }

    public void draw() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                GameObject objectExist = getObjectAt(x, y);

                if (objectExist != null) {
                    System.out.print(objectExist.getSymbol() + " ");
                }
                else {
                    System.out.print(". ");
                }
            }
            System.out.println();
        }
    }

    public boolean update() {
        draw();
        return checkWinCondition();
    }

    public boolean checkWinCondition() {
        for (GameObject obj : dynamicObjects) {
            if (obj instanceof Box) {
                boolean onTarget = false;

                for (GameObject obj2 : staticObjects) {
                    if (obj2 instanceof Target) {
                        if (obj.getPosition().getX() == obj2.getPosition().getX() &&obj.getPosition().getY() == obj2.getPosition().getY()) {
                            onTarget = true;
                            break;
                        }
                    }
                }

                if (!onTarget) {
                    return false;
                }
            }
        }
        return true;
    }

    public void movePlayer(int dx, int dy) {
        Position from = new Position(player.getPosition().getX(), player.getPosition().getY());

        int targetX = from.getX() + dx;
        int targetY = from.getY() + dy;

        if (targetX < 0 || targetX >= width || targetY < 0 || targetY >= height) {
            emit(new GameEvent(GameEventType.INVALID_MOVE, from, from, "Outside map"));
            return;
        }

        GameObject destination = getObjectAt(targetX, targetY);

        if (destination == null) {
            player.move(dx, dy);
            emit(new GameEvent(GameEventType.MOVE, from, player.getPosition(), null));
        } else if (destination instanceof Wall)
        {
            emit(new GameEvent(GameEventType.INVALID_MOVE, from, from, "Wall"));
            return;
        } else if (destination instanceof Box) {
            Box box = (Box) destination;

            int pushX = targetX + dx;
            int pushY = targetY + dy;

            if (pushX < 0 || pushX >= width || pushY < 0 || pushY >= height) {
                emit(new GameEvent(GameEventType.INVALID_MOVE, from, from, "Box blocked by map"));
                return;
            }

            GameObject boxDest = getObjectAt(pushX, pushY);

            if (boxDest == null || boxDest instanceof Target) {
                box.move(dx, dy);
                player.move(dx, dy);
                emit(new GameEvent(GameEventType.PUSH, from, player.getPosition(), null));
            } else {
                emit(new GameEvent(GameEventType.INVALID_MOVE, from, from, "Box blocked"));
                return;
            }
        }
        else if (destination instanceof Target) {
            player.move(dx, dy);
            emit(new GameEvent(GameEventType.MOVE, from, player.getPosition(), null));
        }

        if (checkWinCondition()) {
            emit(new GameEvent(GameEventType.WIN, null, null, "Player won"));
        }
        writeToFile("autosave.txt");
    }

    public Player getPlayer()
    {
        return player;
    }

    public void loadFromResource(String resourceName) throws InvalidLevelFormatException {
        InputStream is = GameMap.class.getResourceAsStream(resourceName);
        if (is == null) {
            throw new InvalidLevelFormatException("Resource file '" + resourceName + "' not found in resources folder.");
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String line;
            int y = 0;
            int expectedLength = -1;
            int playerCount = 0;
            Set<Character> allowedChars = Set.of('#','T','B','P',' ');

            while ((line = br.readLine()) != null) {
                if (expectedLength == -1) {
                    expectedLength = line.length();
                } 
                else if (line.length() != expectedLength) {
                    throw new InvalidLevelFormatException("Line " + (y + 1) + " has incorrect length: expected " + expectedLength + ", got " + line.length());
                }

                for (int x = 0; x < line.length(); x++) {
                    char c = line.charAt(x);

                    if (!allowedChars.contains(c)) {
                        throw new InvalidLevelFormatException("Unknown character '" + c + "' at line " + (y + 1) + ", column " + (x + 1));
                    }

                    if (c == 'P') {
                        playerCount++;
                    }

                    createObjectFromChar(c, x, y);
                }
                y++;
            }
            
            if (playerCount != 1) {
                throw new InvalidLevelFormatException("Level must contain exactly one player 'P', found: " + playerCount);
            }

        } 
        catch (IOException e) {
            throw new InvalidLevelFormatException("Error reading level file: " + e.getMessage());
        }
    }

    public void createObjectFromChar(char a, int x, int y) {
        switch (a) {
            case '#':
                addStaticObjects(new Wall(new Position(x, y)));
                break;

            case 'P':
                Player p = new Player(new Position(x, y), width, height);
                setPlayer(p);
                break;

            case 'B':
                addDynamicObjects(new Box(new Position(x, y)));
                break;

            case 'T':
                addStaticObjects(new Target(new Position(x, y)));
                break;

            case ' ':
                break;

            default:
                System.out.println("Warning: unknown char '" + a + "' at (" + x + "," + y + ")");
        }
    }

    public void resetLevel() {
        dynamicObjects.clear();
        staticObjects.clear();

        try {
            loadFromResource("/level1.txt");
            emit(new GameEvent(GameEventType.RESTART, null, null, "Level restarted"));  // ✅ UPDATE
        }
        catch (InvalidLevelFormatException e) {
            System.out.println("Failed to reload level: " + e.getMessage());
        }
    }


    public void writeToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            char [][] grid = new char[height][width];

            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    grid[i][j] = ' ';
                }
            }

            for (GameObject obj: staticObjects) {
                int x = obj.getPosition().getX();
                int y = obj.getPosition().getY();

                if (obj instanceof Wall) {
                    grid[y][x] = '#';
                }
                else if (obj instanceof Target) {
                    grid[y][x] = 'T';
                }
            }

            for (GameObject obj : dynamicObjects) {
                int x = obj.getPosition().getX();
                int y = obj.getPosition().getY();

                if (obj instanceof Box) {
                    if (grid[y][x] == 'T') {
                        grid[y][x] = '*';
                    } else {
                        grid[y][x] = 'B';
                    }
                }

                if (player != null) {
                    int playerX = player.getPosition().getX();
                    int playerY = player.getPosition().getY();

                    if (grid[playerY][playerX] == 'T') {
                        grid[playerY][playerX] = '+';
                    } else {
                        grid[playerY][playerX] = 'P';
                    }
                }
            }

            for (int y = 0; y < height; y++) {
                writer.write(grid[y]);
                writer.newLine();
            }
        }
        catch(IOException e) {
            System.out.println("Autosave failed: " + e.getMessage());
        }
    }

    public static GameMap load(String resourceName) throws InvalidLevelFormatException {
        InputStream is = GameMap.class.getResourceAsStream(resourceName);
        if (is == null) {
            throw new InvalidLevelFormatException("Resource '" + resourceName + "' not found.");
        }

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }
        catch (IOException e) {
            throw new InvalidLevelFormatException("Error reading resource: " + e.getMessage());
        }

        if (lines.isEmpty()) {
            throw new InvalidLevelFormatException("Level file is empty.");
        }

        int height = lines.size();
        int width = lines.get(0).length();

        GameMap map = new GameMap(width, height);

        map.loadFromResource(resourceName);

        return map;
    }

    public int getWidth() 
    {
        return width;
    }

    public int getHeight() 
    {
     return height;
    }

    public GameObject getTopObjectAt(int x, int y) {
        for (GameObject obj : dynamicObjects) {
            if (obj.isAt(x, y)) {
                return obj;
            }
        }

        for (GameObject obj : staticObjects) {
            if (obj.isAt(x, y)) {
                return obj;
            }
        }
        return null;
    }

    public void addListener(GameEventListener l)
    {
        listeners.add(l);
    }

    public void removeListeners(GameEventListener l)
    {
        listeners.remove(l);
    }

    private void emit(GameEvent e) {
        for (GameEventListener l : listeners) {
            l.onEvent(e);
        }
    }
}