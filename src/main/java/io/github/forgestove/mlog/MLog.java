package io.github.forgestove.mlog;
import io.github.forgestove.mlog.compat.create.CreateAccess;
import io.github.forgestove.mlog.compat.create.CreateDisplays;
import io.github.forgestove.mlog.compat.create.CreateSchematics;
import io.github.forgestove.mlog.compat.create.CreateSenseables;
import io.github.forgestove.mlog.compat.sable.SableAccess;
import io.github.forgestove.mlog.compat.sable.SableLinks;
import io.github.forgestove.mlog.compat.sable.SableSense;
import io.github.forgestove.mlog.content.display.DisplaySender;
import io.github.forgestove.mlog.content.processor.ProcessorRightClick;
import io.github.forgestove.mlog.content.processor.logic.AccessRegistry;
import io.github.forgestove.mlog.content.processor.logic.MLogUnits;
import io.github.forgestove.mlog.content.processor.logic.RedstoneSources;
import io.github.forgestove.mlog.foundation.networking.MLogNetwork;
import io.github.forgestove.mlog.foundation.registration.MLogBlockEntities;
import io.github.forgestove.mlog.foundation.registration.MLogBlocks;
import io.github.forgestove.mlog.foundation.registration.MLogCreativeTabs;
import io.github.forgestove.mlog.foundation.registration.MLogItems;
import io.github.forgestove.mlog.foundation.registration.MLogMenus;
import io.github.forgestove.mlog.foundation.registration.MLogSounds;
import io.github.forgestove.mlog.foundation.utility.Mods;
import io.github.forgestove.mlog.infrastructure.command.MLogCommand;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
@Mod(MLog.ID)
public class MLog {
	public static final String ID = "mlog";
	public MLog(IEventBus modBus) {
		Mods.create.executeIfInstalled(() -> {
			AccessRegistry.register(CreateAccess.class);
			AccessRegistry.registerBlockSense(CreateSenseables::wrap);
			AccessRegistry.registerSlotSpace(CreateSenseables::slotSpace);
		});
		Mods.sable.executeIfInstalled(() -> {
			AccessRegistry.register(SableAccess.class);
			AccessRegistry.registerBlockSense(SableSense::wrapBlock);
			AccessRegistry.registerEntitySense(SableSense::wrapEntity);
		});
		MLogBlocks.BLOCKS.register(modBus);
		MLogItems.ITEMS.register(modBus);
		MLogBlockEntities.BLOCK_ENTITIES.register(modBus);
		MLogMenus.MENUS.register(modBus);
		MLogSounds.SOUNDS.register(modBus);
		MLogCreativeTabs.TABS.register(modBus);
		modBus.addListener(MLogNetwork::register);
		Mods.create.executeIfInstalled(() -> {
			CreateDisplays.register(modBus);
			CreateSchematics.register(modBus);
		});
		IEventBus gameBus = NeoForge.EVENT_BUS;
		gameBus.addListener(MLogCommand::register);
		gameBus.addListener(EventPriority.LOWEST, ProcessorRightClick::onRightClickBlock);
		gameBus.addListener(DisplaySender::flush);
		gameBus.addListener(RedstoneSources::clear);
		gameBus.addListener(SableLinks::clear);
		gameBus.addListener(DisplaySender::clear);
		gameBus.addListener((Post event) -> MLogUnits.closeContainers(event.getLevel()));
	}
}
