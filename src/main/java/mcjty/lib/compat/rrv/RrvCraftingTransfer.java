package mcjty.lib.compat.rrv;

import cc.cassian.rrv.api.recipe.ReliableClientRecipe.RecipeTransferMap;
import mcjty.lib.container.GenericContainer;
import mcjty.lib.varia.ItemStackList;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class RrvCraftingTransfer {

    private static final Map<Class<? extends GenericContainer>, GhostTransfer> GHOST_TRANSFERS = new HashMap<>();
    private static final Map<Class<? extends AbstractContainerScreen<?>>, Integer> CRAFTING_GRIDS = new HashMap<>();

    private RrvCraftingTransfer() {
    }

    public static void registerGhostTransfer(Class<? extends GenericContainer> menuClass, CustomPacketPayload.Type<?> packet,
                                             BiConsumer<GenericContainer, ItemStackList> transfer) {
        GHOST_TRANSFERS.put(menuClass, new GhostTransfer(packet, transfer));
    }

    public static void registerCraftingGrid(Class<? extends AbstractContainerScreen<?>> screen, int firstSlot) {
        CRAFTING_GRIDS.put(screen, firstSlot);
    }

    public static Consumer<ItemStackList> getGhostTransfer(Screen screen) {
        if (screen instanceof AbstractContainerScreen<?> containerScreen && containerScreen.getMenu() instanceof GenericContainer menu) {
            GhostTransfer transfer = GHOST_TRANSFERS.get(menu.getClass());
            if (transfer != null && ClientPlayNetworking.canSend(transfer.packet())) {
                return stacks -> transfer.send().accept(menu, stacks);
            }
        }
        return null;
    }

    public static Collection<Class<? extends AbstractContainerScreen<?>>> getCraftingScreens() {
        return CRAFTING_GRIDS.keySet();
    }

    public static Integer getCraftingGridStart(AbstractContainerScreen<?> screen) {
        return CRAFTING_GRIDS.get(screen.getClass());
    }

    public static void linkGrid(RecipeTransferMap map, int firstSlot, int size) {
        for (int slot = 0; slot < size; slot++) {
            map.linkSlots(slot, firstSlot + slot);
        }
    }

    private record GhostTransfer(CustomPacketPayload.Type<?> packet, BiConsumer<GenericContainer, ItemStackList> send) {
    }
}
