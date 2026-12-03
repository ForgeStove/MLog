package io.github.forgestove.mlog;
import io.github.forgestove.mlog.content.display.client.DisplayRenderer;
import io.github.forgestove.mlog.content.processor.client.EditButtonRenderer;
import io.github.forgestove.mlog.content.processor.client.LinkMode;
import io.github.forgestove.mlog.content.processor.client.ProcessorTag;
import io.github.forgestove.mlog.content.processor.client.UnitMarker;
import io.github.forgestove.mlog.foundation.events.EditBoxFocus;
import io.github.forgestove.mlog.foundation.events.ResourcePackHandler;
import io.github.forgestove.mlog.foundation.gui.HoverTip;
import io.github.forgestove.mlog.foundation.gui.LogicCursor;
import io.github.forgestove.mlog.foundation.render.ModelOutline;
import io.github.forgestove.mlog.foundation.sound.ClientMusic;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
@Mod(value = MLog.ID, dist = Dist.CLIENT)
public class MLogClient {
	public MLogClient(IEventBus modBus) {
		modBus.addListener(MLogClientSetup::registerScreens);
		modBus.addListener(MLogClientSetup::registerRenderers);
		modBus.addListener(ModifyBakingResult.class, MLogClientSetup::modifyBakingResult);
		modBus.addListener(HoverTip::register);
		modBus.addListener(
			RegisterClientReloadListenersEvent.class,
			event -> event.registerReloadListener((ResourceManagerReloadListener) ModelOutline::reload)
		);
		modBus.addListener(ResourcePackHandler::register);
		var gameBus = NeoForge.EVENT_BUS;
		gameBus.addListener(LinkMode::onMouseButton);
		gameBus.addListener(LinkMode::onClientTick);
		gameBus.addListener(HoverTip::tick);
		gameBus.addListener(DisplayRenderer::onClientTick);
		gameBus.addListener(DisplayRenderer::onRenderLevel);
		gameBus.addListener(UnitMarker::onClientTick);
		gameBus.addListener(UnitMarker::onRenderLevel);
		gameBus.addListener(EditButtonRenderer::onClientTick);
		gameBus.addListener(EditButtonRenderer::onRenderLevel);
		gameBus.addListener(ProcessorTag::onRenderLevel);
		gameBus.addListener(LinkMode::onScreenOpening);
		gameBus.addListener(EventPriority.LOWEST, LinkMode::onRightClickBlock);
		gameBus.addListener(LinkMode::onRenderLevel);
		gameBus.addListener(ModelOutline::onRenderHighlight);
		gameBus.addListener(LogicCursor::reset);
		gameBus.addListener(LogicCursor::apply);
		gameBus.addListener(ClientMusic::onPlaySound);
		gameBus.addListener(EditBoxFocus::onMousePressed);
		gameBus.addListener(ClientMusic::onClientTick);
	}
}
