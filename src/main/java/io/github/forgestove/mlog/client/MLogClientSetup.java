package io.github.forgestove.mlog.client;
import io.github.forgestove.mlog.client.gui.ProcessorScreen;
import io.github.forgestove.mlog.client.render.DisplayRenderer;
import io.github.forgestove.mlog.client.render.DisplayScreenModel;
import io.github.forgestove.mlog.core.register.MLogBlockEntities;
import io.github.forgestove.mlog.core.register.MLogMenus;
import io.github.forgestove.mlog.core.util.MLogUtil;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
public class MLogClientSetup {
	/** 烘焙结果表的键为「方块名 + 属性串」，对应方块而非模型。 */
	private static final ResourceLocation TILE_LOGIC_DISPLAY = MLogUtil.getMLogRes("tile_logic_display");
	public static void registerScreens(RegisterMenuScreensEvent event) {
		event.register(MLogMenus.PROCESSOR.get(), ProcessorScreen::new);
	}
	public static void registerRenderers(RegisterRenderers event) {
		event.registerBlockEntityRenderer(MLogBlockEntities.TILE_LOGIC_DISPLAY.get(), context -> new DisplayRenderer());
	}
	/**
	 * 屏幕面要根据邻居切换方格图上的一格。
	 * 将模型再包一层，连接位与 UV 修改均在该层完成。
	 */
	public static void modifyBakingResult(ModifyBakingResult event) {
		event.getModels().replaceAll((location, model) -> {
			if (!TILE_LOGIC_DISPLAY.equals(location.id())) return model;
			// 同一模型会被多个变体共用，不得重复包装
			return model instanceof DisplayScreenModel ? model : new DisplayScreenModel(model);
		});
	}
}
