package pepse;

import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.components.CoordinateSpace;
import danogl.gui.ImageReader;
import danogl.gui.SoundReader;
import danogl.gui.UserInputListener;
import danogl.gui.WindowController;
import danogl.gui.rendering.Camera;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;
import pepse.world.*;
import pepse.world.daynight.Night;
import pepse.world.daynight.Sun;
import pepse.world.daynight.SunHalo;
import pepse.world.trees.Flora;

import java.util.HashSet;
import java.util.List;


/**
 * The game manager for the Pepse game.
 */
public class PepseGameManager extends GameManager {
    private static final int CYCLE_LENGTH = 30;
    private static final String STR_MAX_ENERGY = "100";
    private static final int INDICATOR_SIZE = 40;
    private static final int ZERO = 0; //  create trees from the left corner of the window
    private static final int TWO = 2; // division factor
    private static final int CHUNK_SIZE = 700;
    private static final int SEED = 1;
    private static final float CAMERA_FACTOR = 0.5f;
    private static final int FRAME_REND = 60;
    private static final String CLOUD_TAG = "cloud";
    private static final String LEAF_TAG = "leaf";
    private static final String FRUIT_TAG = "fruit";
    private static final int CLOUDS_START_X = -200;
    private static final int CLOUDS_START_Y = 4;
    private static final int OFFSET = 100;

    private Vector2 window_dimensions;
    private float window_height;
    private float window_width;
    private List<List<GameObject>> trees;
    private Avatar player;
    private final HashSet<Integer> generatedChunks = new HashSet<>();

    /**
     * Updates the game state every frame. This method ensures that the game world dynamically adapts
     * to the player's current position by generating new chunks as the player moves and updating
     * cloud and rain location.
     * @param deltaTime The time elapsed since the last frame update.
     */
     @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        int playerChunk = (int) (player.getCenter().x() / CHUNK_SIZE);

