package io.github.forgestove.mlog.foundation.networking;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
/** 服务端查不到是否已有音乐在播，要由客户端判断。 */
public record MusicPayload(Optional<ResourceLocation> sound, boolean interrupt) implements CustomPacketPayload {
	public static final Type<MusicPayload> TYPE = new Type<>(Mods.mlog.rl("music"));
	public static final StreamCodec<RegistryFriendlyByteBuf, MusicPayload> STREAM_CODEC = StreamCodec.of(
		(buf, payload) -> {
			buf.writeBoolean(payload.sound().isPresent());
			payload.sound().ifPresent(buf::writeResourceLocation);
			buf.writeBoolean(payload.interrupt());
		}, buf -> {
			var sound = buf.readBoolean() ? Optional.of(buf.readResourceLocation()) : Optional.<ResourceLocation>empty();
			return new MusicPayload(sound, buf.readBoolean());
		}
	);
	@Override
	public Type<MusicPayload> type() {
		return TYPE;
	}
}
