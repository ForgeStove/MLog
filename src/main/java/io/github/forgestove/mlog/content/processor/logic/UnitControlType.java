package io.github.forgestove.mlog.content.processor.logic;
import io.github.forgestove.mlog.foundation.utility.MLogLang;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
/** {@code ucontrol} 的动作。 */
public enum UnitControlType implements Tipped {
	idle,
	stop,
	move,
	approach,
	pathfind,
	target,
	targetp,
	itemDrop,
	itemTake,
	flag,
	getBlock,
	within,
	unbind,
	;
	public static final List<String> NAMES = Arrays.stream(values()).map(Enum::name).toList();
	public String display() {
		return MLogLang.key("enum.unitcontroltype." + name().toLowerCase(Locale.ROOT));
	}
	/** 语言文件里没有这条键时不出提示。 */
	@Override
	public String tipKey() {
		return display() + ".tip";
	}
}
