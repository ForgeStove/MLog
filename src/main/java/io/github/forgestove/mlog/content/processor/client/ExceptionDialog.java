package io.github.forgestove.mlog.content.processor.client;
import io.github.forgestove.mlog.foundation.gui.LogicClip;
import io.github.forgestove.mlog.foundation.gui.LogicColors;
import io.github.forgestove.mlog.foundation.gui.LogicFont;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import io.github.forgestove.mlog.foundation.gui.component.LogicButton;
import io.github.forgestove.mlog.foundation.gui.component.LogicButtonStyle;
import io.github.forgestove.mlog.foundation.gui.component.ScrollBar;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.List;
/** 异常提示：标题、横条、括号消息、可展开的堆栈与确定按钮。 */
public class ExceptionDialog extends LogicDialogScreen {
	/** 四边留白。 */
	private static final int PAD = 6, GAP = 4;
	/** 正文最多显示的行数，超出截断，避免长消息把对话框撑出屏幕。 */
	private static final int MAX_LINES = 10;
	/** 横条固定宽度，不随内容区放大。 */
	private static final int BAR_W = 120;
	/** 详情面板至少保留的行数，屏幕太矮时不至于连一行都看不见。 */
	private static final int MIN_DETAIL_LINES = 3;
	private static final int DETAIL_W = 72, OK_W = 44, BUTTON_H = 20, BUTTON_GAP = 4;
	private static final long DETAIL_MS = 400;
	private static final int LABEL_Y = 0;
	private static final int BAR_Y = LABEL_Y + LogicFont.LINE_H;
	private static final int BODY_Y = BAR_Y + LogicGuiTextures.UNDERLINE_H + GAP;
	private final Component body, detail;
	private final ScrollBar detailBar = bar(1);
	private List<FormattedCharSequence> lines = List.of(), details = List.of();
	private int detailMax = MIN_DETAIL_LINES * LogicFont.LINE_H;
	private @Nullable LogicButton detailButton, okButton;
	private boolean expanded, animating;
	private float progress, progressFrom;
	private long progressStart;
	public ExceptionDialog(ProcessorScreen parent, Throwable error) {
		super(parent, LogicFont.key("gui.error"));
		var message = finalMessage(error);
		body = LogicFont.rich(message == null ? "" : "\n[lightgray](" + message + ")");
		detail = LogicFont.literal(neatError(error).replace("\t", "    "));
	}
	/** 取最深一层 cause 的非空消息。 */
	private static @Nullable String finalMessage(Throwable error) {
		var message = error.getMessage();
		for (var cause = error.getCause(); cause != null; cause = cause.getCause())
			if (cause.getMessage() != null) message = cause.getMessage();
		return message;
	}
	private static String neatError(Throwable error) {
		var out = new StringBuilder();
		for (var e = error; e != null; e = e.getCause()) {
			var name = e.getClass().getName();
			out.append("> ").append(name.substring(name.lastIndexOf('.') + 1).replace("Exception", ""));
			if (e.getMessage() != null) out.append(": '").append(e.getMessage()).append('\'');
			for (var frame : e.getStackTrace()) {
				var className = frame.getClassName();
				if (className.contains("MethodAccessor") || className.substring(className.lastIndexOf('.') + 1).equals("Method")) continue;
				out.append('\n')
					.append(className.substring(className.lastIndexOf('.') + 1))
					.append('.')
					.append(frame.getMethodName())
					.append(": ")
					.append(frame.getLineNumber());
			}
			out.append('\n');
		}
		return out.toString();
	}
	private static List<FormattedCharSequence> wrap(Component text, int width) {
		return ClientUtil.mc.font.split(text, width);
	}
	/** 宽度随屏幕变化，窗口缩放后 init 会重新折行；详情面板高度取屏幕剩余空间。 */
	private void layoutText() {
		var width = contentWidth() - PAD * 2;
		var wrappedBody = wrap(body, width);
		lines = wrappedBody.size() > MAX_LINES ? wrappedBody.subList(0, MAX_LINES) : wrappedBody;
		detailMax = Math.max(MIN_DETAIL_LINES * LogicFont.LINE_H, height - PAD * 3 - BODY_Y - bodyHeight() - GAP * 2 - BUTTON_H - GAP);
		var wrappedDetail = wrap(detail, width);
		var needsBar = wrappedDetail.size() * LogicFont.LINE_H > detailMax;
		details = needsBar ? wrap(detail, width - ScrollBar.WIDTH) : wrappedDetail;
	}
	private int bodyHeight() {
		return Math.max(LogicFont.LINE_H, lines.size() * LogicFont.LINE_H);
	}
	private int detailPaneHeight() {
		return Math.min(details.size() * LogicFont.LINE_H, detailMax);
	}
	private int detailVisible() {
		return Math.round(detailPaneHeight() * progress);
	}
	private int detailHeight() {
		return Math.round((GAP + detailPaneHeight()) * progress);
	}
	private int contentHeight() {
		return BODY_Y + bodyHeight() + GAP * 2 + BUTTON_H + detailHeight() + PAD;
	}
	@Override
	protected int contentTop() {
		return Math.max(PAD, (height - contentHeight()) / 2);
	}
	@Override
	protected void renderPanel(GuiGraphics gui) {
		renderParent(gui);
		gui.fill(0, 0, width, height, LogicColors.STAGE);
		var top = contentTop();
		LogicGuiTextures.UNDERLINE.renderTinted(
			gui,
			width / 2 - BAR_W / 2,
			top + BAR_Y,
			BAR_W,
			LogicGuiTextures.UNDERLINE_H,
			LogicColors.ERROR
		);
		LogicFont.drawCentered(gui, title, width / 2, top + LABEL_Y, LogicColors.ERROR);
	}
	@Override
	protected void init() {
		super.init();
		layoutText();
		detailButton = new LogicButton(
			0,
			0,
			DETAIL_W,
			BUTTON_H,
			LogicFont.key("gui.details"),
			null,
			LogicButtonStyle.TOGGLE,
			b -> toggle()
		);
		okButton = new LogicButton(0, 0, OK_W, BUTTON_H, LogicFont.key("gui.ok"), null, b -> onClose());
		addRenderableWidget(detailButton);
		addRenderableWidget(okButton);
	}
	private void toggle() {
		expanded = !expanded;
		if (detailButton != null) detailButton.setChecked(expanded);
		progressFrom = progress;
		progressStart = Util.getMillis();
		animating = true;
		detailBar.reset();
	}
	private void updateAnimation() {
		if (!animating) return;
		var t = (Util.getMillis() - progressStart) / (float) DETAIL_MS;
		if (t >= 1) {
			progress = expanded ? 1 : 0;
			animating = false;
		} else progress = Mth.lerp(t, progressFrom, expanded ? 1 : 0);
	}
	/** 按钮、滚动条与详情裁剪区随动画高度逐帧定位，不重建控件。 */
	private void layoutAnimated() {
		var top = contentTop();
		var buttonTop = top + BODY_Y + bodyHeight() + GAP * 2;
		var left = (width - DETAIL_W - BUTTON_GAP - OK_W) / 2;
		var detail = detailButton;
		var ok = okButton;
		if (detail != null && ok != null) {
			detail.setX(left);
			detail.setY(buttonTop);
			ok.setX(left + DETAIL_W + BUTTON_GAP);
			ok.setY(buttonTop);
		}
		var visible = detailVisible();
		if (visible > 0) {
			var paneTop = top + BODY_Y + bodyHeight() + GAP * 2 + BUTTON_H + GAP;
			detailBar.area(contentRight() - PAD - ScrollBar.WIDTH, paneTop, visible, details.size() * LogicFont.LINE_H);
			// 滚轮在整个详情面板上都能用，不必对着右侧的细条
			detailBar.wheelArea(contentLeft() + PAD, paneTop, contentWidth() - PAD * 2, visible);
		} else detailBar.area(0, 0, 0, 0);
	}
	@Override
	public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		updateAnimation();
		layoutAnimated();
		renderPanel(gui);
		var y = contentTop() + BODY_Y;
		for (var line : lines) {
			LogicFont.draw(gui, line, width / 2 - ClientUtil.mc.font.width(line) / 2, y, LogicColors.TEXT);
			y += LogicFont.LINE_H;
		}
		var visible = detailVisible();
		if (visible > 0) {
			detailBar.update();
			var paneTop = contentTop() + BODY_Y + bodyHeight() + GAP * 2 + BUTTON_H + GAP;
			var clip = LogicClip.begin(gui, contentLeft() + PAD, paneTop, contentRight() - PAD, paneTop + visible);
			try {
				var lineY = paneTop - (int) Math.round(detailBar.scroll());
				for (var line : details) {
					LogicFont.draw(gui, line, contentLeft() + PAD, lineY, LogicColors.TEXT_LIGHT);
					lineY += LogicFont.LINE_H;
				}
			} finally {
				clip.end();
			}
			detailBar.render(gui, mouseX, mouseY, partialTick);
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
