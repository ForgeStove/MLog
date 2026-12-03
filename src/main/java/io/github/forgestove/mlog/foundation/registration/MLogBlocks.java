package io.github.forgestove.mlog.foundation.registration;
import io.github.forgestove.mlog.MLog;
import io.github.forgestove.mlog.content.display.TileLogicDisplayBlock;
import io.github.forgestove.mlog.content.memory.MemoryBankBlock;
import io.github.forgestove.mlog.content.memory.MemoryCellBlock;
import io.github.forgestove.mlog.content.memory.WorldCellBlock;
import io.github.forgestove.mlog.content.processor.MicroProcessorBlock;
import io.github.forgestove.mlog.content.processor.WorldProcessorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
public class MLogBlocks {
	public static final Blocks BLOCKS = DeferredRegister.createBlocks(MLog.ID);
	public static final DeferredBlock<MicroProcessorBlock> MICRO_PROCESSOR = BLOCKS.registerBlock(
		"micro_processor",
		MicroProcessorBlock::new,
		Properties.of().strength(2F).sound(SoundType.AMETHYST)
	);
	public static final DeferredBlock<WorldProcessorBlock> WORLD_PROCESSOR = BLOCKS.registerBlock(
		"world_processor",
		WorldProcessorBlock::new,
		Properties.of().strength(-1F, 3_600_000F).sound(SoundType.NETHERITE_BLOCK)
	);
	public static final DeferredBlock<MemoryCellBlock> MEMORY_CELL = BLOCKS.registerBlock(
		"memory_cell",
		MemoryCellBlock::new,
		Properties.of().strength(2F).sound(SoundType.AMETHYST)
	);
	public static final DeferredBlock<MemoryBankBlock> MEMORY_BANK = BLOCKS.registerBlock(
		"memory_bank",
		MemoryBankBlock::new,
		Properties.of().strength(2F).sound(SoundType.AMETHYST)
	);
	public static final DeferredBlock<WorldCellBlock> WORLD_CELL = BLOCKS.registerBlock(
		"world_cell",
		WorldCellBlock::new,
		Properties.of().strength(-1F).noLootTable().sound(SoundType.NETHERITE_BLOCK)
	);
	public static final DeferredBlock<TileLogicDisplayBlock> TILE_LOGIC_DISPLAY = BLOCKS.registerBlock(
		"tile_logic_display",
		TileLogicDisplayBlock::new,
		Properties.of().strength(2F).sound(SoundType.NETHERITE_BLOCK)
	);
}
