package io.github.forgestove.mlog.foundation.gui.component;
import io.github.forgestove.mlog.foundation.gui.LogicCursor;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import io.github.forgestove.mlog.foundation.gui.LogicSounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;
import java.util.function.Supplier;
public class LogicSlider extends AbstractWidget {
	private static final int KNOB_W = 12;
	private static final float TRACK_SCALE = 0.4F;
	private final float max;
	private final Supplier<Float> get;
	private final Consumer<Float> set;
	private final Track track;
	private boolean dragging;
	public LogicSlider(int x, int y, int width, int height, float max, Supplier<Float> get, Consumer<Float> set, Track track) {
		super(x, y, width, height, Component.empty());
		this.max = max;
		this.get = get;
		this.set = set;
		this.track = track;
	}
	@Override
	public void onClick(double mouseX, double mouseY, int button) {
		dragging = true;
		moveTo(mouseX);
	}
	@Override
	protected void renderWidget(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		if (dragging || isHovered()) LogicCursor.setHand();
		var x = getX();
		var y = getY();
		var width = getWidth();
		var height = getHeight();
		track.render(gui, x, y, width, height);
		LogicGuiTextures.SLIDER_BACK.render(gui, x, y, width, height, TRACK_SCALE);
		var knobX = x + KNOB_W / 2 + Math.round(get.get() / max * (width - KNOB_W));
		knob().render(gui, knobX - KNOB_W / 2, y, KNOB_W, height);
	}
	@Override
	public void onRelease(double mouseX, double mouseY) {
		dragging = false;
	}
	@Override
	protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
		moveTo(mouseX);
	}
	@Override
	public void playDownSound(SoundManager handler) {
		LogicSounds.button();
	}
	@Override
	protected void updateWidgetNarration(NarrationElementOutput narration) {
		defaultButtonNarrationText(narration);
	}
	private LogicGuiTextures knob() {
		if (dragging) return LogicGuiTextures.SLIDER_KNOB_DOWN;
		return isHovered() ? LogicGuiTextures.SLIDER_KNOB_OVER : LogicGuiTextures.SLIDER_KNOB;
	}
	private void moveTo(double mouseX) {
		var ratio = Mth.clamp((float) ((mouseX - getX() - KNOB_W / 2F) / (getWidth() - KNOB_W)), 0F, 1F);
		set.accept(ratio * max);
	}
	public interface Track {
		void render(GuiGraphics gui, int x, int y, int width, int height);
	}
}
