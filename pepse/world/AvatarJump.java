package pepse.world;

/**
 * An interface to notify objects when the avatar jumps.
 */
public interface AvatarJump {
    /**
     * This method is called when the avatar performs a jump.
     * Implementing classes can define specific behavior to execute upon the avatar's jump.
     */
    void didJump();
}
