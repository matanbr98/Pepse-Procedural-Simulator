package pepse.world.trees;

import danogl.GameObject;
import danogl.util.Vector2;
import pepse.world.Avatar;
import pepse.world.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;


/**
 * This class is responsible to create random trees in the world.
 */
public class Flora {
    private static final int TREES_SPACE = 40;
    private static final int RAND_FROM_TEN = 10;
    private static final int ONE = 1; //choosing the probability for create a tree
    private final int[] TRUNK_HEIGHT = {150, 170, 200, 210};
    private final Function<Float, Float> getHeightFunction;
    private final Avatar avatar;


    /**
     * Constructor that gets a function that calculates the height of the ground and an avatar.
     * @param getHeightFunction this function returns the height of the ground in a specific location.
     * @param avatar the avatar of the game.
     */
    public Flora(Function<Float, Float> getHeightFunction, Avatar avatar) {
        this.getHeightFunction = getHeightFunction;
        this.avatar = avatar;
    }

    /**
     * Creates a list of tree structures within a specified range. Each tree is
     * composed of multiple GameObjects, including its trunk and additional parts, and is
     * added to the game world based on random placement criteria.
     * @param minX The minimum x-coordinate of the range in which trees can be created.
     * @param maxX The maximum x-coordinate of the range in which trees can be created.
     * @return A list of lists, where each inner list contains the GameObjects representing
     * the parts of a single tree.
     */
    public List<List<GameObject>> createInRange(int minX, int maxX) {
        Random rnd = new Random();
        List<List<GameObject>> trees = new ArrayList<>();
        Random trunkRnd = new Random();
        for (int i = minX; i < maxX; i+=TREES_SPACE) {
            if (rnd.nextInt(RAND_FROM_TEN) == ONE) {
                float height = getHeightFunction.apply((float) i);
                int trunkHeight = TRUNK_HEIGHT[trunkRnd.nextInt(TRUNK_HEIGHT.length)];
                Tree tree = new Tree(new Vector2(i, height- trunkHeight+Block.SIZE), avatar, trunkHeight);
                trees.add(tree.getTreeParts());
                }
            }
        return trees;
        }
    }