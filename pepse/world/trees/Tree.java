package pepse.world.trees;

import danogl.GameObject;
import danogl.gui.rendering.OvalRenderable;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import danogl.components.ScheduledTask;
import pepse.world.Avatar;
import pepse.world.Block;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.List;

/**
 * Class that Represents a tree in the game world that can generate and manage its trunk, leaves, and fruits.
 */
public class Tree {
    private static final int BUFFER_X = 50;
    private static final int BUFFER_Y = 100;
    private static final int MAX_LEAVES = 50;
    private static final float PROB_LEAF = 0.8f;
    private static final int FRUIT_COLORS_FOR_RND = 3;
    private final int TRUNK_WIDTH = 20;
    private static final int TWO = 2; //the center of the tree trunk
    private final Random rnd;
    private final Color TREE_TRUNK_COLOR = new Color(100, 50, 20);
    private final List<GameObject> treeParts;
    private static final float WAIT_TIME = 0.1f;
    private int numLeavs = 0;
    private static final float PROB_FRUIT = 0.2f;
    private final Color[] FRUIT_COLORS = {Color.YELLOW, Color.RED, Color.ORANGE};
    private final int FRUIT_SIZE = 20;
    private final Avatar avatar;


    /**
     * Creates a new tree. This function creates a tree with some parts: trunk, leaves and fruits.
     * @param topLeftCorner the top left corner of the tree.
     * @param avatar the player.
     * @param trunkHeight the height of the tree trunk.
     */
    public Tree(Vector2 topLeftCorner, Avatar avatar, int trunkHeight) {
        // adding tree trunk
        Renderable renderable = new RectangleRenderable(TREE_TRUNK_COLOR);
        this.treeParts = new ArrayList<>();
        this.avatar = avatar;
        GameObject treeTrunk = new TreeTrunk(topLeftCorner, new Vector2(TRUNK_WIDTH, trunkHeight),
                renderable);
        this.treeParts.add(treeTrunk);
        //adding leaves and fruits according to chosen probabilities.
        this.rnd = new Random();
        float center = topLeftCorner.x() + (float) TRUNK_WIDTH / TWO;
        for (float i = (center - BUFFER_X); i < (center + BUFFER_X); i+= Block.SIZE) {
            for (float j = (topLeftCorner.y() - BUFFER_Y); j < (topLeftCorner.y() + BUFFER_Y); j+=Block.SIZE){
                if(this.rnd.nextFloat() < PROB_LEAF && numLeavs < MAX_LEAVES){
                    Leaf leaf =  new Leaf(new Vector2(i, j));
                    numLeavs+=1;
                    createLeaf(leaf);
                }
                if(this.rnd.nextFloat() < PROB_FRUIT) {
                    createFruit(i, j);
                }
            }
        }
    }

    /**
     * Creates and initializes a leaf with animated behaviors for width and angle changes,
     * and adds it to the tree's parts.
     * @param leaf The Leaf object to initialize and animate.
     */
    private void createLeaf(Leaf leaf) {
        float randomDelayWidth = rnd.nextFloat() + WAIT_TIME;
        float randomDelayAngle = rnd.nextFloat() + WAIT_TIME;

        new ScheduledTask(leaf, randomDelayWidth, false, leaf::changeLeafWidth);
        new ScheduledTask(leaf, randomDelayAngle, false, leaf::changeLeafAngle);
        this.treeParts.add(leaf);
    }

    /**
     * Creates a fruit at the specified position and initializes its behavior and appearance.
     * @param i The x-coordinate of the fruit's position.
     * @param j The y-coordinate of the fruit's position.
     */
    private void createFruit(float i, float j) {
        Renderable fruitRenderable = new OvalRenderable(FRUIT_COLORS[rnd.nextInt(FRUIT_COLORS_FOR_RND)]);
        Fruit fruit = new Fruit(new Vector2(i, j), Vector2.ONES.mult(FRUIT_SIZE), fruitRenderable,
                avatar::avatarAteFruit);
        this.treeParts.add(fruit);
    }

    /**
     * @return Returns the parts of the tree as a list of game objects.
     */
    public List<GameObject> getTreeParts() {
        return treeParts;
    }
}
