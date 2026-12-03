package io.github.forgestove.mlog.compat.create;
import io.github.forgestove.mlog.content.processor.logic.AccessFlags;
import io.github.forgestove.mlog.content.processor.logic.LAccess;
import io.github.forgestove.mlog.foundation.utility.Mods;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
public enum CreateAccess implements LAccess {
	filter(AccessFlags.SIDED | AccessFlags.WRITABLE),
	value(AccessFlags.WRITABLE),
	valueRow,
	speed,
	stressImpact,
	stressCapacity,
	networkStress,
	networkCapacity,
	hasNetwork,
	networkSize,
	networkSources,
	overstressed,
	axis_along_first(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	target(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	double_face(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	vertical(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	backwards(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	ceiling(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	wall(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	flipped(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	pointing(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	extracting(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	casing(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	top_shaft(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	bottom_shaft(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	powering(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	shape(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	size(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	;
	private static final Map<String, CreateAccess> BY_NAME = new HashMap<>();
	static {
		for (var access : values()) BY_NAME.put(access.name(), access);
	}
	private final int flags;
	CreateAccess() {
		this(0);
	}
	CreateAccess(int flags) {
		this.flags = flags;
	}
	public static @Nullable CreateAccess byName(String name) {
		return BY_NAME.get(name);
	}
	@Override
	public String namespace() {
		return Mods.create.id();
	}
	@Override
	public boolean blockProperty() {
		return (flags & AccessFlags.BLOCK_PROPERTY) != 0;
	}
	@Override
	public boolean writable() {
		return (flags & AccessFlags.WRITABLE) != 0;
	}
	@Override
	public boolean sided() {
		return (flags & AccessFlags.SIDED) != 0;
	}
}
