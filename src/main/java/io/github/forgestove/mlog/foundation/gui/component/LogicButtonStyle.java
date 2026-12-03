package io.github.forgestove.mlog.foundation.gui.component;
import io.github.forgestove.mlog.foundation.gui.LogicColors;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import org.jetbrains.annotations.Nullable;
public record LogicButtonStyle(
	LogicGuiTextures up,
	@Nullable LogicGuiTextures over,
	@Nullable LogicGuiTextures down,
	@Nullable LogicGuiTextures checked,
	@Nullable LogicGuiTextures disabled,
	int textColor,
	int disabledTextColor
) {
	public static final LogicButtonStyle DEFAULT = new LogicButtonStyle(
		LogicGuiTextures.BUTTON,
		LogicGuiTextures.BUTTON_OVER,
		LogicGuiTextures.BUTTON_DOWN,
		null,
		LogicGuiTextures.BUTTON_DISABLED,
		LogicColors.TEXT,
		LogicColors.HINT
	);
	/** 可锁定选中态，选中后保持按下纹理。 */
	public static final LogicButtonStyle TOGGLE = new LogicButtonStyle(
		LogicGuiTextures.BUTTON,
		LogicGuiTextures.BUTTON_OVER,
		LogicGuiTextures.BUTTON_DOWN,
		LogicGuiTextures.BUTTON_DOWN,
		LogicGuiTextures.BUTTON_DISABLED,
		LogicColors.TEXT,
		LogicColors.HINT
	);
	/** 没有选中纹理的样式不接受选中态。 */
	public boolean selectable() {
		return checked != null;
	}
	@Override
	public LogicGuiTextures over() {
		return over == null ? up : over;
	}
	@Override
	public LogicGuiTextures down() {
		return down == null ? up : down;
	}
	@Override
	public LogicGuiTextures checked() {
		return checked == null ? up : checked;
	}
	@Override
	public LogicGuiTextures disabled() {
		return disabled == null ? up : disabled;
	}
}
