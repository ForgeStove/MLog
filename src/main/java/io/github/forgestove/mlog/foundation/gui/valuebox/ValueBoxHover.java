package io.github.forgestove.mlog.foundation.gui.valuebox;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.resources.ResourceLocation;
/**
 * 四角框样式，取自 Create 的 {@code AllIcons.VALUE_BOX_HOVER_*}。
 * 编号为角标跨度，单位为图案像素；贴图 16 像素见方，故 1 像素 = {@code 1/16} 格。
 */
public enum ValueBoxHover {
	PX_4("value_box_hover_4px"),
	PX_6("value_box_hover_6px"),
	PX_8("value_box_hover_8px"),
	;
	private final ResourceLocation texture;
	ValueBoxHover(String name) {
		texture = Mods.mlog.rl("textures/gui/" + name + ".png");
	}
	public ResourceLocation texture() {
		return texture;
	}
}
