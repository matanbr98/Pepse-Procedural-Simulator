package pepse.world.trees;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.components.ScheduledTask;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents the fruits on the trees.
 */
public class Fruit extends GameObject {
    private static final float GAME_CYCLE_DURATION = 30f;
    private static final float FADE_IN = 0f;
    private static final float FADE_OUT = 0.1f;
    private final Runnable onFruitEaten;
    private static final String FRUIT_TAG = "fruit";
    private static final String AVATAR_TAG = "avatar";

    /**
     * Constructor a Fruit. The fruit can trigger a specified action when it is consumed.
     * @param topLeftCorner the location of the fruit.
     * @param dimensions fruit's size.
     * @param renderable the renderable of the fruit.
     * @param onFruitEaten A runnable determines if the fruit was eaten.
     */
    public Fruit(Vector2 topLeftCorner, Vector2 dimensions, Renderable renderable, Runnable onFruitEaten) {
        super(topLeftCorner, dimensions, renderable);
        this.onFruitEaten = onFruitEaten;
        this.setTag(FRUIT_TAG);
    }


    /**
     * This function determines who can collide with a fruit.
     * @param other The other GameObject.
     * @return true if other is avatar, false otherwise.
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return other.getTag().equals(AVATAR_TAG);
    }


    /**
     * When a collision occurs, the fruit fades out immediately, the function that handles whether the fruit
     * was eaten is triggered, and the fruit fades back in after a game cycle duration.
     * @param other The GameObject with which a collision occurred.
     * @param collision collision The details of the collision event.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if(shouldCollideWith(other)) {
            this.renderer().fadeOut(FADE_OUT);
            onFruitEaten.run();
            new ScheduledTask(this, GAME_CYCLE_DURATION, false,
                    ()->this.renderer().fadeIn(FADE_IN));
        }
    }

}
