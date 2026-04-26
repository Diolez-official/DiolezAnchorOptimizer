package name.modid.mixin;

import name.modid.AnchorOptimizerConfig;
import name.modid.DiolezzAnchorOptimizer;
import name.modid.AnchorOptimizerConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin into ClientPlayerInteractionManager to optimize Respawn Anchor interactions.
 *
 * WHAT THIS DOES:
 *   - Detects when the player is interacting with a RespawnAnchorBlock.
 *   - When the config flag is set, bypasses the client-side interaction
 *     cooldown check so the packet is sent immediately.
 *
 * WHAT THIS DOES NOT DO:
 *   - Does not send extra packets.
 *   - Does not automate any interaction.
 *   - Does not touch server-side game logic or validation.
 *   - Does not affect any block other than RespawnAnchorBlock.
 */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {

    @Shadow
    private int blockBreakingCooldown;

    /**
     * Inject at the HEAD of interactBlock to detect Respawn Anchor interactions
     * and clear the client-side blockBreakingCooldown if our optimization is active.
     *
     * In vanilla, blockBreakingCooldown > 0 causes the method to return PASS
     * without sending any packet, even though the server would have accepted it.
     * This unfairly penalizes high-ping players whose timing is already degraded.
     *
     * We reset it to 0 only for RespawnAnchorBlock interactions.
     */
    @Inject(
            method = "interactBlock",
            at = @At("HEAD")
    )
    private void diolezanchoroptimizer$onInteractBlock(
            net.minecraft.client.network.ClientPlayerEntity player,
            Hand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<ActionResult> cir) {

        name.modid.AnchorOptimizerConfig AnchorOptimizerConfig;
        if (!name.modid.AnchorOptimizerConfig.suppressAnchorInteractionCooldown) return;

        World world = player.getWorld();
        BlockState state = world.getBlockState(hitResult.getBlockPos());

        if (state.getBlock() instanceof RespawnAnchorBlock) {
            // Only clear the cooldown for anchor interactions.
            // This mirrors what vanilla does after a successful interaction
            // but applies it pre-emptively to avoid packet suppression.
            if (blockBreakingCooldown > 0) {
                DiolezzAnchorOptimizer.LOGGER.debug(
                        "[DiolezzAnchorOptimizer] Clearing interaction cooldown for RespawnAnchor at {}",
                        hitResult.getBlockPos()
                );
                blockBreakingCooldown = 0;
            }
        }
    }
}