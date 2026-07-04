package by.RIP.object;

import by.RIP.tryer.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.IOException;
import java.util.Objects;

public class OBJ_Fish extends SuperObject {
    GamePanel gp;

    public OBJ_Fish(GamePanel gp) {
        this.gp = gp;
        name = "Fish";
        try {
            image = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream("/fish/beloglazka.png")));
            image = utilityTool.scaleImage(image, gp.tileSize, gp.tileSize);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}

