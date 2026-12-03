package io.github.forgestove.mlog.foundation.networking;
import io.github.forgestove.mlog.content.processor.logic.DrawCmd;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;
public record DisplayBatchPayload(List<Entry> entries) implements CustomPacketPayload {
	public static final Type<DisplayBatchPayload> TYPE = new Type<>(Mods.mlog.rl("display_batch"));
	public static final StreamCodec<RegistryFriendlyByteBuf, Entry> ENTRY_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		Entry::pos,
		DrawCmd.LIST_CODEC,
		Entry::commands,
		Entry::new
	);
	public static final StreamCodec<RegistryFriendlyByteBuf, DisplayBatchPayload> STREAM_CODEC = StreamCodec.composite(
		ENTRY_CODEC.apply(
			ByteBufCodecs.list(4096)), DisplayBatchPayload::entries, DisplayBatchPayload::new
	);
	@Override
	public Type<DisplayBatchPayload> type() {
		return TYPE;
	}
	public record Entry(BlockPos pos, List<DrawCmd> commands) {}
}
