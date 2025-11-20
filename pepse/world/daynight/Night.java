package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Represents the night of the game.
 */
public class Night{
    private static final Color NIGHT_COLOR = Color.BLACK;
    private static final Float MIDNIGHT_OPACITY = 0.5f;
    private static final Float NOON_OPACITY = 0f;
    private static final float TWO = 2;
    private static final String NIGHT_TAG = "night";

    /**
     * Creates a new night. The night overlay simulates the transition between day and night by dynamically
     *  * adjusting its opacity based on half of the cycle length.
     * @param windowDimensions the dimensions of the window.
     * @param cycleLength the length of the cycle.
     * @return a new night.
     */
    public static GameObject create(Vector2 windowDimensions, float cycleLength){
        GameObject night = new GameObject(
                Vector2.ZERO, windowDimensions,
                new RectangleRenderable(NIGHT_COLOR));
        night.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        night.setTag(NIGHT_TAG);
        new Transition<Float>(
                night,
                night.renderer()::setOpaqueness,
                NOON_OPACITY,
                MIDNIGHT_OPACITY,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                cycleLength / TWO,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null
        );
        return night;
    }
}
