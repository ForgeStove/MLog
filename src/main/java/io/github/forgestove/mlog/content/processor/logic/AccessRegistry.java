package io.github.forgestove.mlog.content.processor.logic;
import io.github.forgestove.mlog.content.processor.logic.Senseables.SlotSpace;
import io.github.forgestove.mlog.foundation.utility.MLogLang;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
public class AccessRegistry {
	private static final String VANILLA = Mods.minecraft.id();
	private static volatile Map<String, Class<? extends Enum<?>>> enumTypes = Map.of();
	private static volatile Map<String, LAccess> byName = Map.of();
	private static volatile Map<String, List<String>> controls = Map.of();
	private static volatile List<String> names = List.of();
	private static volatile List<String> controlAllowed = List.of();
	private static volatile List<BlockSense> blockSenses = List.of();
	private static volatile List<EntitySense> entitySenses = List.of();
	private static volatile List<SlotSpaceProvider> slotSpaces = List.of();
	static {
		register(VanillaAccess.class);
	}
	public static synchronized void register(Class<? extends Enum<?>> type) {
		var constants = type.getEnumConstants();
		if (constants.length == 0) return;
		var newTypes = new LinkedHashMap<>(enumTypes);
		var newByName = new LinkedHashMap<>(byName);
		var newControls = new LinkedHashMap<>(controls);
		var namespace = ((LAccess) constants[0]).namespace();
		newTypes.put(type.getName(), type);
		var controlNames = new ArrayList<String>();
		for (var constant : constants) {
			var access = (LAccess) constant;
			// 同名时先注册的优先；模组的 size 仍按自己的名字进入控制列表
			newByName.putIfAbsent(access.name(), access);
			if (access.writable()) controlNames.add(access.name());
		}
		if (!controlNames.isEmpty()) newControls.put(namespace, List.copyOf(controlNames));
		var entries = new ArrayList<LAccess>();
		for (var enumType : newTypes.values())
			for (var constant : enumType.getEnumConstants()) {
				var access = (LAccess) constant;
				if (newByName.get(access.name()) == access) entries.add(access);
			}
		var allowed = new ArrayList<>(newControls.getOrDefault(VANILLA, List.of()));
		newControls.entrySet()
			.stream()
			.filter(entry -> !VANILLA.equals(entry.getKey()))
			.sorted(Entry.comparingByKey())
			.forEach(entry -> allowed.addAll(entry.getValue()));
		enumTypes = Collections.unmodifiableMap(newTypes);
		byName = Collections.unmodifiableMap(newByName);
		controls = Collections.unmodifiableMap(newControls);
		names = entries.stream().map(access -> "@" + access.name()).toList();
		controlAllowed = List.copyOf(allowed);
	}
	public static @Nullable LAccess byName(String name) {
		return byName.get(name);
	}
	public static List<String> names() {
		return names;
	}
	public static String namespace(String name) {
		var access = byName.get(name);
		return access == null ? VANILLA : access.namespace();
	}
	public static String controlKey(String access) {
		return MLogLang.key("control.prop." + access);
	}
	public static String controlTipKey(String access) {
		return controlKey(access) + ".tip";
	}
	public static boolean isControl(String access) {
		return controlAllowed.contains(access);
	}
	public static List<String> controlAllowed() {
		return controlAllowed;
	}
	public static Map<String, List<String>> controlGroups() {
		var groups = new LinkedHashMap<String, List<String>>();
		groups.put(VANILLA, controls.getOrDefault(VANILLA, List.of()));
		controls.entrySet()
			.stream()
			.filter(entry -> !VANILLA.equals(entry.getKey()))
			.sorted(Entry.comparingByKey())
			.forEach(entry -> groups.put(entry.getKey(), entry.getValue()));
		return groups;
	}
	public static @Nullable Class<? extends Enum<?>> enumType(String className) {
		return enumTypes.get(className);
	}
	public static synchronized void registerBlockSense(BlockSense sense) {
		blockSenses = append(blockSenses, sense);
	}
	public static synchronized void registerEntitySense(EntitySense sense) {
		entitySenses = append(entitySenses, sense);
	}
	public static synchronized void registerSlotSpace(SlotSpaceProvider provider) {
		slotSpaces = append(slotSpaces, provider);
	}
	public static List<BlockSense> blockSenses() {
		return blockSenses;
	}
	public static List<EntitySense> entitySenses() {
		return entitySenses;
	}
	public static List<SlotSpaceProvider> slotSpaces() {
		return slotSpaces;
	}
	private static <T> List<T> append(List<T> list, T value) {
		var copy = new ArrayList<>(list);
		copy.add(value);
		return List.copyOf(copy);
	}
	public interface BlockSense {
		Senseable wrap(Senseable delegate, Level level, BlockPos pos, @Nullable BlockEntity be, @Nullable Direction side);
	}
	public interface EntitySense {
		Senseable wrap(Senseable delegate, Entity entity);
	}
	public interface SlotSpaceProvider {
		@Nullable SlotSpace of(@Nullable BlockEntity be);
	}
}
