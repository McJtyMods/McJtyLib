package mcjty.lib.container;

import mcjty.lib.tileentity.GenericTileEntity;
import mcjty.lib.varia.TriConsumer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import mcjty.lib.varia.InventoryTools;

import javax.annotation.Nonnull;

public class CraftingSlot extends ResourceHandlerSlot {
    private final GenericTileEntity te;
    private final Player player;
    private TriConsumer<BlockEntity, Player, ItemStack> onCraft = (container, playerEntity, stack) -> {};
    private int removeCount;

    public CraftingSlot(Player playerEntity, ResourceHandler<ItemResource> inventory, GenericTileEntity te, int index, int x, int y) {
        super(inventory, InventoryTools.modifier(inventory), index, x, y, net.minecraft.world.inventory.Slot.Section.RESULT);
        this.te = te;
        this.player = playerEntity;
    }

    public CraftingSlot onCraft(TriConsumer<BlockEntity, Player, ItemStack> onCraft) {
        this.onCraft = onCraft;
        return this;
    }

    public TriConsumer<BlockEntity, Player, ItemStack> getOnCraft() {
        return onCraft;
    }

    @Override
    @Nonnull
    public ItemStack remove(int amount) {
        if (this.hasItem()) {
            this.removeCount += Math.min(amount, this.getItem().getCount());
        }
        return super.remove(amount);
    }

    @Override
    protected void setStackCopy(@Nonnull ItemStack stack) {
        if (te != null) {
            te.onSlotChanged(getSlotIndex(), stack);
        }
        super.setStackCopy(stack);
    }

    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        return false;
    }

    @Override
    public void onTake(@Nonnull Player thePlayer, @Nonnull ItemStack stack) {
        this.checkTakeAchievements(stack);
        super.onTake(thePlayer, stack);
    }

    @Override
    protected void onQuickCraft(@Nonnull ItemStack stack, int amount) {
        this.removeCount += amount;
        this.checkTakeAchievements(stack);
    }

    /**
     * the itemStack passed in is the output - ie, iron ingots, and pickaxes, not ore and wood.
     */
    @Override
    protected void checkTakeAchievements(ItemStack stack) {
        stack.onCraftedBy(player, this.removeCount);
        onCraft.accept(te, player, stack);

        this.removeCount = 0;
        EventHooks.firePlayerSmeltedEvent(this.player, stack, this.removeCount);
    }
}
