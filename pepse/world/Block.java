package pepse.world;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a single block in the game world.
 * Blocks are immovable objects and can be used as terrain or obstacles.
 */
public class Block extends GameObject {
    /** The size of a block in pixels. */
    public static final int SIZE = 30;


    /**
     * Constructs a new Block object.
     * @param topLeftCorner The top-left corner position of the block in the game world.
     * @param renderable The renderable representing the visual appearance of the block.
     */
    public Block(Vector2 topLeftCorner, Renderable renderable) {
        super(topLeftCorner, Vector2.ONES.mult(SIZE), renderable);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
    }
}

