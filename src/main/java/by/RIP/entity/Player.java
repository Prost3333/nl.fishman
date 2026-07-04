package by.RIP.entity;

import by.RIP.fishing.FishingMinigame;
import by.RIP.skill.Buff;
import by.RIP.tryer.GamePanel;
import by.RIP.tryer.KeyHadler;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Player extends Entity {

    KeyHadler keyH;

    public final int screenX;
    public final int screenY;

    public BufferedImage fisher, fisher1, catch1, catch2, tile;

    public Player(GamePanel gp, KeyHadler keyH) {
        super(gp);
        this.keyH = keyH;
        screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
        screenY = gp.screenHeight / 2 - (gp.tileSize / 2);
        setDefaultValues();
        getPlayerImage();
        solidArea = new Rectangle();
        solidArea.x = 122;
        solidArea.y = 156;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 25;
        solidArea.height = 25;
    }

    public void setDefaultValues() {
        // village plaza, between the merchant and the lake
        worldX = gp.tileSize * 24;
        worldY = gp.tileSize * 22;
        speed = 4;
        direction = "stay";

        maxLife = 6;
        life = maxLife;
    }

    public void getPlayerImage() {
        tile = setUp("/player/fisher down333");

        left = setUp("/player/fisher left");
        left1 = setUp("/player/fisher left 1");
        stay = setUp("/player/fisher stay");
        right1 = setUp("/player/fisher right 1");
        right2 = setUp("/player/fisher right 2");
        stayLeft = setUp("/player/fisher stay left");
        up1 = setUp("/player/fisher up1");
        up2 = setUp("/player/fisher up2");
        down = setUp("/player/fisher down");
        down1 = setUp("/player/fisher down1");
        fisher = setUp("/player/fisher prosses");
        fisher1 = setUp("/player/fisher prosses 1");
        catch1 = setUp("/player/fisher catch");
        catch2 = setUp("/player/fisher catch1");
    }

    public void update() {
        boolean moving = keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed;

        if (moving) {
            if (keyH.upPressed) {
                direction = "up";
            } else if (keyH.downPressed) {
                direction = "down";
            } else if (keyH.leftPressed) {
                direction = "left";
            } else {
                direction = "right";
            }

            collisionOn = false;
            gp.collisionChecker.checkTile(this);
            gp.collisionChecker.checkFishAreaTile(this);

            int objIndex = gp.collisionChecker.checkObject(this, true);
            pickUpObject(objIndex);

            int npcIndex = gp.collisionChecker.checkEntity(this, gp.npc);
            interactNPC(npcIndex);

            gp.eHandler.checkEvent();
            gp.keyH.enterPressed = false;

            if (!collisionOn) {
                switch (direction) {
                    case "up" -> worldY -= speed;
                    case "down" -> worldY += speed;
                    case "left" -> worldX -= speed;
                    case "right" -> worldX += speed;
                }
            }

            advanceSpriteAnimation();
        }
    }

    /** Keeps the rod animation moving while the fishing minigame runs. */
    public void updateFishingAnimation() {
        advanceSpriteAnimation();
    }

    private void advanceSpriteAnimation() {
        spriteCounter++;
        if (spriteCounter > 12) {
            spriteNum = (spriteNum == 1) ? 2 : 1;
            spriteCounter = 0;
        }
    }

    public void pickUpObject(int i) {
        if (i != 999) {
            if ("fish_speed".equals(gp.obj[i].name)) {
                gp.buffs.activate(Buff.FISH_FRENZY);
                gp.obj[i] = null;
                gp.playSE(9); // speed.mp3
                gp.ui.showMessage("Fish Frenzy! Bites come twice as fast for a while.");
            }
        }
    }

    public void interactNPC(int i) {
        if (i != 999) {
            if (gp.keyH.enterPressed) {
                gp.npc[i].speak();
            }
        }
    }

    public void draw(Graphics2D g2) {
        BufferedImage image;

        if (gp.gameState == gp.fishingState) {
            image = fishingSprite();
        } else {
            image = walkingSprite();
        }
        g2.drawImage(image, screenX, screenY, null);
    }

    /** Rod-out sprites while waiting, hauling sprites while reeling. */
    private BufferedImage fishingSprite() {
        FishingMinigame.Phase phase = gp.fishing.getPhase();
        boolean hauling = phase == FishingMinigame.Phase.REELING
                || phase == FishingMinigame.Phase.CAUGHT;
        if (hauling) {
            return spriteNum == 1 ? catch1 : catch2;
        }
        return spriteNum == 1 ? fisher : fisher1;
    }

    private BufferedImage walkingSprite() {
        switch (direction) {
            case "up":
                return spriteNum == 1 ? up1 : up2;
            case "down":
                return spriteNum == 1 ? down : down1;
            case "right":
                return spriteNum == 1 ? stay : right2;
            case "left":
                return spriteNum == 1 ? stayLeft : left1;
            default:
                return stay;
        }
    }
}
