package pepse.world.trees;

import danogl.GameObject;
import danogl.components.GameObjectPhysics;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a tree trunk in the game.
 */
public class TreeTrunk extends GameObject {
    private static final String TRUNK_TAG = "trunk";

    /**
     * Creates a new tree trunk. This function prevent from the trunk to move.
     * @param topLeftCorner the top left corner of the tree trunk.
     * @param dimensions the dimensions of the tree trunk.
     * @param renderable  renderable of the tree trunk.
     */
    public TreeTrunk(Vector2 topLeftCorner, Vector2 dimensions , Renderable renderable) {
        super(topLeftCorner, dimensions, renderable);
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        physics().setMass(GameObjectPhysics.IMMOVABLE_MASS);
        this.setTag(TRUNK_TAG);
    }

}
