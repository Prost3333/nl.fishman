package by.RIP.tryer;

import java.awt.*;

public class EventHandler {
    GamePanel gp;
    EventRect eventRect[][];
    int previousEventX, previousEventY;
    boolean canTouchEvent = true;

    public EventHandler(GamePanel gp) {
        this.gp = gp;
        eventRect = new EventRect[gp.maxWorldCol][gp.maxWorldRow];
        int col = 0;
        int row = 0;
        while (col < gp.maxWorldCol && row < gp.maxWorldRow) {
            eventRect[col][row] = new EventRect();
            eventRect[col][row].x = 23;
            eventRect[col][row].y = 23;
            eventRect[col][row].width = 2;
            eventRect[col][row].height = 2;
            eventRect[col][row].eventRectDefaultX = eventRect[col][row].x;
            eventRect[col][row].eventRectDefaultY = eventRect[col][row].y;
            col++;
            if (col == gp.maxWorldCol) {
                col = 0;
                row++;

            }
        }
    }

    public void checkEvent() {
//        check if the player character is more than 1 tile away from last event


        int xDistance = Math.abs(gp.player.worldX - previousEventX);
        int yDistanc = Math.abs(gp.player.worldY - previousEventY);
        int distance = Math.max(xDistance, yDistanc);
        if (distance > gp.tileSize) {
            canTouchEvent = true;
        }
        if (canTouchEvent) {
            // ruins: hidden trap pit on the floor
            if (hit(43, 7, "any")) {
                damagePit(gp.dialogueState);
            }
            // ruins: ancient spring, face it and press Enter to drink
            if (hit(45, 6, "up")) {
                healing(gp.dialogueState);
            }
            // secret grove pad -> island in the sea
            if (hit(8, 7, "any")) {
                teleport(24, 43, "A hidden current sweeps you\naway to the island!");
            }
            // island pad -> back to the south shore
            if (hit(22, 43, "any")) {
                teleport(26, 37, "The current carries you\nback to the shore.");
            }
        }


    }

    public boolean hit(int col, int row, String reqDirection) {
        boolean hit = false;

        gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
        gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;
        eventRect[col][row].x = col * gp.tileSize + eventRect[col][row].x;
        eventRect[col][row].y = row * gp.tileSize + eventRect[col][row].y;

        if (gp.player.solidArea.intersects(eventRect[col][row]) && !eventRect[col][row].eventDone) {
            if (gp.player.direction.equals(reqDirection) || reqDirection.equals("any")) {
                hit = true;


                previousEventX = gp.player.worldX;
                previousEventY = gp.player.worldY;
            }
        }

        gp.player.solidArea.x = gp.player.solidAreaDefaultX;
        gp.player.solidArea.y = gp.player.solidAreaDefaultY;
        eventRect[col][row].x = eventRect[col][row].eventRectDefaultX;
        eventRect[col][row].y = eventRect[col][row].eventRectDefaultY;

        return hit;
    }

    public void damagePit(int gameState) {
        gp.gameState = gameState;
        gp.ui.currentDialogue = "You fall into an old trap pit!";
        gp.player.life -= 1;
        canTouchEvent = false;
    }

    public void teleport(int destCol, int destRow, String message) {
        gp.gameState = gp.dialogueState;
        gp.ui.currentDialogue = message;
        gp.player.worldX = gp.tileSize * destCol;
        gp.player.worldY = gp.tileSize * destRow;
    }

    public void healing(int gameState) {
        if (gp.keyH.enterPressed) {
            gp.gameState = gameState;
            gp.ui.currentDialogue = "You drink from the ancient spring.\nYour life has been restored.";
            gp.player.life = gp.player.maxLife;
        }
    }
}
