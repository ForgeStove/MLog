package io.github.forgestove.mlog.foundation.gui.component;
import io.github.forgestove.mlog.foundation.gui.LogicColors;
import io.github.forgestove.mlog.foundation.gui.LogicFont;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import io.github.forgestove.mlog.foundation.gui.LogicIcons;
import net.minecraft.client.gui.GuiGraphics;
public class LogicSearchBox extends LogicEditBox {
	public static final int HEIGHT = 12;
	private static final int ICON_GAP = 4;
	private int rowLeft, rowTop, rowRight;
	public LogicSearchBox() {
		super(0, 0, 0, LogicFont.LINE_H, LogicFont.key("gui.search"));
		setBordered(false);
	}
	public void layout(int left, int top, int right) {
		rowLeft = left;
		rowTop = top;
		rowRight = right;
		setX(left + LogicIcons.SEARCH.width() + ICON_GAP);
		setWidth(Math.max(0, right - getX()));
		setY(top);
		setHeight(HEIGHT);
	}
	@Override
	public void renderWidget(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		LogicIcons.SEARCH.render(gui, rowLeft, LogicIcons.centerY(rowTop, HEIGHT), LogicColors.TEXT);
		super.renderWidget(gui, mouseX, mouseY, partialTick);
		LogicGuiTextures.UNDERLINE.renderTinted(
			gui,
			getX(),
			rowTop + HEIGHT,
			rowRight - getX(),
			LogicGuiTextures.UNDERLINE_H,
			LogicColors.BORDER
		);
	}
}
