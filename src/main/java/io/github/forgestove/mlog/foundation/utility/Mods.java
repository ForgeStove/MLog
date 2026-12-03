package io.github.forgestove.mlog.foundation.utility;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.loading.LoadingModList;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
@SuppressWarnings("unused")
public enum Mods {
	create,
	jecharacters,
	minecraft,
	mlog,
	sable,
	sableCompanion;
	private final String id;
	private volatile boolean loaded;
	Mods() {
		id = name().toLowerCase(Locale.ROOT);
	}
	public String id() {
		return id;
	}
	public Block getBlock(String id) {
		return BuiltInRegistries.BLOCK.get(rl(id));
	}
	public ResourceLocation rl(String path) {
		return ResourceLocation.fromNamespaceAndPath(id, path);
	}
	public Item getItem(String id) {
		return BuiltInRegistries.ITEM.get(rl(id));
	}
	public boolean contains(ItemLike entry) {
		if (!isLoaded()) return false;
		Item asItem = entry.asItem();
		return RegisteredObjectsHelper.getKeyOrThrow(asItem).getNamespace().equals(id);
	}
	public boolean isLoaded() {
		if (!loaded) loaded = LoadingModList.get().getModFileById(id) != null;
		return loaded;
	}
	public <T> Optional<T> runIfInstalled(Supplier<T> toRun) {
		if (isLoaded()) return Optional.ofNullable(toRun.get());
		return Optional.empty();
	}
	public void executeIfInstalled(Runnable toExecute) {
		if (isLoaded()) toExecute.run();
	}
}
