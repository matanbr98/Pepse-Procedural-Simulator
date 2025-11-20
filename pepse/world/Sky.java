package pepse.world;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.components.Transition;
import danogl.gui.rendering.RectangleRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;
import pepse.util.ColorSupplier;

import java.util.ArrayList;
import java.util.List;

import java.awt.*;
import java.util.Random;


/**
 * Represents the sky background of the game.
 */
public class Sky {
    private static final Color BASIC_SKY_COLOR = Color.decode("#80C6E5");
    private static final String SKY_TAG = "sky";

    /**
     * Constructor.
     */
    public Sky() {
    }

    /**
     * Creates a new sky.
     * @param windowDimensions the dimensions of the window.
     * @return a new sky.
     */
    public static GameObject create(Vector2 windowDimensions) {
        GameObject sky = new GameObject(
                Vector2.ZERO, windowDimensions,
                new RectangleRenderable(BASIC_SKY_COLOR));
        sky.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
        sky.setTag(SKY_TAG);
        return sky;
    }

    /**
     * Represents a cloud that can move and generate rain when the avatar jumps.
     */
    public static class Cloud extends Block implements AvatarJump{
        private static final Color BASE_CLOUD_COLOR = new Color(255, 255, 255);
        private static final Color RAIN_COLOR = new Color(0x1D1DD7);
        private static final int CLOUD_BLOCK_SIZE = 20;
        private static final int DELAY = 50;
        private static final float INIT_FINAL_ZERO = 0f;
        private static final int TRAS_TIME = 2;
        private static final int TEN = 10; //transition time
        private static final int ZERO = 0; //no adding to the y axis so the cloud moves only right
        private static final int RAINS_NUM = 1;
        private static List<GameObject> clouds =  new ArrayList<>();
        private List<GameObject> activeRaindrops = new ArrayList<>();
        private static final String CLOUD_TAG = "cloud";

        private static final float TRANS_ZERO = 0f;
        private static final float TRANS_ONE = 1f;
        private static final float FADE_OUT_TIME = 0.1f;
        private static final int DROP_VELOCITY = 200;
        private static final int FIFTY_RND_OFFSET = 50;
        private static final int TWENY_FIVE_RND_OFFSET = 25;
        private static final int FIVE_FACTOR = 5;
        private static final List<List<Integer>> cloudTemplate = List.of(
                List.of(0, 1, 1, 0, 0, 0),
                List.of(1, 1, 1, 0, 1, 0),
                List.of(1, 1, 1, 1, 1, 1),
                List.of(1, 1, 1, 1, 1, 1),
                List.of(0, 1, 1, 1, 0, 0),
                List.of(0, 0, 0, 0, 0, 0)
        );

        /**
         * Constructs a new Cloud object.
         * @param topLeftCorner The top-left corner of the cloud.
         */
        public Cloud(Vector2 topLeftCorner) {
            super(topLeftCorner, new RectangleRenderable(ColorSupplier.approximateMonoColor(
                    BASE_CLOUD_COLOR))
            );
        }


        /**
         * Creates a cloud and adds it to the game object collection.
         * @param startPosition The starting position of the cloud.
         */
        public static List<GameObject> create(Vector2 startPosition, Vector2 windowDimensions) {

            List<GameObject> newClouds = new ArrayList<>();
            for (int row = 0; row < cloudTemplate.size(); row++) {
                for (int col = 0; col < cloudTemplate.get(row).size(); col++) {
                    if (cloudTemplate.get(row).get(col) == 1) {
                        Vector2 blockPosition =
                                startPosition.add(new Vector2(col, row).mult(CLOUD_BLOCK_SIZE));
                        Cloud cloudBlock = new Cloud(blockPosition);
                        cloudBlock.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
                        cloudBlock.setTag(CLOUD_TAG);
                        newClouds.add(cloudBlock);
                    }
                }
            }
            clouds.addAll(newClouds);
            cloudTransition(windowDimensions, newClouds);
            return newClouds;
        }

        /**
         * Adds a transition effect to make clouds move across the screen.
         * @param windowDimensions The dimensions of the game window.
         * @param clouds A list of GameObjects representing clouds.
         */
        private static void cloudTransition(Vector2 windowDimensions, List<GameObject> clouds) {
            for (GameObject cloud : clouds) {
                new Transition<Float>(
                        cloud,
                        (Float x) -> {
                            cloud.setCenter(cloud.getCenter().add(new Vector2(TRAS_TIME, ZERO)));
                            if (cloud.getCenter().x() > windowDimensions.x() + cloud.getDimensions().x() +
                                    DELAY) {
                                cloud.setCenter(new Vector2(-cloud.getDimensions().x(),
                                        cloud.getCenter().y()));
                            }
                        },
                        INIT_FINAL_ZERO,
                        INIT_FINAL_ZERO,
                        Transition.LINEAR_INTERPOLATOR_FLOAT,
                        TEN,
                        Transition.TransitionType.TRANSITION_LOOP,
                        null
                );
            }
        }

        /**
         * Triggers the rain effect when the avatar jumps.
         */
        @Override
        public void didJump() {
            createRainForClouds();
        }

        /**
         * Generates raindrops below the cloud.
         */
        private void createRainForClouds() {
            Random rnd = new Random();
            int numOfRain = rnd.nextInt(RAINS_NUM) + 1;
            Renderable rainRenderable = new RectangleRenderable(RAIN_COLOR);

            for (int i = ZERO; i < numOfRain; i++) {
                float randomXOffset = rnd.nextFloat() * FIFTY_RND_OFFSET - TWENY_FIVE_RND_OFFSET;
                Vector2 dropPosition = this.getCenter().add(new Vector2(randomXOffset, ZERO));
                GameObject dropRain = new GameObject(dropPosition, Vector2.ONES.mult(FIVE_FACTOR),
                        rainRenderable);
                dropRain.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);
                dropRain.transform().setVelocityY(DROP_VELOCITY);
                new Transition<Float>(
                        dropRain,
                        dropRain.renderer()::setOpaqueness,
                        TRANS_ONE,
                        TRANS_ZERO,
                        Transition.CUBIC_INTERPOLATOR_FLOAT,
                        TRANS_ONE,
                        Transition.TransitionType.TRANSITION_ONCE,
                        () -> {
                            dropRain.renderer().fadeOut(FADE_OUT_TIME);
                        }
                );
                activeRaindrops.add(dropRain);
            }
        }

        /**
         * Returns a list of currently active raindrops.
         * @return A list of active raindrop GameObjects.
         */
        public List<GameObject> getActiveRaindrops() {
            return new ArrayList<>(activeRaindrops);
        }

        /**
         * Clears the list of active raindrops.
         */
        public void clearRaindrops() {
            activeRaindrops.clear();

        }
    }
}
