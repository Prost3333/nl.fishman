package by.RIP.tryer;

import by.RIP.achievement.AchievementManager;
import by.RIP.collision.CollisionChecker;
import by.RIP.entity.Entity;
import by.RIP.entity.Player;
import by.RIP.fishing.FishingMinigame;
import by.RIP.game.GameClock;
import by.RIP.game.WeatherSystem;
import by.RIP.object.SuperObject;
import by.RIP.player.Inventory;
import by.RIP.player.PlayerStats;
import by.RIP.quest.QuestManager;
import by.RIP.shop.Shop;
import by.RIP.skill.BuffManager;
import by.RIP.skill.SkillTree;
import by.RIP.sound.RecordPlayer;
import by.RIP.tile.TileManager;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel implements Runnable {
    public final int originalTileSize = 16;
    public final int scale = 3;
    public final int tileSize = originalTileSize * scale;
    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;
    public final int screenWidth = maxScreenCol * tileSize;
    public final int screenHeight = maxScreenRow * tileSize;

    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;
    public final int worldWidth = tileSize * maxWorldCol;
    public final int worldHeight = tileSize * maxWorldRow;

    // game state
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int dialogueState = 3;
    public final int fishingState = 4;
    public final int inventoryState = 5;
    public final int shopState = 6;
    public final int skillState = 7;

    int FPS = 60;

    // engine systems
    public TileManager tileManager = new TileManager(this);
    public KeyHadler keyH = new KeyHadler(this);
    public RecordPlayer recordPlayer = new RecordPlayer();
    public Thread gameThread;
    public CollisionChecker collisionChecker = new CollisionChecker(this);
    public AssertSetter aSetter = new AssertSetter(this);
    public UI ui = new UI(this);
    public EventHandler eHandler = new EventHandler(this);

    // gameplay systems
    public GameClock gameClock = new GameClock();
    public WeatherSystem weatherSystem = new WeatherSystem();
    public PlayerStats stats = new PlayerStats();
    public Inventory inventory = new Inventory();
    public SkillTree skills = new SkillTree(this);
    public BuffManager buffs = new BuffManager();
    public AchievementManager achievements = new AchievementManager(this);
    public QuestManager questManager = new QuestManager(this);
    public Shop shop = new Shop(this);
    public FishingMinigame fishing = new FishingMinigame(this);

    public Player player = new Player(this, keyH);
    public SuperObject[] obj = new SuperObject[10];
    public Entity[] npc = new Entity[10];

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
    }

    public void setupGame() {
        aSetter.setObject();
        aSetter.setNPC();
//        playMusic(0);
        gameState = titleState;
    }

    public void stratGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;
            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    public void update() {
        // world time flows whenever the player is "in" the world
        // (pause, title, inventory and shop freeze it)
        if (gameState == playState || gameState == fishingState || gameState == dialogueState) {
            gameClock.update();
            if (gameClock.minuteTicked()) {
                weatherSystem.minuteTick();
                stats.minuteTick(skills.regenIntervalMinutes());
                buffs.minuteTick();
            }
        }

        if (gameState == playState) {
            player.update();
            for (Entity entity : npc) {
                if (entity != null) {
                    entity.update();
                }
            }
        }
        if (gameState == fishingState) {
            fishing.update();
            player.updateFishingAnimation();
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (gameState == titleState) {
            ui.draw(g2);
        } else {
            tileManager.draw(g2);
            for (SuperObject superObject : obj) {
                if (superObject != null) {
                    superObject.draw(g2, this);
                }
            }
            for (Entity entity : npc) {
                if (entity != null) {
                    entity.draw(g2);
                }
            }
            player.draw(g2);

            drawNightTint(g2);

            ui.draw(g2);
        }

        g2.dispose();
    }

    /** Day/night overlay: darkness follows the in-game clock. */
    private void drawNightTint(Graphics2D g2) {
        int alpha = gameClock.getDarknessAlpha();
        if (alpha > 0) {
            g2.setColor(new Color(10, 10, 40, alpha));
            g2.fillRect(0, 0, screenWidth, screenHeight);
        }
    }

    public void playMusic(int i) {
        recordPlayer.setFile(i);
        recordPlayer.playList(i);
    }

    public void stopMusic() {
        recordPlayer.stop();
    }

    public void playSE(int i) {
        recordPlayer.setFile(i);
        recordPlayer.playList(i);
    }
}
