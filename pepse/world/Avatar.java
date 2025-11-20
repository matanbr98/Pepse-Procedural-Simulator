package pepse.world;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.AnimationRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The player of the game Avatar class extends the GameObject class.
 */
public class Avatar extends GameObject {
    private static final float VELOCITY_X = 400;
    private static final float VELOCITY_Y = -650;
    private static final float MAX_ENERGY = 100;
    private static final int FRUIT_ENERGY = 10;
    private static final float GRAVITY = 600;
    private static final float ENERGY_FOR_JMP = 10;
    private static final float ENERGY_FOR_MOVE = 0.5f;
    private static final float ENERGY_FOR_STAND = 1;
    private static final float ANIMATION_SPEED = 0.5f;
    private static final int ZERO = 0; //enable to zero the velocity or to check if the avatar's velocity
    // is zero
    private static final int AVATAR_FACTOR = 50;

    private final UserInputListener inputListener;
    private float energy;
    private Consumer<String> energyUpdater;
    private final ImageReader imageReader;
    private AnimationRenderable staticAnimation;
    private AnimationRenderable sideAnimation;
    private AnimationRenderable jumpAnimation;
    private List<AvatarJump> jumpNotifiers;
    private static final String AVATAR_TAG = "avatar";
    private static final String ANIMATION_TAG_STATIC = "static";
    private static final String ANIMATION_TAG_SIDE = "side";
    private static final String ANIMATION_TAG_JUMP = "jump";
    private static final String TAG_FRUIT = "fruit";
    private static final String TAG_GROUND = "ground";
    private static final String TAG_TRUNK = "trunk";

    private static final String FREFIX_FOR_IMG = "src/assets/";
    private static final String DEFAULT_IMG = "src/assets/idle_0.png";
    private static final String[] STATIC_PICS = {"idle_0.png", "idle_1.png", "idle_2.png", "idle_3.png"};
    private static final String[] SIDE_PICS = {"run_0.png", "run_1.png", "run_2.png", "run_3.png",
            "run_4.png", "run_5.png"};
    private static final String[] JUMP_PICS = {"jump_0.png", "jump_1.png", "jump_2.png", "jump_3.png"};


    /**
     * constructor for the user avatar.
     * @param topLeftCorner the top left corner of the avatar.
     * @param inputListener the input listener for the avatar to move according to the keyboard.
     * @param imageReader   the image reader.
     */
    public Avatar(Vector2 topLeftCorner, UserInputListener inputListener, ImageReader imageReader) {
        super(topLeftCorner, Vector2.ONES.mult(AVATAR_FACTOR), imageReader.readImage(DEFAULT_IMG,
                true));
        physics().preventIntersectionsFromDirection(Vector2.ZERO);
        transform().setAccelerationY(GRAVITY);
        this.inputListener = inputListener;
        this.energy = MAX_ENERGY;
        this.imageReader = imageReader;
        this.jumpNotifiers = new ArrayList<>();
        this.setTag(AVATAR_TAG);
    }

    /**
     * Sets the energy updater callback.
     * @param energyUpdater A consumer to update the energy display.
     */
    public void setEnergyUpdater(Consumer<String> energyUpdater) {
        this.energyUpdater = energyUpdater;
    }

