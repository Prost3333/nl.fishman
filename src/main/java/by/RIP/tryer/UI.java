package by.RIP.tryer;

import by.RIP.fishing.CaughtFish;
import by.RIP.fishing.FishingMinigame;
import by.RIP.fishing.Rarity;
import by.RIP.object.OBJ_Fish;
import by.RIP.object.OBJ_Heart;
import by.RIP.object.SuperObject;
import by.RIP.shop.Shop;
import by.RIP.skill.Buff;
import by.RIP.skill.Skill;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

public class UI {
    GamePanel gp;

    Graphics2D g2;
    Font maruMonica;
    BufferedImage heart_full, heart_half, heart_empty, fish;

    public boolean messageOn = false;
    public String message = "";
    int messageCounter = 0;
    public String currentDialogue = "";
    public int commandNum = 0;
    public int titleScreenState = 0;
    public int skillSelection = 0;

    /** Frame counter for small UI animations (ripples, blinking "!"). */
    private int animCounter = 0;

    public UI(GamePanel gp) {
        this.gp = gp;

        try {
            InputStream is = getClass().getResourceAsStream("/font/KosugiMaru-Regular.ttf");
            maruMonica = Font.createFont(Font.TRUETYPE_FONT, is);
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
            maruMonica = new Font("SansSerif", Font.PLAIN, 16);
        }

        SuperObject heart = new OBJ_Heart(gp);
        heart_full = heart.image;
        heart_half = heart.image2;
        heart_empty = heart.image3;

        SuperObject fish_obj = new OBJ_Fish(gp);
        fish = fish_obj.image;
    }

    /** Timed popup in the corner — feedback for catches, achievements, purchases. */
    public void showMessage(String text) {
        message = text;
        messageOn = true;
        messageCounter = 0;
    }

    public void draw(Graphics2D g2) {
        this.g2 = g2;
        animCounter++;

        g2.setFont(maruMonica);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);

