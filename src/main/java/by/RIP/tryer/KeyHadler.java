package by.RIP.tryer;

import by.RIP.skill.Skill;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHadler implements KeyListener {
    GamePanel gp;
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed;

    public KeyHadler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (gp.gameState == gp.titleState) {
            titleStateKeys(code);
        } else if (gp.gameState == gp.playState) {
            playStateKeys(code);
        } else if (gp.gameState == gp.pauseState) {
            if (code == KeyEvent.VK_P) {
                gp.gameState = gp.playState;
            }
        } else if (gp.gameState == gp.dialogueState) {
            if (code == KeyEvent.VK_ENTER) {
                gp.gameState = gp.playState;
            }
        } else if (gp.gameState == gp.fishingState) {
            fishingStateKeys(code);
        } else if (gp.gameState == gp.inventoryState) {
            if (code == KeyEvent.VK_I || code == KeyEvent.VK_ESCAPE) {
                gp.gameState = gp.playState;
            }
        } else if (gp.gameState == gp.shopState) {
            shopStateKeys(code);
        } else if (gp.gameState == gp.skillState) {
            skillStateKeys(code);
        }
    }

    private void titleStateKeys(int code) {
        if (gp.ui.titleScreenState == 0) {
            if (code == KeyEvent.VK_W) {
                gp.ui.commandNum--;
                if (gp.ui.commandNum < 0) {
                    gp.ui.commandNum = 2;
                }
            }
            if (code == KeyEvent.VK_S) {
                gp.ui.commandNum++;
                if (gp.ui.commandNum > 2) {
                    gp.ui.commandNum = 0;
                }
            }
            if (code == KeyEvent.VK_ENTER) {
                if (gp.ui.commandNum == 0) {
                    gp.gameState = gp.playState;
                }
                if (gp.ui.commandNum == 1) {
                    // LOAD GAME — roadmap: save/load system
                }
                if (gp.ui.commandNum == 2) {
                    System.exit(0);
                }
            }
        }
    }

    private void playStateKeys(int code) {
        if (code == KeyEvent.VK_P) {
            gp.gameState = gp.pauseState;
        }
        if (code == KeyEvent.VK_W) {
            upPressed = true;
        }
        if (code == KeyEvent.VK_A) {
            leftPressed = true;
        }
        if (code == KeyEvent.VK_S) {
            downPressed = true;
        }
        if (code == KeyEvent.VK_D) {
            rightPressed = true;
        }
        if (code == KeyEvent.VK_F) {
            gp.fishing.tryStart();
        }
        if (code == KeyEvent.VK_I) {
            gp.gameState = gp.inventoryState;
        }
        if (code == KeyEvent.VK_K) {
            gp.gameState = gp.skillState;
        }
        if (code == KeyEvent.VK_B) {
            gp.ui.showMessage("Bait: " + gp.inventory.cycleBait().label);
        }
        if (code == KeyEvent.VK_ENTER) {
            enterPressed = true;
        }
    }

    private void fishingStateKeys(int code) {
        if (code == KeyEvent.VK_F || code == KeyEvent.VK_ENTER) {
            gp.fishing.pressAction();
        }
    }

    private void skillStateKeys(int code) {
        int count = Skill.values().length;
        if (code == KeyEvent.VK_W) {
            gp.ui.skillSelection = (gp.ui.skillSelection + count - 1) % count;
        }
        if (code == KeyEvent.VK_S) {
            gp.ui.skillSelection = (gp.ui.skillSelection + 1) % count;
        }
        if (code == KeyEvent.VK_ENTER) {
            gp.skills.upgrade(Skill.values()[gp.ui.skillSelection]);
        }
        if (code == KeyEvent.VK_K || code == KeyEvent.VK_ESCAPE) {
            gp.gameState = gp.playState;
        }
    }

    private void shopStateKeys(int code) {
        if (code == KeyEvent.VK_W) {
            gp.shop.moveSelection(-1);
        }
        if (code == KeyEvent.VK_S) {
            gp.shop.moveSelection(1);
        }
        if (code == KeyEvent.VK_ENTER) {
            gp.shop.confirm();
        }
        if (code == KeyEvent.VK_ESCAPE || code == KeyEvent.VK_E) {
            gp.gameState = gp.playState;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W) {
            upPressed = false;
        }
        if (code == KeyEvent.VK_A) {
            leftPressed = false;
        }
        if (code == KeyEvent.VK_S) {
            downPressed = false;
        }
        if (code == KeyEvent.VK_D) {
            rightPressed = false;
        }
    }
}
