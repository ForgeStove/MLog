package io.github.forgestove.mlog.content.processor.logic;
import io.github.forgestove.mlog.content.processor.logic.Table.OptionGroup;
import io.github.forgestove.mlog.foundation.utility.MLogLang;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
/** 参数区的元素声明，界面层据此创建控件。 */
public sealed interface Param {
	record Label(String text, boolean literal, String token, boolean tipped) implements Param {
		public static Label text(String text) {
			return new Label(text, true, text, true);
		}
		public static Label token(String token) {
			return new Label(MLogLang.key(MLogStatement.TOKEN_KEY_PREFIX + token), false, token, true);
		}
	}
	record Field(Supplier<String> get, Consumer<String> set, int width) implements Param {}
	record Color(Supplier<String> get, Consumer<String> set, int width) implements Param {}
	record Effect(Supplier<String> get, Consumer<String> set, int width) implements Param {}
	record Option(
		Supplier<String> get,
		Consumer<String> set,
		Supplier<List<String>> options,
		@Nullable Function<String, String> display,
		@Nullable Function<String, String> tipKey,
		int width,
		int cols,
		boolean search
	) implements Param {
		public Option(
			Supplier<String> get,
			Consumer<String> set,
			Supplier<List<String>> options,
			@Nullable Function<String, String> display,
			int width,
			int cols
		) {
			this(get, set, options, display, null, width, cols, false);
		}
	}
	record Select(
		Supplier<String> get,
		Consumer<String> set,
		List<OptionGroup> groups,
		List<OptionGroup> sideGroups,
		@Nullable Function<String, String> display,
		int width,
		boolean sidebar,
		boolean preview
	) implements Param {
		public Select(
			Supplier<String> get,
			Consumer<String> set,
			List<OptionGroup> groups,
			@Nullable Function<String, String> display,
			int width
		) {
			this(get, set, groups, List.of(), display, width, false, false);
		}
		public Select(
			Supplier<String> get,
			Consumer<String> set,
			List<OptionGroup> groups,
			@Nullable Function<String, String> display,
			int width,
			boolean sidebar,
			boolean preview
		) {
			this(get, set, groups, List.of(), display, width, sidebar, preview);
		}
		public Select(
			Supplier<String> get,
			Consumer<String> set,
			List<OptionGroup> groups,
			List<OptionGroup> sideGroups,
			@Nullable Function<String, String> display,
			int width
		) {
			this(get, set, groups, sideGroups, display, width, false, false);
		}
	}
	record GroupedOption(
		Supplier<String> get,
		Consumer<String> set,
		List<OptionGroup> groups,
		@Nullable Function<String, String> display,
		int width,
		boolean sidebar,
		boolean preview
	) implements Param {}
	record UnitTypes(Supplier<String> get, Consumer<String> set, int width, int cols) implements Param {}
	record Node(Supplier<MLogStatement> get, Consumer<MLogStatement> set) implements Param {}
	record Spacer() implements Param {
		public static final Spacer INSTANCE = new Spacer();
	}
}
