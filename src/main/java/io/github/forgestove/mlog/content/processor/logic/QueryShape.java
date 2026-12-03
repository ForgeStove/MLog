package io.github.forgestove.mlog.content.processor.logic;
import io.github.forgestove.mlog.foundation.utility.MLogLang;

import java.util.Arrays;
import java.util.List;
/**
 * {@code query} 要查的区域形状。
 * 坐标含义由形状决定，{@code circle} 给中心与半径，{@code rect} 给最小角与三边。
 */
public enum QueryShape {
	circle,
	rect,
	;
	public static final List<String> NAMES = Arrays.stream(values()).map(Enum::name).toList();
	public String display() {
		return MLogLang.key("enum.queryshape." + name());
	}
}
