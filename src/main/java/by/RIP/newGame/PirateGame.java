package by.RIP.newGame;

import com.jme3.app.SimpleApplication;
import com.jme3.input.KeyInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;

public class PirateGame extends SimpleApplication {
    private Geometry pirateShip;

    public static void main(String[] args) {
        PirateGame app = new PirateGame();
        app.start();
    }

    @Override
    public void simpleInitApp() {
        // Create the pirate ship
        Box box = new Box(2, 1, 5);
        pirateShip = new Geometry("Pirate Ship", box);
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", ColorRGBA.Brown);
        pirateShip.setMaterial(mat);
        rootNode.attachChild(pirateShip);

        
        inputManager.addMapping("MoveLeft", new KeyTrigger(KeyInput.KEY_A));
        inputManager.addMapping("MoveRight", new KeyTrigger(KeyInput.KEY_D));
        inputManager.addMapping("MoveForward", new KeyTrigger(KeyInput.KEY_W));
        inputManager.addMapping("MoveBackward", new KeyTrigger(KeyInput.KEY_S));

        inputManager.addListener(actionListener, "MoveLeft", "MoveRight", "MoveForward", "MoveBackward");
    }

    private final ActionListener actionListener = new ActionListener() {
        @Override
        public void onAction(String name, boolean isPressed, float tpf) {
            if (isPressed) {
                Vector3f position = pirateShip.getLocalTranslation();
                switch (name) {
                    case "MoveLeft":
                        pirateShip.setLocalTranslation(position.add(-1, 0, 0));
                        break;
                    case "MoveRight":
                        pirateShip.setLocalTranslation(position.add(1, 0, 0));
                        break;
                    case "MoveForward":
                        pirateShip.setLocalTranslation(position.add(0, 0, -1));
                        break;
                    case "MoveBackward":
                        pirateShip.setLocalTranslation(position.add(0, 0, 1));
                        break;
                }
            }
        }
    };
}

