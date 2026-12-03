package io.github.forgestove.mlog.foundation.networking;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
/** 代码、链接与 {@code print} 输出随方块实体同步，不在此重复传输。 */
public record LogicVarsPayload(BlockPos pos, CompoundTag vars) implements CustomPacketPayload {
	public static final Type<LogicVarsPayload> TYPE = new Type<>(Mods.mlog.rl("logic_vars"));
	public static final StreamCodec<RegistryFriendlyByteBuf, LogicVarsPayload> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC,
		LogicVarsPayload::pos,
		ByteBufCodecs.TRUSTED_COMPOUND_TAG,
		LogicVarsPayload::vars,
		LogicVarsPayload::new
	);
	@Override
	public Type<LogicVarsPayload> type() {
		return TYPE;
	}
}
