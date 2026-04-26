package name.modid;

/**
 * Simple in-memory configuration for DiolezzAnchorOptimizer.
 *
 * All options strictly control CLIENT-SIDE timing behavior only.
 * No server-side cooldowns or validations are affected.
 */
public class AnchorOptimizerConfig {

    /**
     * When true, suppresses the client-side interaction cooldown tick check
     * for Respawn Anchor block interactions specifically.
     * This makes the client send the packet immediately on click without
     * waiting for the cooldown timer that vanilla imposes locally.
     *
     * The server always validates interactions independently, so this
     * cannot be used to spam-click faster than the server allows.
     */
    public static boolean suppressAnchorInteractionCooldown = true;

    /**
     * When true, suppresses the client arm-swing animation delay that
     * vanilla inserts before sending block interaction packets.
     * This removes a purely cosmetic client-side delay (~1 tick / 50ms)
     * that unfairly compounds with existing network latency.
     */
    public static boolean suppressSwingDelay = true;

    /**
     * Loads config. In a future version this could read from a file.
     * For now, defaults defined above are used.
     */
    public static void load() {
        DiolezzAnchorOptimizer.LOGGER.info(
                "[DiolezzAnchorOptimizer] Config loaded — " +
                        "suppressAnchorInteractionCooldown={}, suppressSwingDelay={}",
                suppressAnchorInteractionCooldown,
                suppressSwingDelay
        );
    }
}