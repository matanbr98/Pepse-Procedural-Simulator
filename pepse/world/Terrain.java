package pepse.world;

import danogl.gui.rendering.RectangleRenderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;
import pepse.util.NoiseGenerator;


import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the terrain of the game.
 */
public class Terrain {
    private static final int NOISE_FACTOR = 7;
    private final Vector2 windowDimension;
    private final float groundHeightAtX0;
    private static final float INIT_HEIGHT_FACTOR = (float) 2/3;
    private static final Color BASE_GROUND_COLOR = new Color(212, 123,74);
    private final NoiseGenerator noise;
    private static final String GROUND_TAG = "ground";

    /**
     * Creates a new terrain.
     * @param windowDimensions the dimensions of the window.
     * @param seed the seed for the terrain generation.
     */
    public Terrain(Vector2 windowDimensions, int seed) {
        this.windowDimension = windowDimensions;
        groundHeightAtX0 = windowDimensions.y() * INIT_HEIGHT_FACTOR;
        this.noise = new NoiseGenerator(seed, (int)groundHeightAtX0);
    }

    /**
     * Calculates the height of the ground at a given x-coordinate based on Perlin noise.
     * @param x The x-coordinate for which the ground height is to be calculated.
     * @return The height of the ground at the specified x-coordinate.
     */
    public float groundHeightAt(float x) {
        float groundNoise = (float) this.noise.noise(x, Block.SIZE*NOISE_FACTOR);
        return groundHeightAtX0 + groundNoise;
    }

    /**
     * Creates a list of blocks in the given range.
     * @param minX the minimum x value.
     * @param maxX the maximum x value.
     * @return a list of blocks in the given range.
     */
    public List<Block> createInRange(int minX, int maxX) {
        int newMinX = minX - ((minX % Block.SIZE + Block.SIZE) % Block.SIZE);
        List<Block> blocks = new ArrayList<>();
        for (int i = newMinX; i < maxX; i+=Block.SIZE) {
            float groundHeight = groundHeightAt(i);
            int groundLevelY =((int)this.windowDimension.y() + Block.SIZE);
            for (int j = groundLevelY; j >= groundHeight; j -= Block.SIZE) {
                Block block = new Block(new Vector2(i, j),
                        new RectangleRenderable(ColorSupplier.approximateColor(BASE_GROUND_COLOR)));
                block.setTag(GROUND_TAG);
                blocks.add(block);
            }
        }
        return blocks;
    }
}
