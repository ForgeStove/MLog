package io.github.forgestove.mlog.foundation.gui;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Post;
import net.neoforged.neoforge.client.event.ScreenEvent.Render.Pre;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * 元素在渲染过程中请求光标，{@link #apply} 要等界面画完本帧控件后再下发。
 * 若随请求即时下发，一帧内会先设为箭头再设为手型，鼠标静止时表现为反复闪烁。
 */
public class LogicCursor {
	/** 已创建的 GLFW 标准光标，键是 {@code GLFW_*_CURSOR}。 */
	private static final Map<Integer, Long> CURSORS = new HashMap<>();
	/** 当前已下发的光标，{@code 0} 为默认箭头，{@code -1} 表示尚未下发。 */
	private static int current = -1;
	/** 本帧请求的光标，渲染时由元素写入。 */
	private static int requested;
	public static void reset(Pre ignoredEvent) {
		requested = 0;
	}
	public static void setHand() {
		requested = GLFW.GLFW_HAND_CURSOR;
	}
	public static void setIBeam() {
		requested = GLFW.GLFW_IBEAM_CURSOR;
	}
	public static void apply(Post ignoredEvent) {
		if (requested == current) return;
		current = requested;
		var handle = requested == 0 ? 0L : CURSORS.computeIfAbsent(requested, GLFW::glfwCreateStandardCursor);
		GLFW.glfwSetCursor(ClientUtil.mc.getWindow().getWindow(), handle);
	}
}
