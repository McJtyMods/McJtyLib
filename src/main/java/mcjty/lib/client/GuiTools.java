package mcjty.lib.client;

import mcjty.lib.api.container.CapabilityContainerProvider;
import mcjty.lib.varia.ComponentFactory;
import mcjty.lib.varia.LevelTools;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nonnull;
import org.jspecify.annotations.Nullable;
import java.util.function.Function;

public class GuiTools {

    public static int getRelativeX(Screen gui) {
        Minecraft mc = Minecraft.getInstance();
        int mainWidth = mc.getWindow().getScreenWidth();
        if (mainWidth <= 0) {
            // Safety
            return 0;
        }

        MouseHandler mouse = mc.mouseHandler;
        return (int) mouse.getScaledXPos(mc.getWindow());
    }

    public static int getRelativeY(Screen gui) {
        Minecraft mc = Minecraft.getInstance();
        int mainHeight = mc.getWindow().getScreenHeight();
        if (mainHeight <= 0) {
            // Safety
            return 0;
        }

        MouseHandler mouse = mc.mouseHandler;
        return (int) mouse.getScaledYPos(mc.getWindow());
    }

    public static boolean openRemoteGui(@Nonnull Player player, @Nullable ResourceKey<Level> dimensionType, @Nonnull BlockPos pos) {
        return openRemoteGui(player, dimensionType, pos,
                te -> new MenuProvider() {
                    @Nonnull
                    @Override
                    public Component getDisplayName() {
                        return ComponentFactory.literal("Remote Gui");
                    }

                    @Nullable
                    @Override
                    public AbstractContainerMenu createMenu(int id, @Nonnull Inventory inventory, @Nonnull Player player) {
                        MenuProvider h = te.getLevel().getCapability(CapabilityContainerProvider.CONTAINER_PROVIDER_CAPABILITY, te.getBlockPos(), null);
                        if (h != null) {
                            return h.createMenu(id, inventory, player);
                        } else {
                            return null;
                        }
                    }
                });
    }

    public static boolean openRemoteGui(@Nonnull Player player, @Nullable ResourceKey<Level> dimensionType, @Nonnull BlockPos pos,
                                        Function<BlockEntity, MenuProvider> provider) {
        if (dimensionType == null) {
            dimensionType = player.level().dimension();
        }
        Level world = LevelTools.getLevel(player.level(), dimensionType);
        if (!LevelTools.isLoaded(world, pos)) {
            player.sendSystemMessage(ComponentFactory.literal(ChatFormatting.RED + "Position is not loaded!"));
            return false;
        }
        BlockEntity te = world.getBlockEntity(pos);
        if (te == null) {
            player.sendSystemMessage(ComponentFactory.literal(ChatFormatting.RED + "Tile entity is missing!"));
            return false;
        }

        CompoundTag written = te.saveWithoutMetadata(world.registryAccess());

        MenuProvider baseProvider = provider.apply(te);
        final ResourceKey<Level> finalDim = world.dimension();
        player.openMenu(new MenuProvider() {
            @Override
            public void writeClientSideData(net.minecraft.server.level.ServerPlayer sp, AbstractContainerMenu menu, net.minecraft.network.RegistryFriendlyByteBuf buf) {
                buf.writeBlockPos(pos);
                buf.writeIdentifier(finalDim.identifier());
                buf.writeNbt(written);
            }

            @Nonnull
            @Override
            public Component getDisplayName() {
                return baseProvider.getDisplayName();
            }

            @Nullable
            @Override
            public AbstractContainerMenu createMenu(int id, @Nonnull Inventory inventory, @Nonnull Player p) {
                return baseProvider.createMenu(id, inventory, p);
            }
        });
        return true;
    }

}
