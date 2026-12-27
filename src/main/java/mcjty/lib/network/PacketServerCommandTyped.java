package mcjty.lib.network;

import mcjty.lib.McJtyLib;
import mcjty.lib.container.GenericContainer;
import mcjty.lib.tileentity.GenericTileEntity;
import mcjty.lib.typed.TypedMap;
import mcjty.lib.varia.LevelTools;
import mcjty.lib.varia.Logging;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A machine command for the sender's open menu or an explicitly supported in-world interaction.
 */
public record PacketServerCommandTyped(BlockPos pos, ResourceKey<Level> dimensionId, String command, TypedMap params) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(McJtyLib.MODID, "servercommandtyped");

    public static PacketServerCommandTyped create(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        ResourceKey<Level> dimensionId;
        if (buf.readBoolean()) {
            dimensionId = LevelTools.getId(buf.readResourceLocation());
        } else {
            dimensionId = null;
        }
        String command = buf.readUtf(32767);
        TypedMap params = TypedMapTools.readArguments(buf);
        return new PacketServerCommandTyped(pos, dimensionId, command, params);
    }

    public static PacketServerCommandTyped create(BlockPos blockPos, ResourceKey<Level> dimension, String command, TypedMap params) {
        return new PacketServerCommandTyped(blockPos, dimension, command, params);
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        if (dimensionId != null) {
            buf.writeBoolean(true);
            buf.writeResourceLocation(dimensionId.location());
        } else {
            buf.writeBoolean(false);
        }
        buf.writeUtf(command);
        TypedMapTools.writeArguments(buf, params);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public void handle(PlayPayloadContext ctx) {
        ctx.workHandler().submitAsync(() -> ctx.player().ifPresent(this::execute));
    }

    private void execute(Player player) {
        if (!(player instanceof ServerPlayer) || !player.isAlive() || player.isSpectator()) {
            return;
        }

        // Only a server-opened menu can authorize a different level (e.g. a linked tablet).
        Level world = player.level();
        GenericTileEntity target;
        if (player.containerMenu instanceof GenericContainer menu) {
            target = menu.getTe();
            if (menu.getPlayer() != player || target == null || !pos.equals(menu.getPos())) {
                return;
            }
            world = target.getLevel();
            if (world == null || target.isRemoved() || !world.hasChunkAt(pos)
                    || world.getBlockEntity(pos) != target || !menu.stillValid(player)) {
                return;
            }
        } else if (player.containerMenu == player.inventoryMenu && world.hasChunkAt(pos)
                && world.getBlockEntity(pos) instanceof GenericTileEntity machine
                && !machine.isRemoved() && machine.canExecuteWithoutMenu(command, player, params)) {
            target = machine;
        } else {
            return;
        }

        if (!world.dimension().equals(dimensionId == null ? player.level().dimension() : dimensionId)) {
            return;
        }
        if (!target.executeServerCommand(command, player, params)) {
            Logging.log("Command " + command + " was not handled!");
        }
    }
}
