package io.github.forgestove.mlog.content.processor.logic;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
public enum VanillaAccess implements LAccess {
	x,
	y,
	z,
	velocityX,
	velocityY,
	velocityZ,
	type,
	name,
	id,
	solid,
	air,
	hardness,
	hasBlockEntity,
	raining,
	flag,
	armor,
	shield,
	flying,
	boosting,
	controlled,
	light,
	blockLight,
	skyLight,
	redstone(AccessFlags.WRITABLE),
	emittedRedstone,
	comparator,
	facing(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	rotation(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	powered(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	lit(AccessFlags.BLOCK_PROPERTY),
	waterlogged(AccessFlags.BLOCK_PROPERTY),
	open(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	age(AccessFlags.BLOCK_PROPERTY),
	level(AccessFlags.BLOCK_PROPERTY),
	axis(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	orientation(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	face(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	attachment(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	vertical_direction(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	half(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	extended(AccessFlags.WRITABLE | AccessFlags.BLOCK_PROPERTY),
	totalItems,
	totalLiquids,
	itemCapacity,
	firstItem,
	emptySlots,
	slotItem(AccessFlags.SLOT_ITEM),
	slotFluid(AccessFlags.SLOT_FLUID),
	memoryCapacity,
	displayWidth,
	displayHeight,
	bufferSize,
	operations,
	hasFluid,
	liquidCapacity,
	totalPower,
	powerCapacity,
	progress,
	health,
	maxHealth,
	dead,
	// @queries 的列表大小
	size(AccessFlags.LIST_SIZE),
	;
	private static final Map<String, VanillaAccess> BY_NAME = new HashMap<>();
	static {
		for (var access : values()) BY_NAME.put(access.name(), access);
	}
	private final int flags;
	VanillaAccess() {
		this(0);
	}
	VanillaAccess(int flags) {
		this.flags = flags;
	}
	public static @Nullable VanillaAccess byName(String name) {
		return BY_NAME.get(name);
	}
	@Override
	public Slot slot() {
		if ((flags & AccessFlags.SLOT_ITEM) != 0) return Slot.ITEM;
		if ((flags & AccessFlags.SLOT_FLUID) != 0) return Slot.FLUID;
		return Slot.NONE;
	}
	@Override
	public boolean listSize() {
		return (flags & AccessFlags.LIST_SIZE) != 0;
	}
	@Override
	public boolean blockProperty() {
		return (flags & AccessFlags.BLOCK_PROPERTY) != 0;
	}
	@Override
	public boolean writable() {
		return (flags & AccessFlags.WRITABLE) != 0;
	}
}
