package pepse;

import danogl.GameObject;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;

import java.awt.*;


/**
 * The energy indicator of the game.
 */
public class EnergyIndicator extends GameObject {
    private final TextRenderable numericRend;
    private final static String PERCENT = "%";
    private final static int GREAT_ERG = 80;
    private static final int GOOD_ERG = 50;
    private static final Color GREEN_COLOR = new Color(0, 166, 59);


    /**
     * constructor for the energy indicator.
     * @param topLeftCorner the top left corner of the energy indicator.
     * @param dimensions the dimensions of the energy indicator.
     * @param textRenderable The text renderable.
     */
    public EnergyIndicator(Vector2 topLeftCorner, Vector2 dimensions, TextRenderable textRenderable) {
        super(topLeftCorner, dimensions, textRenderable);
        this.numericRend = textRenderable;
    }

    /**
     * this function need to get number as string and update numeric rend with this number
     * @param energy the energy to update the numeric rend with.
     */
    public void updateEnergy(String energy) {
        numericRend.setString(energy+PERCENT);
        setColorNumeric(energy);
    }

    /**
     * Sets the energy updater callback.
     * @param energy the string of the energy in the game.
     */
    private void setColorNumeric(String energy){
        if(Integer.parseInt(energy) > GREAT_ERG){
            numericRend.setColor(GREEN_COLOR);
        } else if(Integer.parseInt(energy) > GOOD_ERG && Integer.parseInt(energy) < GREAT_ERG){
            numericRend.setColor(Color.YELLOW);
        } else {
            numericRend.setColor(Color.RED);
        }
    }
}
