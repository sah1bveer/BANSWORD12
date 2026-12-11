package com.bansword.mixin;

import com.bansword.Config;
import com.bansword.Items;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fabric API has no anvil event, so we hook AnvilMenu.createResult.
 * Slot 0 = left input (sword), slot 1 = right input (heads), slot 2 = output.
 * Vanilla's onTake already shrinks the right slot by repairItemCountCost, which we set to the head count.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {

    @Shadow
    private int repairItemCountCost;

    @Shadow
    @Final
    private DataSlot cost;

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void bansword$forge(CallbackInfo ci) {
        AbstractContainerMenu self = (AbstractContainerMenu) (Object) this;
        ItemStack left = self.getSlot(0).getItem();
        ItemStack right = self.getSlot(1).getItem();

        ItemStack result = Items.tryForge(left, right);
        if (result == null) return; // not our recipe, let vanilla handle it

        self.getSlot(2).set(result);
        this.cost.set(Config.get().anvilLevelCost);
        this.repairItemCountCost = Config.get().headsRequired;
        self.broadcastChanges();
        ci.cancel();
    }
}
