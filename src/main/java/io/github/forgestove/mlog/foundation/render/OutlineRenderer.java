package io.github.forgestove.mlog.foundation.render;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
public class OutlineRenderer {
	/** 参与深度测试但不写入深度，层次由 {@link #LAYER_BIAS} 处理。 */
	private static final RenderType RANGE = RenderTypes.RANGE;
	/**
	 * 平面矩形专用。
	 * 线框使用实体着色器，方向光会降低亮度。
	 */
	private static final RenderType RECT = RenderTypes.RECT;
	/**
	 * 穿透方块的平面矩形（链接名下划线）。
	 * 不测也不写深度，否则将被方块深度遮挡。
	 */
	private static final RenderType SEE_THROUGH = RenderTypes.SEE_THROUGH;
	private static final RenderType TRIANGLE = RenderTypes.TRIANGLE;
	/** 范围线框描边的宽度，外层粗灰、内层细主色，宽度比为 3 : 1。 */
	private static final float OUTLINE_W = 3 / 32F, LINE_W = 1 / 32F;
	/** 主色层沿视线朝相机偏移的距离，取 1/8 格以覆盖灰色描边。 */
	private static final float LAYER_BIAS = 1 / 8F;
	/**
	 * {@code pose} 里只有相机旋转，顶点坐标要先减去 {@code camera} 才能转换到这个坐标系。
	 * {@code bias} 为每个顶点沿视线朝相机偏移的距离，使后绘制的层覆盖先绘制的层。
	 */
	private static void boxEdges(VertexConsumer consumer, Pose pose, Vec3 camera, AABB box, float width, int color, float bias) {
		var minX = (float) (box.minX - camera.x);
		var minY = (float) (box.minY - camera.y);
		var minZ = (float) (box.minZ - camera.z);
		var maxX = (float) (box.maxX - camera.x);
		var maxY = (float) (box.maxY - camera.y);
		var maxZ = (float) (box.maxZ - camera.z);
		var red = ARGB32.red(color) / 255F;
		var green = ARGB32.green(color) / 255F;
		var blue = ARGB32.blue(color) / 255F;
		var alpha = ARGB32.alpha(color) / 255F;
		edge(pose, consumer, minX, minY, minZ, maxX, minY, minZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, minX, minY, maxZ, maxX, minY, maxZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, minX, maxY, minZ, maxX, maxY, minZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, minX, maxY, maxZ, maxX, maxY, maxZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, minX, minY, minZ, minX, maxY, minZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, maxX, minY, minZ, maxX, maxY, minZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, minX, minY, maxZ, minX, maxY, maxZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, maxX, minY, maxZ, maxX, maxY, maxZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, minX, minY, minZ, minX, minY, maxZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, maxX, minY, minZ, maxX, minY, maxZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, minX, maxY, minZ, minX, maxY, maxZ, width, red, green, blue, alpha, bias);
		edge(pose, consumer, maxX, maxY, minZ, maxX, maxY, maxZ, width, red, green, blue, alpha, bias);
	}
	private static void edge(
		Pose pose,
		VertexConsumer consumer,
		float x0,
		float y0,
		float z0,
		float x1,
		float y1,
		float z1,
		float width,
		float red,
		float green,
		float blue,
		float alpha,
		float bias
	) {
		var half = width / 2;
		var minX = Math.min(x0, x1) - half;
		var minY = Math.min(y0, y1) - half;
		var minZ = Math.min(z0, z1) - half;
		var maxX = Math.max(x0, x1) + half;
		var maxY = Math.max(y0, y1) + half;
		var maxZ = Math.max(z0, z1) + half;
		box(pose, consumer, minX, minY, minZ, maxX, maxY, maxZ, red, green, blue, alpha, bias);
	}
	private static void box(
		Pose pose,
		VertexConsumer consumer,
		float minX,
		float minY,
		float minZ,
		float maxX,
		float maxY,
		float maxZ,
		float red,
		float green,
		float blue,
		float alpha,
		float bias
	) {
		quad(pose, consumer, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ, red, green, blue, alpha, bias);
		quad(pose, consumer, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ, red, green, blue, alpha, bias);
		quad(pose, consumer, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ, red, green, blue, alpha, bias);
		quad(pose, consumer, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ, red, green, blue, alpha, bias);
		quad(pose, consumer, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ, red, green, blue, alpha, bias);
		quad(pose, consumer, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ, red, green, blue, alpha, bias);
	}
	private static void quad(
		Pose pose,
		VertexConsumer consumer,
		float x0,
		float y0,
		float z0,
		float x1,
		float y1,
		float z1,
		float x2,
		float y2,
		float z2,
		float x3,
		float y3,
		float z3,
		float red,
		float green,
		float blue,
		float alpha,
		float bias
	) {
		vertex(pose, consumer, x0, y0, z0, red, green, blue, alpha, bias);
		vertex(pose, consumer, x1, y1, z1, red, green, blue, alpha, bias);
		vertex(pose, consumer, x2, y2, z2, red, green, blue, alpha, bias);
		vertex(pose, consumer, x3, y3, z3, red, green, blue, alpha, bias);
	}
	private static void vertex(
		Pose pose,
		VertexConsumer consumer,
		float x,
		float y,
		float z,
		float red,
		float green,
		float blue,
		float alpha,
		float bias
	) {
		// 相机在该坐标系原点，朝原点偏移即沿视线前移
		if (bias != 0F) {
			var distance = Mth.sqrt(x * x + y * y + z * z);
			if (distance > 1E-4F) {
				var scale = bias / distance;
				x -= x * scale;
				y -= y * scale;
				z -= z * scale;
			}
		}
		consumer.addVertex(pose, x, y, z)
			.setColor(red, green, blue, alpha)
			.setUv(0F, 0F)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(LightTexture.FULL_BRIGHT)
			.setNormal(pose, 0F, 1F, 0F);
	}
	/**
	 * 仅绘制一层。
	 * {@code outline} 为真时绘制外层粗线，否则绘制带相机偏置的主色细线。
	 * 相邻的框要先绘制全部外层，再统一绘制主色层。
	 */
	public static void renderBoxLayer(PoseStack pose, Vec3 camera, AABB box, boolean outline, int color) {
		var buffers = ClientUtil.mc.renderBuffers().bufferSource();
		var consumer = buffers.getBuffer(RANGE);
		boxEdges(consumer, pose.last(), camera, box, outline ? OUTLINE_W : LINE_W, color, outline ? 0F : LAYER_BIAS);
		buffers.endBatch(RANGE);
	}
	/**
	 * 带描边的方块体积线框，用于连接范围。
	 * 外层粗描边、内层细主色。
	 */
	public static void renderOutlinedBox(PoseStack pose, Vec3 camera, AABB box, int outlineColor, int color) {
		var buffers = ClientUtil.mc.renderBuffers().bufferSource();
		var consumer = buffers.getBuffer(RANGE);
		var pose1 = pose.last();
		boxEdges(consumer, pose1, camera, box, OUTLINE_W, outlineColor, 0F);
		boxEdges(consumer, pose1, camera, box, LINE_W, color, LAYER_BIAS);
		buffers.endBatch(RANGE);
	}
	/**
	 * 任意朝向的实心四边形，顶点按世界坐标给出。
	 * 该 pose 属世界空间，不可作为 XY 平面使用。
	 */
	public static void renderQuad(Pose pose, Vec3 camera, int color, Vec3... points) {
		if (points.length < 3) return;
		var buffers = ClientUtil.mc.renderBuffers().bufferSource();
		var consumer = buffers.getBuffer(RECT);
		var red = ARGB32.red(color) / 255F;
		var green = ARGB32.green(color) / 255F;
		var blue = ARGB32.blue(color) / 255F;
		var alpha = ARGB32.alpha(color) / 255F;
		// 减去相机后转换至 pose 所属坐标系
		for (var point : points)
			planeVertex(
				pose,
				consumer,
				(float) (point.x - camera.x),
				(float) (point.y - camera.y),
				(float) (point.z - camera.z),
				red,
				green,
				blue,
				alpha
			);
		buffers.endBatch(RECT);
	}
	/**
	 * 任意朝向的实心三角形，顶点按世界坐标给出。
	 * 用于单位旁的指示箭头。
	 */
	public static void renderTriangle(Pose pose, Vec3 camera, int color, Vec3 a, Vec3 b, Vec3 c) {
		var buffers = ClientUtil.mc.renderBuffers().bufferSource();
		var consumer = buffers.getBuffer(TRIANGLE);
		var red = ARGB32.red(color) / 255F;
		var green = ARGB32.green(color) / 255F;
		var blue = ARGB32.blue(color) / 255F;
		var alpha = ARGB32.alpha(color) / 255F;
		for (var point : new Vec3[]{a, b, c})
			planeVertex(
				pose,
				consumer,
				(float) (point.x - camera.x),
				(float) (point.y - camera.y),
				(float) (point.z - camera.z),
				red,
				green,
				blue,
				alpha
			);
		buffers.endBatch(TRIANGLE);
	}
	private static void planeVertex(
		Pose pose,
		VertexConsumer consumer,
		float x,
		float y,
		float z,
		float red,
		float green,
		float blue,
		float alpha
	) {
		consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha);
	}
	/** 在 pose 的 XY 平面上绘制实心矩形，用于文字下划线。 */
	public static void renderRect(Pose pose, float minX, float minY, float maxX, float maxY, int color) {
		var buffers = ClientUtil.mc.renderBuffers().bufferSource();
		rect(buffers.getBuffer(SEE_THROUGH), pose, minX, minY, maxX, maxY, color);
		buffers.endBatch(SEE_THROUGH);
	}
	private static void rect(VertexConsumer consumer, Pose pose, float minX, float minY, float maxX, float maxY, int color) {
		var red = ARGB32.red(color) / 255F;
		var green = ARGB32.green(color) / 255F;
		var blue = ARGB32.blue(color) / 255F;
		var alpha = ARGB32.alpha(color) / 255F;
		rectVertex(pose, consumer, minX, minY, red, green, blue, alpha);
		rectVertex(pose, consumer, maxX, minY, red, green, blue, alpha);
		rectVertex(pose, consumer, maxX, maxY, red, green, blue, alpha);
		rectVertex(pose, consumer, minX, maxY, red, green, blue, alpha);
	}
	private static void rectVertex(Pose pose, VertexConsumer consumer, float x, float y, float red, float green, float blue, float alpha) {
		consumer.addVertex(pose, x, y, 0F).setColor(red, green, blue, alpha);
	}
	/**
	 * 四条边分别绘制、互不重叠。
	 * 以整块大矩形代替时深度相同，遮挡关系仅取决于绘制顺序，会出现闪烁。
	 */
	public static void renderFrame(Pose pose, float minX, float minY, float maxX, float maxY, float thickness, int color) {
		var buffers = ClientUtil.mc.renderBuffers().bufferSource();
		var consumer = buffers.getBuffer(SEE_THROUGH);
		rect(consumer, pose, minX - thickness, minY - thickness, maxX + thickness, minY, color);
		rect(consumer, pose, minX - thickness, maxY, maxX + thickness, maxY + thickness, color);
		rect(consumer, pose, minX - thickness, minY, minX, maxY, color);
		rect(consumer, pose, maxX, minY, maxX + thickness, maxY, color);
		buffers.endBatch(SEE_THROUGH);
	}
	private static class RenderTypes extends RenderType {
		private static final RenderType RANGE = create(
			"mlog_range",
			DefaultVertexFormat.NEW_ENTITY,
			Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
				.setShaderState(RENDERTYPE_ENTITY_SOLID_SHADER)
				.setTextureState(new TextureStateShard(ResourceLocation.withDefaultNamespace("textures/misc/white.png"), false, false))
				.setCullState(NO_CULL)
				.setDepthTestState(LEQUAL_DEPTH_TEST)
				.setWriteMaskState(COLOR_WRITE)
				.setLightmapState(LIGHTMAP)
				.setOverlayState(OVERLAY)
				.createCompositeState(false)
		);
		private static final RenderType RECT = create(
			"mlog_rect",
			DefaultVertexFormat.POSITION_COLOR,
			Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				// 文字所用 pose 的 y 为负缩放，绕序相反，默认剔除会移除整个矩形
				.setCullState(NO_CULL).createCompositeState(false)
		);
		/**
		 * 单位指示箭头。
		 * 三角面不测深度，避免被单位自身或地面遮挡。
		 */
		private static final RenderType TRIANGLE = create(
			"mlog_rect_triangle",
			DefaultVertexFormat.POSITION_COLOR,
			Mode.TRIANGLES,
			256,
			false,
			false,
			CompositeState.builder()
				.setShaderState(POSITION_COLOR_SHADER)
				.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				.setDepthTestState(NO_DEPTH_TEST)
				.setWriteMaskState(COLOR_WRITE)
				.setCullState(NO_CULL)
				.createCompositeState(false)
		);
		private static final RenderType SEE_THROUGH = create(
			"mlog_rect_see_through",
			DefaultVertexFormat.POSITION_COLOR,
			Mode.QUADS,
			256,
			false,
			false,
			CompositeState.builder()
				.setShaderState(POSITION_COLOR_SHADER)
				.setTransparencyState(TRANSLUCENT_TRANSPARENCY)
				.setDepthTestState(NO_DEPTH_TEST)
				.setWriteMaskState(COLOR_WRITE)
				.setCullState(NO_CULL)
				.createCompositeState(false)
		);
		private RenderTypes(
			String name,
			VertexFormat format,
			Mode mode,
			int bufferSize,
			boolean affectsCrumbling,
			boolean sortOnUpload,
			Runnable setupState,
			Runnable clearState
		) {
			super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
		}
	}
}
