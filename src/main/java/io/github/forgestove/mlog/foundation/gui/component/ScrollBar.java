package io.github.forgestove.mlog.foundation.gui.component;
import io.github.forgestove.mlog.foundation.gui.LogicCursor;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
public class ScrollBar extends AbstractWidget {
	public static final int WIDTH = 10;
	public static final float WHEEL_RATIO = 0.9F / 4;
	private static final int MIN_KNOB_H = 12, DEFAULT_STEP = 36;
	private static final double RATIO = 7, MIN_SPEED = 200;
	private double scroll, target;
	private double step = DEFAULT_STEP;
	private double grab;
	private boolean dragging;
	private int content;
	private int wheelX, wheelY, wheelW, wheelH;
	public ScrollBar() {
		super(0, 0, WIDTH, 0, Component.empty());
	}
	public void area(int x, int y, int height, int content) {
		setX(x);
		setY(y);
		setWidth(WIDTH);
		setHeight(height);
		this.content = content;
		wheelArea(x, y, WIDTH, height);
	}
	public void wheelArea(int x, int y, int width, int height) {
		wheelX = x;
		wheelY = y;
		wheelW = width;
		wheelH = height;
	}
	public boolean wheelHit(double mouseX, double mouseY) {
		return shown() && mouseX >= wheelX && mouseX < wheelX + wheelW && mouseY >= wheelY && mouseY < wheelY + wheelH;
	}
	public double scroll() {
		return scroll;
	}
	public void reset() {
		scroll = target = 0;
	}
	public void seek(double scroll) {
		this.scroll = target = scroll;
	}
	public void step(double step) {
		this.step = step;
	}
	public void update() {
		var max = Math.max(0, content - getHeight());
		target = Math.clamp(target, 0, max);
		scroll = Math.clamp(scroll, 0, max);
		var seconds = Minecraft.getInstance().getTimer().getRealtimeDeltaTicks() / 20.0;
		var rest = target - scroll;
		var step = Math.signum(rest) * Math.max(MIN_SPEED, Math.abs(rest) * RATIO) * seconds;
		scroll = Math.abs(step) >= Math.abs(rest) ? target : scroll + step;
	}
	public void wheel(double amount) {
		target -= amount * step;
	}
	@Override
	protected void renderWidget(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		if (!shown()) return;
		if (dragging || isHovered()) LogicCursor.setHand();
		LogicGuiTextures.SCROLL.render(gui, getX(), getY(), WIDTH, getHeight());
		var h = knobHeight();
		LogicGuiTextures.SCROLL_KNOB.render(gui, getX(), knobY(h), WIDTH, h);
	}
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button != 0 || !isMouseOver(mouseX, mouseY)) return false;
		var knobH = knobHeight();
		var knobY = knobY(knobH);
		if (knobY <= mouseY && mouseY < knobY + knobH) {
			dragging = true;
			grab = mouseY - knobY;
		} else scrollBy(mouseY < knobY ? -getHeight() : getHeight());
		return true;
	}
	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (!dragging) return false;
		dragging = false;
		return true;
	}
	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (!dragging) return false;
		var travel = getHeight() - knobHeight();
		if (travel <= 0) return false;
		scroll = target = Math.clamp((mouseY - grab - getY()) * (content - getHeight()) / (double) travel, 0, content - getHeight());
		return true;
	}
	@Override
	public boolean isMouseOver(double mouseX, double mouseY) {
		return shown() && super.isMouseOver(mouseX, mouseY);
	}
	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {}
	public boolean shown() {
		return content > getHeight();
	}
	private int knobHeight() {
		return content > getHeight() ? Math.max(MIN_KNOB_H, getHeight() * getHeight() / content) : 0;
	}
	private int knobY(int knobH) {
		return getY() + (int) ((getHeight() - knobH) * (scroll / (content - getHeight())));
	}
	public void scrollBy(double delta) {
		target += delta;
	}
}
