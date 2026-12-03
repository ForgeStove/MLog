package io.github.forgestove.mlog.content.processor.logic;
import com.demonwav.mcdev.annotations.Translatable;
import io.github.forgestove.mlog.MLog;
import io.github.forgestove.mlog.content.processor.logic.Param.Color;
import io.github.forgestove.mlog.content.processor.logic.Param.Effect;
import io.github.forgestove.mlog.content.processor.logic.Param.Field;
import io.github.forgestove.mlog.content.processor.logic.Param.Node;
import io.github.forgestove.mlog.content.processor.logic.Param.Spacer;
import io.github.forgestove.mlog.content.processor.logic.Param.UnitTypes;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
/** 语句参数区的布局声明，界面层按调用顺序将参数元素自左向右、自上而下排列。 */
public interface Table {
	/** {@code field} 的宽度取该值表示撑满所在行的剩余空间。 */
	int STRETCH = -1;
	void add(Param param);
	default void label(String text) {
		add(Param.Label.text(text));
	}
	default void labelKey(@Translatable(prefix = MLog.ID + "." + MLogStatement.TOKEN_KEY_PREFIX, foldMethod = true) String token) {
		add(Param.Label.token(token));
	}
	default void field(Supplier<String> get, Consumer<String> set, int width) {
		add(new Field(get, set, width));
	}
	default void color(Supplier<String> get, Consumer<String> set, int width) {
		add(new Color(get, set, width));
	}
	/** 粒子类型，按钮打开带实时预览的选择屏幕。 */
	default void effect(Supplier<String> get, Consumer<String> set, int width) {
		add(new Effect(get, set, width));
	}
	/** 可作为单位的实体类型，由界面层按当前世界实例判定，包含模组实体。 */
	default void unitTypes(Supplier<String> get, Consumer<String> set, int width, int cols) {
		add(new UnitTypes(get, set, width, cols));
	}
	default void node(Supplier<MLogStatement> get, Consumer<MLogStatement> set) {
		add(new Node(get, set));
	}
	default void spacer() {
		add(Spacer.INSTANCE);
	}
	interface Label {
		/** 词表键的格式是 {@code mlog.token.<token>}。 */
		String token();
		/** 语言文件里没有对应条目时，提示不显示。 */
		void setTipKey(String key);
	}
	/**
	 * {@code icon} 为界面层映射的分组图标名。
	 * 服务端也会加载本接口，故不能引用图标枚举。
	 */
	record OptionGroup(String icon, Supplier<List<String>> options, int cols, String label) {
		public OptionGroup(String icon, Supplier<List<String>> options, int cols) {
			this(icon, options, cols, "");
		}
	}
}
