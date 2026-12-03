package io.github.forgestove.mlog.infrastructure.rule;
import io.github.forgestove.mlog.foundation.utility.MLogLang;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Objects;
/** 规则存于主世界的存档数据，不随维度切换。 */
public class MLogRules extends SavedData {
	private static final String ID = "mlog_rules";
	private static final Factory<MLogRules> FACTORY = new Factory<>(MLogRules::new, MLogRules::load);
	private static @Nullable MinecraftServer cachedServer;
	private static @Nullable MLogRules cached;
	private final EnumMap<Rule, Boolean> values = new EnumMap<>(Rule.class);
	private static MLogRules load(CompoundTag tag, Provider registries) {
		var rules = new MLogRules();
		for (var rule : Rule.values()) if (tag.contains(rule.name())) rules.values.put(rule, tag.getBoolean(rule.name()));
		return rules;
	}
	public static MLogRules get(MinecraftServer server) {
		// 同一服务器只持有一份规则表，按引用判等即可
		if (server != cachedServer) {
			cachedServer = server;
			cached = server.overworld().getDataStorage().computeIfAbsent(FACTORY, ID);
		}
		return Objects.requireNonNull(cached);
	}
	public void set(Rule rule, boolean value) {
		values.put(rule, value);
		setDirty();
	}
	@Override
	public @NotNull CompoundTag save(@NotNull CompoundTag tag, @NotNull Provider registries) {
		for (var rule : Rule.values()) tag.putBoolean(rule.name(), get(rule));
		return tag;
	}
	public boolean get(Rule rule) {
		return values.getOrDefault(rule, false);
	}
	/** 可开关的规则，名称即 {@code /mlog gamerule} 的参数名，默认全部关闭。 */
	public enum Rule {
		disableMicroProcessor,
		disableWorldProcessor,
		;
		/** 名称无法识别时返回 {@code null}。 */
		public static Rule byName(String name) {
			for (var rule : values()) if (rule.name().equals(name)) return rule;
			return null;
		}
		public String key() {
			return MLogLang.key("command.gamerule." + name());
		}
	}
}
