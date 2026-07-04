package by.RIP.entity;

import by.RIP.tryer.GamePanel;

/**
 * The shop keeper. Talking to him opens the shop screen instead of dialogue.
 * Uses the old man sprites as a placeholder until merchant art exists.
 */
public class Npc_Merchant extends Entity {

    public Npc_Merchant(GamePanel gp) {
        super(gp);
        direction = "down";
        speed = 0; // stands at his stall
        getImage();
    }

    public void getImage() {
        left = setUp("/npc/oldman_left_1");
        left1 = setUp("/npc/oldman_left_2");
        stay = setUp("/npc/oldman_right_1");
        right1 = setUp("/npc/oldman_right_1");
        right2 = setUp("/npc/oldman_right_2");
        up1 = setUp("/npc/oldman_up_1");
        up2 = setUp("/npc/oldman_up_1");
        down = setUp("/npc/oldman_down_1");
        down1 = setUp("/npc/oldman_down_2");
    }

    @Override
    public void setAction() {
        // merchant does not wander
    }

    @Override
    public void speak() {
        // face the player like any NPC, then open the shop
        super.facePlayer();
        gp.shop.selection = 0;
        gp.gameState = gp.shopState;
    }
}
