package by.RIP;

import by.RIP.tryer.GamePanel;

import javax.swing.*;

/** Game entry point. (NPC.main is kept as a legacy alias of this.) */
public class Main {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);
        window.setTitle("Unknown Land — Fishing");

        GamePanel gamePanel = new GamePanel();
        window.add(gamePanel);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);

        gamePanel.setupGame();
        gamePanel.stratGameThread();
    }
}
