package io.github.forgestove.mlog.content.processor;
import io.github.forgestove.mlog.foundation.networking.LogicVarsPayload;
import io.github.forgestove.mlog.foundation.registration.MLogBlocks;
import io.github.forgestove.mlog.foundation.registration.MLogMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
public class ProcessorMenu extends AbstractContainerMenu {
	private static final int SYNC_INTERVAL = 5;
	private final BlockPos pos;
	private final Level level;
	private final Player owner;
	private int syncTimer;
	/** 内容未变时不再构造快照。 */
	private @Nullable List<Object> lastKeys;
	public ProcessorMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
		this(id, inventory, buf.readBlockPos());
	}
	public ProcessorMenu(int id, Inventory inventory, BlockPos pos) {
		super(MLogMenus.PROCESSOR.get(), id);
		this.pos = pos;
		level = inventory.player.level();
		owner = inventory.player;
	}
	public BlockPos getPos() {
		return pos;
	}
	@Override
	public void broadcastChanges() {
		super.broadcastChanges();
		if (level.isClientSide || --syncTimer > 0) return;
		syncTimer = SYNC_INTERVAL;
		if (!(owner instanceof ServerPlayer serverPlayer)) return;
		var be = getBlockEntity();
		if (be == null) return;
		// 先比较键再构造，键按原始值取，省去未变时的格式化与快照分配。
		var keys = be.buildVarKeys();
		if (keys.equals(lastKeys)) return;
		lastKeys = keys;
		PacketDistributor.sendToPlayer(serverPlayer, new LogicVarsPayload(pos, be.buildVarSnapshot()));
	}
	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}
	@Override
	public boolean stillValid(Player player) {
		var access = ContainerLevelAccess.create(level, pos);
		return stillValid(access, player, MLogBlocks.MICRO_PROCESSOR.get()) || stillValid(access, player,
			MLogBlocks.WORLD_PROCESSOR.get());
	}
	public @Nullable AbstractProcessorBlockEntity getBlockEntity() {
		return level.getBlockEntity(pos) instanceof AbstractProcessorBlockEntity be ? be : null;
	}
}
