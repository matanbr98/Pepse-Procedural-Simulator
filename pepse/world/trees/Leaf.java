package pepse.world.trees;

import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import pepse.world.Block;

import java.awt.*;
import java.util.Random;

/**
 * Represents a leaf in the game.
 */
public class Leaf extends Block {
    private static final Color LEAF_COLOR = new Color(50, 200, 30);
    private static final float MIN_ANGLE = 0f;
    private static final float MAX_ANGLE = 20f;
    private static final float ANGLE_TIME = 2f;
    private static final float RIGHT_MOVEMENT = 1;
    private static final float LEFT_MOVEMENT = -1;
    private static final float MIN_MULT_FACTOR = 0.2f;
    private static final float MAX_MULT_FACTOR = 0.3f;
    private static final float INIT_MIN = 0.8f;
    private static final float INIT_MAX = 1.2f;
    private static final float WIDTH_TIME = 2f;
    private static final String LEAF_TAG = "leaf";

    /**
     * Creates a new leaf.
     * @param topLeftCorner the top left corner of the leaf.
     */
    public Leaf(Vector2 topLeftCorner) {
        // Create a leaf
        super(topLeftCorner, new RectangleRenderable(LEAF_COLOR));
        this.setTag(LEAF_TAG);
    }

    /**
     * This function animates the leaf by changing its angle back and forth to simulate natural movement.
     */
    public void changeLeafAngle(){
        Random rnd = new Random();
        new Transition<Float>(
                this,
                this.renderer()::setRenderableAngle,
                MIN_ANGLE,
                (rnd.nextBoolean() ? RIGHT_MOVEMENT : LEFT_MOVEMENT) * MAX_ANGLE,
                Transition.CUBIC_INTERPOLATOR_FLOAT,
                ANGLE_TIME,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null);
    }

    /**
     * This function animates the leaf by dynamically changing its width, simulating natural expansion and
     * contraction.
     */
    public void changeLeafWidth(){
        Random rnd = new Random();
        float scaleMin = INIT_MIN + rnd.nextFloat() * MIN_MULT_FACTOR;
        float scaleMax = INIT_MAX + rnd.nextFloat() * MAX_MULT_FACTOR;
        new Transition<Vector2>(
                this,
                this::setDimensions,
                Vector2.ONES.mult(Block.SIZE * scaleMin),
                Vector2.ONES.mult(Block.SIZE * scaleMax),
                Transition.CUBIC_INTERPOLATOR_VECTOR,
                WIDTH_TIME,
                Transition.TransitionType.TRANSITION_BACK_AND_FORTH,
                null
        );
    }
}
