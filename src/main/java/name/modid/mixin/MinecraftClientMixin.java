package name.modid.mixin;

import name.modid.AnchorOptimizerConfig;
import name.modid.DiolezzAnchorOptimizer;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin into MinecraftClient to suppress the arm-swing animation delay
 * that vanilla inserts before dispatching block interaction packets.
 *
 * In vanilla, attackCooldown (itemUseCooldown in some mappings) can stall
 * right-click packet dispatch for ~1 tick. For a 200ms+ ping player,
 * this extra 50ms compounds significantly.
 *
 * We zero out this stall ONLY when the crosshair target is a RespawnAnchorBlock.
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow
    public ClientPlayerEntity player;

    @Shadow
    public HitResult crosshairTarget;

    @Shadow
    private int itemUseCooldown;

    /**
     * Inject at the start of the tick to check if the player is looking at
     * a RespawnAnchor and clear the itemUseCooldown if needed.
     *
     * This runs every client tick (20/sec) but does real work only when
     * - the optimization is enabled in config
     * - the crosshair target is a RespawnAnchorBlock
     * - the itemUseCooldown is currently > 0 (i.e., stalling)
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void diolezanchoroptimizer$onTick(CallbackInfo ci) {
        if (!name.modid.AnchorOptimizerConfig.suppressSwingDelay) return;
        if (player == null) return;
        if (crosshairTarget == null) return;
        if (crosshairTarget.getType() != HitResult.Type.BLOCK) return;

        BlockHitResult blockHit = (BlockHitResult) crosshairTarget;
        if (!(player.getWorld().getBlockState(blockHit.getBlockPos()).getBlock()
                instanceof RespawnAnchorBlock)) return;

        // Clear the use cooldown so interaction can be sent this tick
        if (itemUseCooldown > 0) {
            DiolezzAnchorOptimizer.LOGGER.debug(
                    "[DiolezzAnchorOptimizer] Suppressing itemUseCooldown for RespawnAnchor target"
            );
            itemUseCooldown = 0;
        }
    }
}