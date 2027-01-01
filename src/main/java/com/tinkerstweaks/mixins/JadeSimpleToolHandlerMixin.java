package com.tinkerstweaks.mixins;

import com.tinkerstweaks.compat.JadeCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "snownee.jade.addon.harvest.SimpleToolHandler", remap = false)
public abstract class JadeSimpleToolHandlerMixin {

    @Shadow @Final private ResourceLocation uid;

    @Inject(
        method = "test(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void onTest(BlockState state, CallbackInfoReturnable<ItemStack> cir) {
        if (this.uid != null && "pickaxe".equals(this.uid.getPath()) && state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            List<ItemStack> pickaxes = JadeCompat.getProgressionPickaxes();
            for (ItemStack pick : pickaxes) {
                if (pick.isCorrectToolForDrops(state)) {
                    cir.setReturnValue(pick);
                    return;
                }
            }
        }
    }
}
