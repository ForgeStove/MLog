package io.github.forgestove.mlog.compat.sable;
import io.github.forgestove.mlog.content.processor.logic.LAccess;
import io.github.forgestove.mlog.foundation.utility.Mods;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
public enum SableAccess implements LAccess {
	plotX,
	plotY,
	plotZ,
	yaw,
	pitch,
	roll,
	;
	private static final Map<String, SableAccess> BY_NAME = new HashMap<>();
	static {
		for (var access : values()) BY_NAME.put(access.name(), access);
	}
	public static @Nullable SableAccess byName(String name) {
		return BY_NAME.get(name);
	}
	@Override
	public String namespace() {
		return Mods.sable.id();
	}
}