    /**
     * updates the avatar based on the input listener right and left key and keeps the avatar in the game.
     * @param deltaTime the time since the last update
     */
    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        handleAvatarMovement();
    }

    /**
     * Sets the jump notifier callback.
     */
    public void jumpNotifier() {
        for (AvatarJump observer : jumpNotifiers) {
            observer.didJump();
        }
    }

    /**
     * Adds an observer to be notified when the avatar performs a jump action.
     * Any class implementing the AvatarJump interface can register to receive jump notifications.
     * @param observer The object implementing AvatarJump interface to be notified of jump events
     */
    public void addClassToJumpOperation(AvatarJump observer) {
        this.jumpNotifiers.add(observer);
    }

    /**
     * Handles the avatar movement based on the input listener.
     */
    private void handleAvatarMovement() {
        float xVel = ZERO;
        //left movement
        if (inputListener.isKeyPressed(KeyEvent.VK_LEFT) && this.energy >= ENERGY_FOR_MOVE) {
            xVel -= VELOCITY_X;
            this.energy -= ENERGY_FOR_MOVE;
            changeAnimation(ANIMATION_TAG_SIDE);
            renderer().setRenderable(this.sideAnimation);
            renderer().setIsFlippedHorizontally(true);
        }
        // right movement
        if (inputListener.isKeyPressed(KeyEvent.VK_RIGHT) && this.energy >= ENERGY_FOR_MOVE) {
            xVel += VELOCITY_X;
            this.energy -= ENERGY_FOR_MOVE;
            changeAnimation(ANIMATION_TAG_SIDE);
            renderer().setRenderable(this.sideAnimation);
            renderer().setIsFlippedHorizontally(false);
        }
        //jump
        if (inputListener.isKeyPressed(KeyEvent.VK_SPACE) && getVelocity().y() == ZERO
                && this.energy >= ENERGY_FOR_JMP) {
            transform().setVelocityY(VELOCITY_Y);
            this.energy -= ENERGY_FOR_JMP;
            changeAnimation(ANIMATION_TAG_JUMP);
            renderer().setRenderable(this.jumpAnimation);
            jumpNotifier();

            //stand
        } else if (this.energy < MAX_ENERGY && getVelocity().y() == ZERO && getVelocity().x() == ZERO) {
            this.energy += ENERGY_FOR_STAND;
            changeAnimation(ANIMATION_TAG_STATIC);
            renderer().setRenderable(this.staticAnimation);
        }
        transform().setVelocityX(xVel);
        if (energyUpdater != null) {
            energyUpdater.accept(String.valueOf((int) Math.floor(energy)));
        }
    }

    /**
     * Converts the pictures to renderable array.
     * @param pics list of the pictures to convert.
     * @return the renderable array.
     */
    private Renderable[] picToRenderable(String[] pics) {
        Renderable[] renderables = new Renderable[pics.length];
        for (int i = 0; i < pics.length; i++) {
            renderables[i] = this.imageReader.readImage(FREFIX_FOR_IMG + pics[i], true);
        }
        return renderables;
    }

    /**
     * Changes the animation of the avatar.
     * @param command the command to change the animation.
     */
    private void changeAnimation(String command) {
        switch (command) {
            case ANIMATION_TAG_STATIC:
                this.staticAnimation = new AnimationRenderable(picToRenderable(STATIC_PICS), ANIMATION_SPEED);
                break;
            case ANIMATION_TAG_SIDE:
                this.sideAnimation = new AnimationRenderable(picToRenderable(SIDE_PICS), ANIMATION_SPEED);
                break;
            case ANIMATION_TAG_JUMP:
                this.jumpAnimation = new AnimationRenderable(picToRenderable(JUMP_PICS), ANIMATION_SPEED);
                break;

        }
    }

    /**
     * This function determines which objects should collide with the avatar.
     * @param other The other GameObject.
     * @return true if the other object is fruit / ground / trunk, else otherwise.
     */
    @Override
    public boolean shouldCollideWith(GameObject other) {
        return other.getTag().equals(TAG_FRUIT) || other.getTag().equals(TAG_GROUND) ||
                other.getTag().equals(TAG_TRUNK);
    }

    /**
     * Handles collision events for the avatar when it collides with other game objects.
     * If the collided object is a ground object, the avatar's vertical velocity is reset to 0, simulating
     * the effect of landing on the ground.
     * @param other     The GameObject with which a collision occurred.
     * @param collision Information regarding this collision.
     */
    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if (shouldCollideWith(other)) {
            if (other.getTag().equals(TAG_GROUND)) {
                this.transform().setVelocityY(ZERO);
            }
        }

    }

    /**
     * Increases the avatar's energy when a fruit is consumed and only if current energy less than maximum .
     */
    public void avatarAteFruit() {
        if (this.energy <= MAX_ENERGY - FRUIT_ENERGY) {
            this.energy += FRUIT_ENERGY;
        }
    }
}

