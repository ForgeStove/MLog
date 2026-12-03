package io.github.forgestove.mlog.client.gui.logic;
import io.github.forgestove.mlog.client.gui.LogicFont;
import io.github.forgestove.mlog.client.gui.LogicGuiTextures;
import io.github.forgestove.mlog.client.gui.LogicIcons;
import io.github.forgestove.mlog.client.gui.ProcessorScreen;
import io.github.forgestove.mlog.client.gui.component.LogicButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import java.util.List;

import static io.github.forgestove.mlog.client.gui.LogicColors.ACCENT;
import static io.github.forgestove.mlog.client.gui.LogicColors.STAGE;
import static io.github.forgestove.mlog.client.gui.LogicColors.TEXT;
import static io.github.forgestove.mlog.core.util.MLogClientUtil.mc;
public class ExceptionDialog extends LogicDialogScreen {
	private static final int CONTENT_W = 220;
	private static final int PAD = 6, GAP = 4;
	private static final int MAX_LINES = 10;
	private static final int BUTTON_W = 75, BUTTON_H = 20, BOTTOM_PAD = 8;
	private static final int LABEL_Y = 0;
	private static final int BAR_Y = LABEL_Y + LogicFont.LINE_H;
	private static final int BODY_Y = BAR_Y + LogicGuiTextures.UNDERLINE_H + GAP;
	private final List<FormattedCharSequence> lines;
	private final int contentHeight;
	public ExceptionDialog(ProcessorScreen parent, Throwable error) {
		super(parent, LogicFont.text("mlog.gui.error"));
		var text = error.getMessage();
		var message = Component.literal(text == null || text.isBlank() ? error.toString() : text);
		var wrapped = mc.font.split(message, CONTENT_W - PAD * 2);
		lines = wrapped.size() > MAX_LINES ? wrapped.subList(0, MAX_LINES) : wrapped;
		var bodyHeight = Math.max(LogicFont.LINE_H, lines.size() * LogicFont.LINE_H);
		var buttonY = BODY_Y + bodyHeight + GAP * 2;
		contentHeight = buttonY + BUTTON_H + BOTTOM_PAD;
	}
	@Override
	protected int contentWidth() {
		return CONTENT_W;
	}
	@Override
	protected int contentTop() {
		return (height - contentHeight) / 2;
	}
	@Override
	protected void renderPanel(GuiGraphics gui) {
		renderParent(gui);
		gui.fill(0, 0, width, height, STAGE);
		var left = contentLeft();
		var top = contentTop();
		LogicGuiTextures.UNDERLINE.renderTinted(gui, left, top + BAR_Y, CONTENT_W, LogicGuiTextures.UNDERLINE_H, ACCENT);
		LogicFont.drawCentered(gui, title, width / 2, top + LABEL_Y, ACCENT);
	}
	@Override
	protected void init() {
		super.init();
		var top = contentTop();
		var bodyHeight = Math.max(LogicFont.LINE_H, lines.size() * LogicFont.LINE_H);
		addRenderableWidget(new LogicButton(
			width / 2 - BUTTON_W / 2,
			top + BODY_Y + bodyHeight + GAP * 2,
			BUTTON_W,
			BUTTON_H,
			LogicFont.text("mlog.gui.back"),
			LogicIcons.BACK,
			b -> onClose()
		));
	}
	@Override
	public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		renderPanel(gui);
		var y = contentTop() + BODY_Y;
		for (var line : lines) {
			LogicFont.draw(gui, line, width / 2 - mc.font.width(line) / 2, y, TEXT);
			y += LogicFont.LINE_H;
		}
		renderContent(gui, mouseX, mouseY, partialTick);
	}
	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
			onClose();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
}
