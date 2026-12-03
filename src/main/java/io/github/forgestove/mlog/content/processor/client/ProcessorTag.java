package io.github.forgestove.mlog.content.processor.client;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.forgestove.mlog.content.processor.AbstractProcessorBlockEntity;
import io.github.forgestove.mlog.content.processor.WorldProcessorBlock;
import io.github.forgestove.mlog.foundation.gui.LogicColors;
import io.github.forgestove.mlog.foundation.gui.LogicFont;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
public class ProcessorTag {
	
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != Stage.AFTER_WEATHER) return;
		var level = ClientUtil.mc.level;
		var player = ClientUtil.mc.player;
		if (level == null || player == null) return;
		if (!(ClientUtil.mc.hitResult instanceof BlockHitResult hit) || hit.getType() != Type.BLOCK) return;
		var pos = hit.getBlockPos();
		if (!(level.getBlockState(pos).getBlock() instanceof WorldProcessorBlock)) return;
		if (!player.canUseGameMasterBlocks()) return;
		if (!(level.getBlockEntity(pos) instanceof AbstractProcessorBlockEntity processor)) return;
		var tag = processor.getTag();
		if (tag.isEmpty()) return;
		var pose = event.getPoseStack();
		var cam = event.getCamera().getPosition();
		var buffers = ClientUtil.mc.renderBuffers().bufferSource();
		pose.pushPose();
		pose.last().pose().identity();
		pose.last().normal().identity();
		draw(pose, cam, buffers, Vec3.atLowerCornerOf(pos).add(0.5, 1.25, 0.5), tag);
		pose.popPose();
		buffers.endBatch();
	}
	private static void draw(PoseStack pose, Vec3 cam, MultiBufferSource buffers, Vec3 at, String tag) {
		var text = LogicFont.literal(tag);
		var width = LogicFont.width(text);
		pose.pushPose();
		pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
		// 顶点经全局视图矩阵变换，取其旋转的逆使字形位于屏幕平面
		var view = new Quaternionf().setFromNormalized(new Matrix3f(RenderSystem.getModelViewMatrix()));
		pose.mulPose(view.conjugate());
		pose.scale(0.025F, -0.025F, 0.025F);
		ClientUtil.mc.font.drawInBatch(
			text,
			-width / 2F,
			0F,
			LogicColors.PROCESSOR_TAG,
			false,
			pose.last().pose(),
			buffers,
			DisplayMode.SEE_THROUGH,
			0,
			LightTexture.FULL_BRIGHT
		);
		pose.popPose();
	}
}