        for (GameObject obj : gameObjects()) {
            if (obj.getTag().equals(CLOUD_TAG)) {
                Sky.Cloud cloud = (Sky.Cloud) obj;
                // Add all new raindrops
                List<GameObject> raindrops = cloud.getActiveRaindrops();
                for (GameObject raindrop : raindrops) {
                    gameObjects().addGameObject(raindrop, Layer.BACKGROUND);
                    //removes drop if its opacity is 0
                    if (raindrop.renderer().getOpaqueness() <= 0) {
                        gameObjects().removeGameObject(raindrop, Layer.BACKGROUND);
                    }
                }
                cloud.clearRaindrops();
            }
        }
        for (int chunk = playerChunk - 2; chunk <= playerChunk + 2; chunk++) {
            if (!generatedChunks.contains(chunk)) {
                generateChunk(chunk);
                generatedChunks.add(chunk);
            }
        }
    }

    /**
     * Generates a new chunk of the game world. This method creates terrain, trees, and other flora
     * for a specified chunk range and adds the generated game objects to the appropriate layers.
     * @param chunk The index of the chunk to generate.
     */
     private void generateChunk(int chunk) {
        int chunkStartX = chunk * CHUNK_SIZE;
        int chunkEndX = chunkStartX + CHUNK_SIZE;

        Terrain terrain = new Terrain(window_dimensions, SEED);
        List<Block> blocks = terrain.createInRange(chunkStartX, chunkEndX);
        for (Block block : blocks) {
            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);
        }

        Flora flora = new Flora(terrain::groundHeightAt, player);
        List<List<GameObject>> trees = flora.createInRange(chunkStartX, chunkEndX);

        for (List<GameObject> treeRow : trees) {
            createTreeParts(treeRow);
        }
    }

    /**
     * Adds tree parts to the appropriate game object layers. This method processes a list of tree
     * components and places each in its designated layer within
     * the game world.
     * @param treeRow A list of tree components to be added to the game world.
     */
    private void createTreeParts(List<GameObject> treeRow) {
        for (GameObject treePart : treeRow) {
            if (treePart.getTag().equals(LEAF_TAG)) {
                gameObjects().addGameObject(treePart, Layer.BACKGROUND);
            } else if (treePart.getTag().equals(FRUIT_TAG)) {
                gameObjects().addGameObject(treePart, Layer.DEFAULT);
            } else {
                gameObjects().addGameObject(treePart, Layer.STATIC_OBJECTS);
            }
        }
    }

    /**
     * Initializes the game. Creates all the game objects and add them to the game.
     * @param imageReader the image reader.
     * @param soundReader the sound reader.
     * @param inputListener the input listener.
     * @param windowController the window controller.
     */
    @Override
    public void initializeGame(ImageReader imageReader, SoundReader soundReader, UserInputListener
            inputListener, WindowController windowController) {
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
        this.window_dimensions = windowController.getWindowDimensions();
        this.window_height = windowController.getWindowDimensions().y();
        this.window_width = windowController.getWindowDimensions().x();

        windowController.setTargetFramerate(FRAME_REND);

        //add sky
        GameObject sky = Sky.create(this.window_dimensions);
        gameObjects().addGameObject(sky, Layer.BACKGROUND);

        //add the ground for the game
        Terrain terrain = createTerrain();

        //add night
        GameObject night = Night.create(this.window_dimensions, CYCLE_LENGTH);
        gameObjects().addGameObject(night, Layer.FOREGROUND);

        //add sun
        GameObject sun = Sun.create(this.window_dimensions, CYCLE_LENGTH);
        //add halo for the sun
        GameObject halo = SunHalo.create(sun);
        gameObjects().addGameObject(halo, Layer.BACKGROUND);
        gameObjects().addGameObject(sun, Layer.BACKGROUND);
        halo.addComponent((float deltaTime) -> halo.setCenter(sun.getCenter()));

        //create the avatar for the game
        Vector2 startingPointAvatar = new Vector2(this.window_width/TWO,
                terrain.groundHeightAt(this.window_width/TWO));
        this.player = new Avatar(startingPointAvatar, inputListener, imageReader);
        gameObjects().addGameObject(player, Layer.DEFAULT);

        //add the clouds and droprain.
        createCloudsAndRain();

        TextRenderable textRenderable = new TextRenderable(STR_MAX_ENERGY);
        EnergyIndicator energyIndicator = new EnergyIndicator(Vector2.ZERO, Vector2.ONES.mult(INDICATOR_SIZE),
                textRenderable);
        energyIndicator.setCoordinateSpace(CoordinateSpace.CAMERA_COORDINATES);

        gameObjects().addGameObject(energyIndicator);
        player.setEnergyUpdater(energyIndicator::updateEnergy);

        //create flora
        createFlora(terrain, player);

        Vector2 distObj = new Vector2(windowController.getWindowDimensions().mult(CAMERA_FACTOR).
                subtract(startingPointAvatar));
        setCamera(new Camera(player, distObj, windowController.getWindowDimensions(),
                windowController.getWindowDimensions()
        ));
    }

    /**
     * Creates and adds clouds and rain to the game world. This method initializes clouds at a specific
     * starting position and ensures their visual and functional integration into the game.
     */
     private void createCloudsAndRain() {
        //add clouds
        Vector2 cloudStartPosition = new Vector2(CLOUDS_START_X, window_height / CLOUDS_START_Y);
        List<GameObject> clouds = Sky.Cloud.create(cloudStartPosition,this.window_dimensions);
        for (GameObject cloud : clouds) {
            gameObjects().addGameObject(cloud, Layer.BACKGROUND);
            if (cloud instanceof AvatarJump) {
                player.addClassToJumpOperation((AvatarJump) cloud);
                // Add rain objects when created by the cloud
                Sky.Cloud cloudObj = (Sky.Cloud) cloud;
                for (GameObject raindrop : cloudObj.getActiveRaindrops()) {
                    gameObjects().addGameObject(raindrop, Layer.BACKGROUND);
                }
            }
        }
    }

    /**
     * Creates and initializes the terrain for the game world. This method generates terrain blocks
     * across a specified range and adds them to the static objects layer for rendering and collision.
     * @return The initialized Terrain object.
     */
     private Terrain createTerrain() {
        Terrain terrain = new Terrain(this.window_dimensions, SEED);
        List<Block> blocks = terrain.createInRange(-OFFSET, (int)this.window_width+OFFSET);
        for(Block block : blocks){
            gameObjects().addGameObject(block, Layer.STATIC_OBJECTS);

        }
        return terrain;
    }

    /**
     * Creates flora (trees) in the game world and initializes their components.
     * @param terrain The terrain object used to determine the ground height for placing flora.
     * @param player  The avatar (player) in the game, used for interactions or contextual positioning.
     */
    private void createFlora(Terrain terrain, Avatar player) {
        Flora flora = new Flora(terrain::groundHeightAt, player);
        this.trees = flora.createInRange(ZERO, (int)window_dimensions.x());
        for(List<GameObject> trees: this.trees) {
            createTreeParts(trees);
        }
    }

    /**
     * The main method.
     */
    public static void main(String[] args) {
        new PepseGameManager().run();
    }
}
