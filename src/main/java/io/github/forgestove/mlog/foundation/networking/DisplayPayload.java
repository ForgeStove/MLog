package io.github.forgestove.mlog.foundation.networking;
import io.github.forgestove.mlog.content.processor.logic.DrawCmd;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;
/** 仅含本次 flush 的命令，画布内容留存于客户端。 */
public record DisplayPayload(BlockPos pos, List<DrawCmd> commands) implements CustomPacketPayload {
	public static final Type<DisplayPayload> TYPE = new Type<>(Mods.mlog.rl("display"));
	public static final StreamCodec<RegistryFriendlyByteBuf, DisplayPayload> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		DisplayPayload::pos,
		DrawCmd.LIST_CODEC,
		DisplayPayload::commands,
		DisplayPayload::new
	);
	@Override
	public Type<DisplayPayload> type() {
		return TYPE;
	}
}
