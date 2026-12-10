package mcjty.lib.compat.rrv.mixin;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe;
import cc.cassian.rrv.client.util.RRVClientUtil;
import cc.cassian.rrv.common.builtin.crafting.CraftingClientRecipe;
import cc.cassian.rrv.common.recipe.inventory.RecipeViewMenu;
import cc.cassian.rrv.common.recipe.inventory.RecipeViewScreen;
import mcjty.lib.compat.rrv.RrvCraftingTransfer;
import mcjty.lib.varia.ItemStackList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = RecipeViewScreen.class, remap = false)
public abstract class RrvRecipeScreenMixin extends Screen {

    @Unique
    private final List<Button> mcjtylib$copyButtons = new ArrayList<>();

    protected RrvRecipeScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "checkGui", at = @At("TAIL"))
    private void mcjtylib$addRecipeCopyButtons(CallbackInfo callback) {
        mcjtylib$copyButtons.forEach(this::removeWidget);
        mcjtylib$copyButtons.clear();
        RecipeViewScreen screen = (RecipeViewScreen) (Object) this;
        RecipeViewMenu menu = screen.getMenu();
        var transfer = RrvCraftingTransfer.getGhostTransfer(menu.getParentScreen());
        if (transfer == null) {
            return;
        }
        List<ReliableClientRecipe> recipes = menu.getCurrentDisplay();
        for (int i = 0; i < recipes.size(); i++) {
            if (!(recipes.get(i) instanceof CraftingClientRecipe recipe)) {
                continue;
            }
            if (i < screen.transferButtons.size()) {
                screen.transferButtons.get(i).visible = false;
            }
            var type = recipe.getType();
            var position = new RecipeViewMenu.DisplayInfo(screen.getLeftPos() + menu.guiOffsetLeft(),
                    screen.getTopPos() + menu.guiOffsetTop(i), type.getDisplayWidth(), type.getDisplayHeight());
            var buttonPosition = type.placeRecipeTransferButton(position);
            if (!buttonPosition.visible()) {
                continue;
            }
            List<Slot> slots = menu.getSlotsByRecipe().get(i);
            Button button = Button.builder(Component.literal("+"), pressed -> {
                ItemStackList stacks = ItemStackList.create(10);
                for (Slot slot : slots) {
                    int index = slot.getContainerSlot();
                    stacks.set(index == 9 ? 0 : index + 1, slot.getItem().copy());
                }
                if (!stacks.getFirst().isEmpty()) {
                    transfer.accept(stacks);
                    RRVClientUtil.setScreen(menu.getParentScreen());
                }
            }).bounds(buttonPosition.x(), buttonPosition.y(), 12, 12)
                    .tooltip(Tooltip.create(Component.translatable("mcjtylib.rrv.copy_recipe"))).build();
            mcjtylib$copyButtons.add(addRenderableWidget(button));
        }
    }
}
