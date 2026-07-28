package me.andrew.gravitychanger.mixin;

import me.andrew.gravitychanger.rotation.RotationManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.ActionResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(
            method = "place",
            at = @At("RETURN")
    )
    private void inject_place(ItemPlacementContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (cir.getReturnValue().isAccepted()) {
            PlayerEntity player = context.getPlayer();
            if (player != null && !player.world.isClient()) {
                RotationManager.onBlockPlaced(player);
            }
        }
    }
}
