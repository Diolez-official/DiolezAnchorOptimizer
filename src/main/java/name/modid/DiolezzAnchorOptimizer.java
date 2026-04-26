package name.modid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * DiolezzAnchorOptimizer — Client-side Respawn Anchor packet optimizer.
 *
 * This mod removes artificial client-side interaction delays and cooldowns
 * that disproportionately hurt high-latency players when using Respawn Anchors.
 * It does NOT automate actions, bypass server-side checks, or provide
 * any advantage beyond correcting client timing for fair gameplay.
 */
@Environment(EnvType.CLIENT)
public class DiolezzAnchorOptimizer implements ClientModInitializer {

    public static final String MOD_ID = "diolezanchoroptimizer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("[DiolezzAnchorOptimizer] Initialized. Anchor packet optimization active.");
        AnchorOptimizerConfig.load();
    }
}