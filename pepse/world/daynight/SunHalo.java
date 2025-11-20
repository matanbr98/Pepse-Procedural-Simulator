package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Represents the sun halo of the game.
 */
public class SunHalo {
    private static final Color HALO_COLOR = new Color(255, 255, 0, 20);
    private static final int HALO_RADIUS = 150;
    private static final String HALO_TAG = "Halo";

    /**
     * Creates a new sun halo. The sun halo follows the sun movement.
     * @param sun the sun.
     * @return a new sun halo.
     */
    public static GameObject create(GameObject sun){
        GameObject halo = new GameObject(
                sun.getTopLeftCorner(),
                new Vector2(HALO_RADIUS, HALO_RADIUS),
                new OvalRenderable(HALO_COLOR));
        halo.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        halo.setTag(HALO_TAG);
        return halo;
    }
}
