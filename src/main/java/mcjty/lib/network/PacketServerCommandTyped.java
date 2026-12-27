package mcjty.lib.network;

import mcjty.lib.McJtyLib;
import mcjty.lib.container.GenericContainer;
import mcjty.lib.tileentity.GenericTileEntity;
import mcjty.lib.typed.TypedMap;
import mcjty.lib.varia.Logging;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/**
 * A machine command for the sender's open menu or an explicitly supported in-world interaction.
 */
public record PacketServerCommandTyped(BlockPos pos, ResourceKey<Level> dimensionId, String command, TypedMap params) implements CustomPacketPayload {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(McJtyLib.MODID, "servercommandtyped");
    public static final CustomPacketPayload.Type<PacketServerCommandTyped> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, PacketServerCommandTyped> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, PacketServerCommandTyped::pos,
            ResourceKey.streamCodec(Registries.DIMENSION).apply(ByteBufCodecs::optional), s -> Optional.ofNullable(s.dimensionId),
            ByteBufCodecs.STRING_UTF8, PacketServerCommandTyped::command,
            TypedMap.STREAM_CODEC, PacketServerCommandTyped::params,
            PacketServerCommandTyped::new
    );

    private PacketServerCommandTyped(BlockPos pos, Optional<ResourceKey<Level>> dimensionId, String command, TypedMap params) {
        this(pos, dimensionId.orElse(null), command, params);
    }

    public static PacketServerCommandTyped create(BlockPos blockPos, ResourceKey<Level> dimension, String command, TypedMap params) {
        return new PacketServerCommandTyped(blockPos, dimension, command, params);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> execute(ctx.player()));
    }

    private void execute(Player player) {
        if (!(player instanceof ServerPlayer) || !player.isAlive() || player.isSpectator()) {
            return;
        }

        // Only a server-opened menu can authorize a different level (e.g. a linked tablet).
        Level world = player.level();
        GenericTileEntity target;
        if (player.containerMenu instanceof GenericContainer menu) {
            target = menu.getBe();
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
