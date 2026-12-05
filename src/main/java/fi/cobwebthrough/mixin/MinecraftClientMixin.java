package fi.cobwebthrough.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow public HitResult crosshairTarget;
    @Shadow public ClientPlayerEntity player;

    /**
     * Right-click normally targets the player entity under the crosshair, so no block gets placed.
     * While holding a cobweb we swap that target for a block-only raycast (ignores entities),
     * so the cobweb is placed on the block behind/under the player.
     */
    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void cobwebthrough$retarget(CallbackInfo ci) {
        if (this.player == null || this.crosshairTarget == null) return;
        if (this.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        if (!(((EntityHitResult) this.crosshairTarget).getEntity() instanceof PlayerEntity)) return;

        boolean holdingCobweb = this.player.getMainHandStack().isOf(Items.COBWEB)
                || this.player.getOffHandStack().isOf(Items.COBWEB);
        if (!holdingCobweb) return;

        HitResult blockHit = this.player.raycast(this.player.getBlockInteractionRange(), 1.0F, false);
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            this.crosshairTarget = blockHit;
        }
    }
}
