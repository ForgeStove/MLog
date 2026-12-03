package io.github.forgestove.mlog;
import io.github.forgestove.mlog.content.display.client.DisplayRenderer;
import io.github.forgestove.mlog.content.display.client.DisplayScreenModel;
import io.github.forgestove.mlog.content.processor.client.ProcessorScreen;
import io.github.forgestove.mlog.foundation.registration.MLogBlockEntities;
import io.github.forgestove.mlog.foundation.registration.MLogMenus;
import io.github.forgestove.mlog.foundation.utility.Mods;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
public class MLogClientSetup {
	private static final ResourceLocation TILE_LOGIC_DISPLAY = Mods.mlog.rl("tile_logic_display");
	public static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(MLogMenus.PROCESSOR.get(), ProcessorScreen::new);
	}
	public static void registerRenderers(RegisterRenderers event) {
		event.registerBlockEntityRenderer(MLogBlockEntities.TILE_LOGIC_DISPLAY.get(), context -> new DisplayRenderer());
	}
	public static void modifyBakingResult(ModifyBakingResult event) {
		event.getModels().replaceAll((location, model) -> {
			if (!TILE_LOGIC_DISPLAY.equals(location.id())) return model;
			return model instanceof DisplayScreenModel ? model : new DisplayScreenModel(model);
		});
	}
}
