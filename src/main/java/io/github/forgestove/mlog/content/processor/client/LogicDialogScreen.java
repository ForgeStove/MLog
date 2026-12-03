package io.github.forgestove.mlog.content.processor.client;
import com.demonwav.mcdev.annotations.Translatable;
import io.github.forgestove.mlog.MLog;
import io.github.forgestove.mlog.foundation.gui.LogicColors;
import io.github.forgestove.mlog.foundation.gui.LogicFont;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import io.github.forgestove.mlog.foundation.gui.LogicIcons;
import io.github.forgestove.mlog.foundation.gui.LogicSounds;
import io.github.forgestove.mlog.foundation.gui.component.LogicButton;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
/** 逻辑编辑器的子对话框，占满整屏，内容居中并比屏幕窄，两侧留白仍可交互。 */
public abstract class LogicDialogScreen extends ScrollableScreen {
	/**
	 * 屏幕四边留白。
	 * 与父界面 {@code MARGIN} 一致，两处按钮才对齐。
	 */
	protected static final int MARGIN = 4;
	/** 按钮底纹按 40 行高绘制，减半后边框 2 像素、圆角 6 像素。 */
	protected static final float FRAME_SCALE = 0.5F;
	/**
	 * 标题区上边距与标题、横条的间距。
	 * 9 为 MC 字体行高，横条高度见 {@link LogicGuiTextures#UNDERLINE_H}。
	 */
	private static final int TITLE_PAD = 2, BAR_GAP = 2;
	private static final int CONTENT_GAP = 4;
	protected static final int TITLE_AREA_H = TITLE_PAD + 30 + BAR_GAP + LogicGuiTextures.UNDERLINE_H + CONTENT_GAP;
	/**
	 * 对话框按钮按 210×64 折算。
	 * 主界面底部按钮对应 160×64，故比它更长。
	 */
	private static final int BUTTON_W = 79, BUTTON_H = 24, BUTTON_GAP = 4;
	private static final int CONTENT_BUTTON_GAP = 6;
	private static final int BUTTON_AREA_H = CONTENT_BUTTON_GAP + BUTTON_H + MARGIN;
	private static final int CONTENT_DIV = 5;
	protected final ProcessorScreen parent;
	/** 关闭时回到的界面，嵌套对话框在构造后覆盖它。 */
	protected Screen returnTo;
	protected LogicDialogScreen(ProcessorScreen parent, Component title) {
		super(title);
		this.parent = parent;
		returnTo = parent;
	}
	protected int contentRight() {
		return contentLeft() + contentWidth();
	}
	protected int contentLeft() {
		return (width - contentWidth()) / 2;
	}
	protected int contentWidth() {
		return width * (CONTENT_DIV - 1) / CONTENT_DIV;
	}
	protected int contentTop() {
		return TITLE_AREA_H;
	}
	protected int contentBottom() {
		return height - BUTTON_AREA_H;
	}
	/** 在内容区绘制按钮底框，4 像素边框与 12 像素圆角按 40 行高绘制，不缩放则保持原尺寸。 */
	protected void renderContentFrame(GuiGraphics gui, int y, int height) {
		LogicGuiTextures.BUTTON.render(gui, contentLeft(), y, contentWidth(), height, FRAME_SCALE);
	}
	/** 底框的圆角半径，框里的内容要从内容区再向内缩这个距离。 */
	protected int frameInset() {
		return Math.round(LogicGuiTextures.CORNER * FRAME_SCALE);
	}
	protected int panelInset() {
		return Math.max(1, LogicGuiTextures.PANE_SOLID.margin());
	}
	protected int buttonTop() {
		return height - MARGIN - BUTTON_H;
	}
	protected void addBottomButtons(BottomButton... buttons) {
		var row = LinearLayout.horizontal().spacing(BUTTON_GAP);
		for (var button : buttons)
			row.addChild(new LogicButton(0, 0, BUTTON_W, BUTTON_H, LogicFont.key(button.key()), button.icon(), button.onPress()));
		row.arrangeElements();
		row.setPosition((width - row.getWidth()) / 2, buttonTop());
		row.visitWidgets(this::addRenderableWidget);
	}
	protected void renderPanel(GuiGraphics gui) {
		renderParent(gui);
		// 绘制的是调暗层而非纯黑，下方的父界面能够透出
		gui.fill(0, 0, width, height, LogicColors.STAGE);
		LogicFont.drawCentered(gui, title, width / 2, TITLE_PAD, LogicColors.ACCENT);
		// 横条跟随屏幕宽度，两侧仅留 MARGIN，不随内容区宽度变化
		LogicGuiTextures.UNDERLINE.renderTinted(
			gui,
			MARGIN,
			TITLE_PAD + 9 + BAR_GAP,
			width - MARGIN * 2,
			LogicGuiTextures.UNDERLINE_H,
			LogicColors.ACCENT
		);
	}
	/**
	 * 重绘父界面，调暗层与内容叠在其上。
	 * 绘在 z=-100 上，否则会被父界面自绘元素遮挡。
	 */
	protected void renderParent(GuiGraphics gui) {
		var pose = gui.pose();
		pose.pushPose();
		pose.translate(0, 0, -100);
		var previous = ClientUtil.mc.screen;
		ClientUtil.mc.screen = parent;
		try {
			LogicTooltip.whileRenderingParent(() -> parent.render(gui, -1, -1, 0F));
		} finally {
			// 父界面渲染若抛异常，mc.screen 会永久停在父界面上
			ClientUtil.mc.screen = previous;
		}
		pose.popPose();
	}
	protected void renderContent(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		for (var renderable : renderables) renderable.render(gui, mouseX, mouseY, partialTick);
	}
	/** 关闭时回到 {@link #returnTo}，不进入 {@code Screen} 默认的弹出界面栈。 */
	@Override
	public void onClose() {
		LogicSounds.back();
		ClientUtil.mc.setScreen(returnTo);
	}
	/** 对话框默认暂停，只有需要看实时数据的界面才覆盖它。 */
	@Override
	public boolean isPauseScreen() {
		return true;
	}
	/** 同时 resize 父界面，MC 只通知当前界面，不转发会使其停在旧尺寸。 */
	@Override
	public void resize(Minecraft minecraft, int width, int height) {
		super.resize(minecraft, width, height);
		parent.resize(minecraft, width, height);
	}
	protected record BottomButton(@Translatable(prefix = MLog.ID + '.') String key, LogicIcons icon, LogicButton.OnPress onPress) {}
}
