package io.github.forgestove.mlog.content.processor.logic;
import io.github.forgestove.mlog.foundation.utility.MLogLang;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
/**
 * 内置变量表，既是 {@link LAssembler} 编译时查的常量表，也是内置变量界面上的文档。
 * 随世界变化的值在各处理器间共享同一 {@link LVar}，由 {@link #update} 每 tick 刷新。
 * 地图尺寸（{@code @mapw} / {@code @maph}）无对应概念，不保留。
 */
public class GlobalVars {
	/** 界面上的分组和条目按这个顺序显示。 */
	public static final List<Entry> ENTRIES = List.of(
		Entry.section("sectionProcessor"),
		Entry.var("@this"),
		Entry.var("@thisx"),
		Entry.var("@thisy"),
		Entry.var("@thisz"),
		Entry.var("@links"),
		Entry.var("@ipt"),
		Entry.var("@counter"),
		Entry.section("sectionGeneral"),
		Entry.var("true"),
		Entry.var("false"),
		Entry.var("null"),
		// message 的等待标记，成功变量填它时挂起处理器，直到上一条消息显示结束
		Entry.var("@wait"),
		Entry.var("@pi"),
		Entry.var("@e"),
		Entry.var("@degToRad"),
		Entry.var("@radToDeg"),
		// 注册表大小，lookup 的编号范围即由其给定
		Entry.var("@blockCount"),
		Entry.var("@itemCount"),
		Entry.var("@fluidCount"),
		Entry.var("@unitCount"),
		Entry.section("sectionTime"),
		Entry.var("@time"),
		Entry.var("@tick"),
		Entry.var("@second"),
		Entry.var("@minute")
	);
	private static final Map<String, LVar> VARS = build();
	/** 上次刷新所依据的游戏刻，用于跳过同一刻的重复刷新。 */
	private static long lastTick = Long.MIN_VALUE;
	private static Map<String, LVar> build() {
		var map = new LinkedHashMap<String, LVar>();
		map.put("true", constant("true", 1));
		map.put("false", constant("false", 0));
		map.put("null", constantNull());
		// 常量标记，写入不会生效
		map.put("@wait", constantNull());
		map.put("@pi", constant("@pi", Math.PI));
		map.put("@e", constant("@e", Math.E));
		map.put("@degToRad", constant("@degToRad", Math.PI / 180));
		map.put("@radToDeg", constant("@radToDeg", 180 / Math.PI));
		map.put("@blockCount", constant("@blockCount", BuiltInRegistries.BLOCK.size()));
		map.put("@itemCount", constant("@itemCount", BuiltInRegistries.ITEM.size()));
		map.put("@fluidCount", constant("@fluidCount", BuiltInRegistries.FLUID.size()));
		map.put("@unitCount", constant("@unitCount", BuiltInRegistries.ENTITY_TYPE.size()));
		// 时间类的值随世界变化，先占位，由 update 刷新
		map.put("@time", constant("@time"));
		map.put("@tick", constant("@tick"));
		map.put("@second", constant("@second"));
		map.put("@minute", constant("@minute"));
		return Collections.unmodifiableMap(map);
	}
	private static LVar constant(String name, double value) {
		var var = new LVar(name);
		var.constant = true;
		var.numval = value;
		return var;
	}
	/** {@code null} 常量的值为空对象，以便与数值 0 区分。 */
	private static LVar constantNull() {
		var var = new LVar("null");
		var.constant = true;
		var.isobj = true;
		return var;
	}
	private static LVar constant(String name) {
		return constant(name, 0);
	}
	public static @Nullable LVar get(String name) {
		return VARS.get(name);
	}
	/**
	 * 刷新随世界变化的变量，处理器的 tick 里调用。
	 * 该处直接写 {@code numval}，跳过 {@link LVar#setnum} 对常量的写保护。
	 */
	public static void update(Level level) {
		var tick = level.getGameTime();
		if (tick == lastTick) return;
		lastTick = tick;
		VARS.get("@tick").numval = tick;
		VARS.get("@time").numval = tick * 50D;
		VARS.get("@second").numval = tick / 20D;
		VARS.get("@minute").numval = tick / 1200D;
	}
	public record Entry(String name, boolean section) {
		static Entry section(String name) {
			return new Entry(name, true);
		}
		static Entry var(String name) {
			return new Entry(name, false);
		}
		public String descKey() {
			return MLogLang.key("global." + name);
		}
	}
}
