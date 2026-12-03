package io.github.forgestove.mlog.logic;
import io.github.forgestove.mlog.core.lang.MLogLang;

import java.util.Arrays;
import java.util.List;
/** {@code uradar} 的排序依据。 */
public enum RadarSort {
	distance,
	health,
	;
	public static final List<String> NAMES = Arrays.stream(values()).map(Enum::name).toList();
	public String display() {
		return MLogLang.key("enum.radarsort." + name());
	}
}
