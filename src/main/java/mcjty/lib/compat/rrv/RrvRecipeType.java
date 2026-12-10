package mcjty.lib.compat.rrv;

import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;

public record RrvRecipeType(Identifier id, Component title, int width, int height,
                            ItemLike icon, List<ItemLike> workstations) implements ReliableClientRecipeType {

    @Override
    public Identifier getId() {
        return id;
    }

    @Override
    public Component getDisplayName() {
        return title;
    }

    @Override
    public int getDisplayWidth() {
        return width;
    }

    @Override
    public int getDisplayHeight() {
        return height;
    }

    @Override
    public Identifier getGuiTexture() {
        return null;
    }

    @Override
    public ItemStack getIcon() {
        return new ItemStack(icon);
    }

    @Override
    public List<ItemStack> getCraftReferences() {
        return workstations.stream().map(ItemStack::new).toList();
    }
}
