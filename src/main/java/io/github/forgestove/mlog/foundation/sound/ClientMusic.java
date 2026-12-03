package io.github.forgestove.mlog.foundation.sound;
import io.github.forgestove.mlog.foundation.networking.MusicPayload;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

import java.util.HashSet;
import java.util.Set;
/**
 * 音乐播放的客户端入口。
 * 原版 MusicManager 的曲目同样经过此处，可用于判断是否已有音乐播放。
 */
public class ClientMusic {
	/** 正在播放的声音实例，包括原版和其他模组的曲目。 */
	private static final Set<SoundInstance> PLAYING = new HashSet<>();
	public static void onPlaySound(PlaySoundEvent event) {
		var sound = event.getSound();
		if (sound != null && sound.getSource() == SoundSource.MUSIC) PLAYING.add(sound);
	}
	public static void onClientTick(Post ignoredEvent) {
		if (PLAYING.isEmpty()) return;
		var manager = ClientUtil.mc.getSoundManager();
		PLAYING.removeIf(sound -> !manager.isActive(sound));
	}
	public static void apply(MusicPayload payload) {
		var manager = ClientUtil.mc.getSoundManager();
		var id = payload.sound().orElse(null);
		// 同一首仍在播放时忽略中断请求，避免脚本每 tick 调用时反复停止并重建音频流
		var playing = id != null && PLAYING.stream().anyMatch(sound -> id.equals(sound.getLocation()));
		if (payload.interrupt()) {
			if (playing) return;
			manager.stop(null, SoundSource.MUSIC);
			PLAYING.clear();
		} else if (!PLAYING.isEmpty()) return;
		if (id == null) return;
		var event = BuiltInRegistries.SOUND_EVENT.get(id);
		if (event == null) return;
		manager.play(SimpleSoundInstance.forMusic(event));
	}
}
