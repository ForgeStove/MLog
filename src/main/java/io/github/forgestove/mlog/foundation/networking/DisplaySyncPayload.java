package io.github.forgestove.mlog.foundation.networking;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
/** 客户端画布首次创建时请求服务端重发该格所在显示组已发出的命令。 */
public record DisplaySyncPayload(BlockPos pos) implements CustomPacketPayload {
	public static final Type<DisplaySyncPayload> TYPE = new Type<>(Mods.mlog.rl("display_sync"));
	public static final StreamCodec<RegistryFriendlyByteBuf, DisplaySyncPayload> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		DisplaySyncPayload::pos,
		DisplaySyncPayload::new
	);
	@Override
	public Type<DisplaySyncPayload> type() {
		return TYPE;
	}
}
