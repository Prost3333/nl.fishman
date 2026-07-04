package by.RIP.tryer;

import by.RIP.entity.Npc_Merchant;
import by.RIP.entity.Npc_OlDMan;
import by.RIP.object.OBJ_fish_speed;

public class AssertSetter {
    GamePanel gp;

    public AssertSetter(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject() {
        // Fish Frenzy pickup hidden inside the northeast ruins
        gp.obj[0] = new OBJ_fish_speed(gp);
        gp.obj[0].worldX = gp.tileSize * 44;
        gp.obj[0].worldY = gp.tileSize * 4;

        // second one in the eastern woods clearing — a reason to cross the ford
        gp.obj[1] = new OBJ_fish_speed(gp);
        gp.obj[1].worldX = gp.tileSize * 46;
        gp.obj[1].worldY = gp.tileSize * 25;
    }

    public void setNPC() {
        // quest giver, wanders on the path between the village and the lake
        gp.npc[0] = new Npc_OlDMan(gp);
        gp.npc[0].worldX = gp.tileSize * 21;
        gp.npc[0].worldY = gp.tileSize * 20;

        // merchant, stands on the village plaza
        gp.npc[1] = new Npc_Merchant(gp);
        gp.npc[1].worldX = gp.tileSize * 27;
        gp.npc[1].worldY = gp.tileSize * 21;
    }
}
