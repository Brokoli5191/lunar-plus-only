package local.lunarplus.fixes.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The spin pose belongs to the trident. Only the shield hand keeps its normal transform. */
@Mixin(value = FirstPersonHandsAndItemsRenderer.class, remap = false)
abstract class RiptidePose {
    @Redirect(method = "submitArmWithItem", require = 0, at = @At(value = "FIELD",
        target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isAutoSpinAttack:Z"))
    private boolean plusOnly$spin(AvatarRenderState avatar, PlayerRenderState player,
            FirstPersonHandsAndItemsRenderState hands, float partialTick, float pitch, InteractionHand side,
            float swing, ItemStack held, float equip, PoseStack pose, SubmitNodeCollector output, int light) {
        return avatar.isAutoSpinAttack && !(held.getItem() instanceof ShieldItem);
    }
}