        switch (gp.gameState) {
            case 0 -> drawTitleScreen(); // titleState
            default -> drawInGame();
        }
    }

    private void drawInGame() {
        drawHud();

        if (gp.gameState == gp.pauseState) {
            drawPauseScreen();
        }
        if (gp.gameState == gp.dialogueState) {
            drawDialogueScreen();
        }
        if (gp.gameState == gp.fishingState) {
            drawFishingOverlay();
        }
        if (gp.gameState == gp.inventoryState) {
            drawInventoryScreen();
        }
        if (gp.gameState == gp.shopState) {
            drawShopScreen();
        }
        if (gp.gameState == gp.skillState) {
            drawSkillScreen();
        }

        drawMessage();
    }

    // ------------------------------- HUD --------------------------------

    private void drawHud() {
        drawPlayerLife();

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 18F));

        // energy bar under the hearts
        int x = gp.tileSize / 2;
        int y = gp.tileSize + gp.tileSize / 2;
        drawBar(x, y, gp.tileSize * 3, 12,
                (double) gp.stats.getEnergy() / gp.stats.getMaxEnergy(),
                new Color(80, 200, 90));
        g2.setColor(Color.WHITE);
        g2.drawString("E", x - 14, y + 11);

        // xp bar
        y += 22;
        drawBar(x, y, gp.tileSize * 3, 12,
                (double) gp.stats.getXp() / gp.stats.xpToNextLevel(),
                new Color(120, 140, 255));
        g2.setColor(Color.WHITE);
        g2.drawString("Lv " + gp.stats.getLevel(), x + gp.tileSize * 3 + 8, y + 11);

        // coins
        y += 30;
        g2.setColor(new Color(255, 215, 0));
        g2.drawString(gp.stats.getMoney() + " c", x, y + 6);

        // active buffs with time left, under the coins
        y += 28;
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14F));
        for (Buff buff : Buff.values()) {
            if (gp.buffs.isActive(buff)) {
                g2.setColor(new Color(140, 230, 255));
                g2.drawString(buff.label + "  " + gp.buffs.minutesLeft(buff) + "m", x, y);
                y += 18;
            }
        }

        // unspent skill points: blinking reminder
        if (gp.stats.getSkillPoints() > 0 && (animCounter / 30) % 2 == 0) {
            g2.setColor(new Color(255, 215, 0));
            g2.drawString("Skill point available! (K)", x, y + 4);
        }

        // clock + weather, top right
        g2.setColor(Color.WHITE);
        String timeText = gp.gameClock.formatted();
        String weatherText = gp.weatherSystem.getCurrent().label
                + "  |  " + gp.gameClock.getTimeOfDay().label;
        g2.drawString(timeText, gp.screenWidth - textWidth(timeText) - 20, 30);
        g2.drawString(weatherText, gp.screenWidth - textWidth(weatherText) - 20, 55);
    }

    private void drawBar(int x, int y, int width, int height, double ratio, Color color) {
        ratio = Math.max(0, Math.min(1, ratio));
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRoundRect(x - 2, y - 2, width + 4, height + 4, 6, 6);
        g2.setColor(color);
        g2.fillRoundRect(x, y, (int) (width * ratio), height, 6, 6);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(x - 2, y - 2, width + 4, height + 4, 6, 6);
    }

    public void drawPlayerLife() {
        int x = gp.tileSize / 2;
        int y = gp.tileSize / 2;
        int i = 0;
        while (i < gp.player.maxLife / 2) {
            g2.drawImage(heart_empty, x, y, null);
            i++;
            x += gp.tileSize;
        }
        x = gp.tileSize / 2;
        i = 0;
        while (i < gp.player.life) {
            g2.drawImage(heart_half, x, y, null);
            i++;
            if (i < gp.player.life) {
                g2.drawImage(heart_full, x, y, null);
            }
            i++;
            x += gp.tileSize;
        }
    }

    private void drawMessage() {
        if (!messageOn) return;
        messageCounter++;
        if (messageCounter > 180) { // ~3 seconds
            messageOn = false;
            return;
        }
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 20F));
        int w = textWidth(message) + 30;
        int x = gp.screenWidth / 2 - w / 2;
        int y = gp.screenHeight - gp.tileSize * 2;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRoundRect(x, y - 24, w, 36, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString(message, x + 15, y);
    }

    // --------------------------- title screen ---------------------------

    public void drawTitleScreen() {
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 96));
        String text = "unknown land";
        int x = getXforCenterText(text);
        int y = gp.tileSize * 3;
        g2.setColor(Color.GRAY);
        g2.drawString(text, x + 5, y + 5);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);

        x = gp.screenWidth / 2 - (gp.tileSize * 2) / 2;
        y += gp.tileSize * 2;
        g2.drawImage(gp.player.tile, x, y, gp.tileSize * 2, gp.tileSize * 2, null);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 40F));
        String[] items = {"NEW GAME", "LOAD GAME", "QUIT"};
        y += gp.tileSize * 3;
        for (int i = 0; i < items.length; i++) {
            y += (i == 0) ? (int) (gp.tileSize * 0.5) : gp.tileSize;
            x = getXforCenterText(items[i]);
            g2.drawString(items[i], x, y);
            if (commandNum == i) {
                g2.drawString(">", x - gp.tileSize, y);
            }
        }
    }

    // ------------------------- fishing overlay --------------------------

    private void drawFishingOverlay() {
        FishingMinigame f = gp.fishing;
        switch (f.getPhase()) {
            case WAITING -> drawWaiting();
            case BITE -> drawBite();
            case REELING -> drawReeling();
            case CAUGHT -> drawCatchResult();
            case ESCAPED -> drawEscaped();
            default -> { }
        }
    }

    private void drawWaiting() {
        // ripple placeholder: expanding circles in front of the player
        // TODO replace with splash particle sprites
        int cx = gp.player.screenX + gp.tileSize * 2;
        int cy = gp.player.screenY + gp.tileSize * 2;
        int r = (animCounter % 60) / 2;
        g2.setColor(new Color(255, 255, 255, 120 - r * 3));
        g2.drawOval(cx - r, cy - r / 2, r * 2, r);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 22F));
        g2.setColor(Color.WHITE);
        String dots = ".".repeat(1 + (animCounter / 30) % 3);
        g2.drawString(gp.fishing.currentBiome().label + " — waiting for a bite" + dots,
                gp.player.screenX, gp.player.screenY - 10);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
        g2.drawString("(F to reel in)", gp.player.screenX, gp.player.screenY + 12);
    }

    private void drawBite() {
        // blinking "!" — the hook moment
        if ((animCounter / 8) % 2 == 0) {
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 64F));
            g2.setColor(new Color(255, 80, 60));
            g2.drawString("!", gp.player.screenX + gp.tileSize, gp.player.screenY - 16);
        }
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 28F));
        g2.setColor(Color.WHITE);
        String text = "PRESS F!";
        g2.drawString(text, getXforCenterText(text), gp.screenHeight - gp.tileSize * 3);
    }

    private void drawReeling() {
        FishingMinigame f = gp.fishing;

        int barX = gp.tileSize * 2;
        int barW = gp.screenWidth - gp.tileSize * 4;
        int barY = gp.screenHeight - gp.tileSize * 3;
        int barH = 28;

        // panel
        drawSubWindow(barX - 20, barY - 70, barW + 40, 130);

        // hooked fish name colored by rarity
        Rarity rarity = f.getHookedRarity();
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 22F));
        g2.setColor(rarity != null ? rarity.color : Color.WHITE);
        g2.drawString(f.getHookedDisplayName() + "  (" + (rarity != null ? rarity.label : "") + ")",
                barX, barY - 40);

        // escape (line tension) bar
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
        drawBar(barX, barY - 28, barW, 8, f.getEscapeRatio(), new Color(255, 120, 60));

        // the reel bar itself
        g2.setColor(new Color(40, 40, 40));
        g2.fillRoundRect(barX, barY, barW, barH, 10, 10);

        // green hit zone
        int zoneX = barX + (int) ((f.getZoneCenter() - f.getZoneWidth() / 2) * barW);
        int zoneW = (int) (f.getZoneWidth() * barW);
        g2.setColor(new Color(70, 200, 90));
        g2.fillRoundRect(zoneX, barY, zoneW, barH, 10, 10);

        // marker
        int markerX = barX + (int) (f.getMarkerPos() * barW);
        g2.setColor(Color.WHITE);
        g2.fillRect(markerX - 3, barY - 6, 6, barH + 12);

        // progress pips
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 18F));
        g2.setColor(Color.WHITE);
        g2.drawString("Hits: " + f.getHits() + "/" + f.getHitsNeeded()
                + "   press F in the green zone!", barX, barY + barH + 24);
    }

    private void drawCatchResult() {
        CaughtFish c = gp.fishing.getResult();
        if (c == null) return;

        int w = gp.tileSize * 8;
        int h = gp.tileSize * 4;
        int x = gp.screenWidth / 2 - w / 2;
        int y = gp.tileSize;
        drawSubWindow(x, y, w, h);

        Rarity r = c.species().rarity();
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 26F));
        g2.setColor(r.color);
        String title = r.label + " catch!";
        g2.drawString(title, x + (w - textWidth(title)) / 2, y + 40);

        g2.drawImage(fish, x + 24, y + 56, null);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
        g2.setColor(Color.WHITE);
        g2.drawString(c.displayName(), x + 24 + gp.tileSize + 12, y + 76);
        g2.drawString(String.format("%.2f kg   ~%d c   +%d xp", c.weight(), c.price(), c.xp()),
                x + 24 + gp.tileSize + 12, y + 104);

        if (gp.fishing.isLeveledUp()) {
            g2.setColor(new Color(255, 215, 0));
            g2.drawString("LEVEL UP!  Now level " + gp.stats.getLevel(), x + 24, y + h - 36);
        }
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("Press F to continue", x + 24, y + h - 14);
    }

    private void drawEscaped() {
        int w = gp.tileSize * 8;
        int h = gp.tileSize * 2;
        int x = gp.screenWidth / 2 - w / 2;
        int y = gp.tileSize;
        drawSubWindow(x, y, w, h);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
        g2.setColor(Color.WHITE);
        g2.drawString(gp.fishing.getEscapeMessage(), x + 24, y + 44);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("Press F to continue", x + 24, y + h - 14);
    }

    // ------------------------- inventory screen --------------------------

    private void drawInventoryScreen() {
        int x = gp.tileSize;
        int y = gp.tileSize / 2;
        int w = gp.screenWidth - gp.tileSize * 2;
        int h = gp.screenHeight - gp.tileSize;
        drawSubWindow(x, y, w, h);

        int tx = x + 24;
        int ty = y + 36;

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
        g2.drawString("Inventory", tx, ty);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
        ty += 30;
        g2.drawString("Rod: " + gp.inventory.getEquippedRod().label
                + "    Bait: " + gp.inventory.getActiveBait().label
                + " (" + gp.inventory.baitCount(gp.inventory.getActiveBait()) + ")"
                + "    [B cycles bait]", tx, ty);
        ty += 24;
        g2.drawString("Quest — " + gp.questManager.statusLine(), tx, ty);
        ty += 24;
        g2.drawString("Caught total: " + gp.stats.getTotalCaught()
                + "    Achievements: " + gp.achievements.unlockedCount(), tx, ty);

        ty += 30;
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 18F));
        List<CaughtFish> fishList = gp.inventory.getFish();
        int worth = (int) Math.round(gp.inventory.totalFishValue() * gp.skills.sellMult());
        g2.drawString("Fish  " + fishList.size() + "/" + gp.inventory.capacity()
                + "   (worth " + worth + " c)", tx, ty);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 15F));
        ty += 22;
        int col2 = tx + (w - 48) / 2;
        int rowY = ty;
        for (int i = 0; i < fishList.size(); i++) {
            CaughtFish c = fishList.get(i);
            int drawX = (i < 10) ? tx : col2;
            if (i == 10) rowY = ty;
            g2.setColor(c.species().rarity().color);
            g2.drawString(String.format("%s  %.2fkg  %dc", c.displayName(), c.weight(), c.price()),
                    drawX, rowY);
            rowY += 20;
        }
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
        g2.drawString("I / Esc — close, K — skills. Sell fish at the merchant.", tx, y + h - 16);
        g2.setColor(Color.WHITE);
    }

    // ---------------------------- skill screen ---------------------------

    private void drawSkillScreen() {
        int x = gp.tileSize;
        int y = gp.tileSize / 2;
        int w = gp.screenWidth - gp.tileSize * 2;
        int h = gp.screenHeight - gp.tileSize;
        drawSubWindow(x, y, w, h);

        int tx = x + 24;
        int ty = y + 36;

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
        g2.drawString("Skills", tx, ty);
        String points = "Points: " + gp.stats.getSkillPoints();
        g2.setColor(gp.stats.getSkillPoints() > 0 ? new Color(255, 215, 0) : Color.LIGHT_GRAY);
        g2.drawString(points, x + w - textWidth(points) - 24, ty);
        g2.setColor(Color.WHITE);

        Skill[] all = Skill.values();
        Skill.Branch lastBranch = null;
        for (int i = 0; i < all.length; i++) {
            Skill s = all[i];
            if (s.branch != lastBranch) {
                lastBranch = s.branch;
                ty += 26;
                g2.setFont(g2.getFont().deriveFont(Font.BOLD, 18F));
                g2.setColor(new Color(255, 200, 120));
                g2.drawString(s.branch.label, tx, ty);
                ty += 22;
            }

            int lvl = gp.skills.levelOf(s);
            boolean maxed = lvl >= Skill.MAX_LEVEL;
            g2.setFont(g2.getFont().deriveFont(maxed ? Font.BOLD : Font.PLAIN, 16F));
            g2.setColor(maxed ? new Color(255, 215, 0) : Color.WHITE);
            if (skillSelection == i) {
                g2.drawString(">", tx - 2, ty);
            }
            g2.drawString(s.label, tx + 16, ty);
            String pips = "[" + "#".repeat(lvl) + "-".repeat(Skill.MAX_LEVEL - lvl) + "]";
            g2.drawString(pips + (maxed ? "  MAX" : ""), tx + 190, ty);
            ty += 20;
        }

        // description of the highlighted skill + controls
        Skill selected = all[skillSelection];
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 15F));
        g2.setColor(new Color(180, 220, 255));
        g2.drawString(selected.description, tx, y + h - 42);
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
        g2.drawString("W/S — select, Enter — spend point, K/Esc — close", tx, y + h - 16);
        g2.setColor(Color.WHITE);
    }

    // ---------------------------- shop screen ----------------------------

    private void drawShopScreen() {
        int x = gp.tileSize;
        int y = gp.tileSize / 2;
        int w = gp.screenWidth - gp.tileSize * 2;
        int h = gp.screenHeight - gp.tileSize;
        drawSubWindow(x, y, w, h);

        int tx = x + 24;
        int ty = y + 36;
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 24F));
        g2.drawString("Merchant", tx, ty);
        String coins = gp.stats.getMoney() + " c";
        g2.drawString(coins, x + w - textWidth(coins) - 24, ty);

        ty += 34;
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 17F));
        List<Shop.Row> rows = gp.shop.buildRows();
        for (int i = 0; i < rows.size(); i++) {
            Shop.Row row = rows.get(i);
            g2.setColor(row.enabled() ? Color.WHITE : Color.GRAY);
            if (gp.shop.selection == i) {
                g2.drawString(">", tx - 16, ty);
            }
            g2.drawString(row.label(), tx, ty);
            g2.drawString(row.priceLabel(), x + w - textWidth(row.priceLabel()) - 24, ty);
            ty += 26;
        }
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
        g2.drawString("W/S — select, Enter — buy/sell, Esc — leave", tx, y + h - 16);
        g2.setColor(Color.WHITE);
    }

    // ----------------------------- generic -------------------------------

    public void drawDialogueScreen() {
        int x = gp.tileSize * 2;
        int y = gp.tileSize / 2;
        int width = gp.screenWidth - (gp.tileSize * 4);
        int height = gp.tileSize * 4;
        drawSubWindow(x, y, width, height);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16));
        x += gp.tileSize;
        y += gp.tileSize;
        for (String line : currentDialogue.split("\n")) {
            g2.drawString(line, x, y);
            y += 40;
        }
    }

    public void drawSubWindow(int x, int y, int width, int height) {
        Color c = new Color(0, 0, 0, 200);
        g2.setColor(c);
        g2.fillRoundRect(x, y, width, height, 35, 35);

        c = new Color(255, 255, 255);
        g2.setStroke(new BasicStroke(5));
        g2.setColor(c);
        g2.drawRoundRect(x + 5, y + 5, width - 10, height - 10, 25, 25);
    }

    public void drawPauseScreen() {
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 80F));
        String text = "PAUSED";
        int x = getXforCenterText(text);
        int y = gp.screenHeight / 2;
        g2.drawString(text, x, y);
    }

    public int getXforCenterText(String text) {
        return gp.screenWidth / 2 - textWidth(text) / 2;
    }

    private int textWidth(String text) {
        return (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
    }
}
