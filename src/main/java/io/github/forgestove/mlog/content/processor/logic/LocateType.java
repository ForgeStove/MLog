package io.github.forgestove.mlog.content.processor.logic;
import io.github.forgestove.mlog.foundation.utility.MLogLang;

import java.util.Arrays;
import java.util.List;
/** {@code ulocate} 的寻找目标。 */
public enum LocateType {
	block,
	spawn,
	injured,
	;
	public static final List<String> NAMES = Arrays.stream(values()).map(Enum::name).toList();
	public String display() {
		return MLogLang.key("enum.locatetype." + name());
	}
}
