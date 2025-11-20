package pepse.world.daynight;

import danogl.GameObject;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.OvalRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * Represents the sun of the game.
 */
public class Sun {
    private static final Color SUN_COLOR = Color.YELLOW;
    //constants for placing the sun in initial spot
    private static final float TWO = 2;
    private static final float THREE = 3;

    private static final float SUN_RADIUS = 70;
    private static final float SUN_CYCLE_ANGLE = 360;
    private static final float SUN_CYCLE_MIN = 0;
    private static final String SUN_TAG = "sun";

    /**
     * Creates a new sun. The sun follows a circular path, simulating its movement across the sky during a
     * day-night cycle.
     * @param windowDimensions the dimensions of the window.
     * @param cycleLength the length of the cycle.
     * @return a new sun.
     */
    public static GameObject create(Vector2 windowDimensions,float cycleLength) {
        GameObject sun = new GameObject(
                new Vector2(windowDimensions.x()/TWO, windowDimensions.y()/TWO),
                new Vector2(SUN_RADIUS,SUN_RADIUS),
                new OvalRenderable(SUN_COLOR));
        sun.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sun.setTag(SUN_TAG);
        Vector2 initialSunCenter = sun.getCenter();
        Vector2 cycleCenter = new Vector2(windowDimensions.x()/TWO, windowDimensions.y()/TWO * THREE);
        new Transition<Float>(
                sun,
                (Float angle) -> sun.setCenter
                        (initialSunCenter.subtract(cycleCenter)
                                .rotated(angle)
                                .add(cycleCenter)) ,
                SUN_CYCLE_MIN,
                SUN_CYCLE_ANGLE,
                Transition.LINEAR_INTERPOLATOR_FLOAT,
                cycleLength ,
                Transition.TransitionType.TRANSITION_LOOP,
                null
        );
        return sun;
    }
}
