package io.github.forgestove.mlog.foundation.networking;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
/** {@code remove} 为 {@code true} 时断开链接。 */
public record LinkPayload(BlockPos pos, BlockPos target, boolean remove) implements CustomPacketPayload {
	public static final Type<LinkPayload> TYPE = new Type<>(Mods.mlog.rl("link"));
	public static final StreamCodec<RegistryFriendlyByteBuf, LinkPayload> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		LinkPayload::pos,
		BlockPos.STREAM_CODEC,
		LinkPayload::target,
		ByteBufCodecs.BOOL,
		LinkPayload::remove,
		LinkPayload::new
	);
	@Override
	public Type<LinkPayload> type() {
		return TYPE;
	}
}
