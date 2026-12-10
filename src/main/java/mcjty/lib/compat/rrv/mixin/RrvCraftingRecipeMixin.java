package mcjty.lib.compat.rrv.mixin;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe.RecipeTransferMap;
import cc.cassian.rrv.common.builtin.crafting.CraftingClientRecipe;
import mcjty.lib.compat.rrv.RrvCraftingTransfer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

// RRV 9 has no registration hook for transferring its built-in crafting recipes to another screen.
@Mixin(value = CraftingClientRecipe.class, remap = false)
public abstract class RrvCraftingRecipeMixin {

    @Inject(method = "getTransferClasses", at = @At("RETURN"), cancellable = true)
    private void mcjtylib$addCraftingScreens(CallbackInfoReturnable<List<Class<? extends AbstractContainerScreen<?>>>> callback) {
        List<Class<? extends AbstractContainerScreen<?>>> screens = new ArrayList<>(callback.getReturnValue());
        screens.addAll(RrvCraftingTransfer.getCraftingScreens());
        callback.setReturnValue(screens);
    }

    @Inject(method = "canTransferToScreen", at = @At("HEAD"), cancellable = true)
    private void mcjtylib$allowCraftingScreens(AbstractContainerScreen<?> screen, CallbackInfoReturnable<Boolean> callback) {
        if (RrvCraftingTransfer.getCraftingGridStart(screen) != null) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "mapRecipeItems", at = @At("HEAD"), cancellable = true)
    private void mcjtylib$mapCraftingGrid(RecipeTransferMap map, AbstractContainerScreen<?> screen, CallbackInfo callback) {
        Integer firstSlot = RrvCraftingTransfer.getCraftingGridStart(screen);
        if (firstSlot != null) {
            RrvCraftingTransfer.linkGrid(map, firstSlot, 9);
            callback.cancel();
        }
    }
}
