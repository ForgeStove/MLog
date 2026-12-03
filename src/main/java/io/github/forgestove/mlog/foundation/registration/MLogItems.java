package io.github.forgestove.mlog.foundation.registration;
import io.github.forgestove.mlog.MLog;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.GameMasterBlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
public class MLogItems {
	public static final Items ITEMS = DeferredRegister.createItems(MLog.ID);
	public static final DeferredItem<BlockItem> MICRO_PROCESSOR = ITEMS.registerSimpleBlockItem(
		MLogBlocks.MICRO_PROCESSOR,
		new Properties()
	);
	public static final DeferredItem<GameMasterBlockItem> WORLD_PROCESSOR = ITEMS.register(
		"world_processor",
		() -> new GameMasterBlockItem(MLogBlocks.WORLD_PROCESSOR.get(), new Properties().rarity(Rarity.EPIC))
	);
	public static final DeferredItem<BlockItem> MEMORY_CELL = ITEMS.registerSimpleBlockItem(MLogBlocks.MEMORY_CELL, new Properties());
	public static final DeferredItem<BlockItem> MEMORY_BANK = ITEMS.registerSimpleBlockItem(MLogBlocks.MEMORY_BANK, new Properties());
	public static final DeferredItem<BlockItem> TILE_LOGIC_DISPLAY = ITEMS.registerSimpleBlockItem(
		MLogBlocks.TILE_LOGIC_DISPLAY,
		new Properties()
	);
	public static final DeferredItem<GameMasterBlockItem> WORLD_CELL = ITEMS.register(
		"world_cell",
		() -> new GameMasterBlockItem(MLogBlocks.WORLD_CELL.get(), new Properties().rarity(Rarity.EPIC))
	);
}
