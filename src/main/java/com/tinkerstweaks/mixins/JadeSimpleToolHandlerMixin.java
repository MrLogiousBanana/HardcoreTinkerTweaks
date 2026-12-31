package com.tinkerstweaks.mixins;

import com.tinkerstweaks.compat.JadeCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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

    @Shadow @Final private String name;
    @Shadow public abstract boolean matchesBlock(BlockState state);

    @Inject(method = "test", at = @At("HEAD"), cancellable = true, require = 0)
    private void onTest(BlockState state, Level level, BlockPos pos, CallbackInfoReturnable<ItemStack> cir) {
        if ("pickaxe".equals(this.name) && this.matchesBlock(state)) {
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
