package io.github.forgestove.mlog.foundation.networking;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
public record CodeUpdatePayload(BlockPos pos, String code) implements CustomPacketPayload {
	public static final Type<CodeUpdatePayload> TYPE = new Type<>(Mods.mlog.rl("code_update"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CodeUpdatePayload> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		CodeUpdatePayload::pos,
		ByteBufCodecs.STRING_UTF8,
		CodeUpdatePayload::code,
		CodeUpdatePayload::new
	);
	@Override
	public Type<CodeUpdatePayload> type() {
		return TYPE;
	}
}
