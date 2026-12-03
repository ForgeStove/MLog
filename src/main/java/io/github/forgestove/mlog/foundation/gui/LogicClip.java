package io.github.forgestove.mlog.foundation.gui;
import net.minecraft.client.gui.GuiGraphics;
/**
 * 裁剪区外的内容不绘制，也不响应鼠标。
 * 鼠标坐标要先经过 {@link #mouseX}/{@link #mouseY} 换算，区外返回 {@link #OUTSIDE}。
 */
public class LogicClip {
	/** 区外鼠标坐标，取 int 最小值，任何矩形都不包含它。 */
	public static final int OUTSIDE = Integer.MIN_VALUE;
	private final GuiGraphics gui;
	private final int left, top, right, bottom;
	private LogicClip(GuiGraphics gui, int left, int top, int right, int bottom) {
		this.gui = gui;
		this.left = left;
		this.top = top;
		this.right = right;
		this.bottom = bottom;
		gui.enableScissor(left, top, right, bottom);
	}
	/** 用完后要调用 {@link #end}。 */
	public static LogicClip begin(GuiGraphics gui, int left, int top, int right, int bottom) {
		return new LogicClip(gui, left, top, right, bottom);
	}
	public void end() {
		gui.disableScissor();
	}
	/** 区外返回 {@link #OUTSIDE}。 */
	public int mouseX(int mouseX) {
		return mouseX >= left && mouseX < right ? mouseX : OUTSIDE;
	}
	/** 区外返回 {@link #OUTSIDE}。 */
	public int mouseY(int mouseY) {
		return mouseY >= top && mouseY < bottom ? mouseY : OUTSIDE;
	}
}
