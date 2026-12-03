package io.github.forgestove.mlog.content.display.client;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import io.github.forgestove.mlog.content.processor.logic.DrawAlign;
import io.github.forgestove.mlog.content.processor.logic.DrawCmd;
import io.github.forgestove.mlog.content.processor.logic.GraphicsType;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderStateShard.EmptyTextureStateShard;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
/**
 * 画布的离屏缓冲。
 * 命令按到达顺序增量绘制，绘制结果与状态跨帧保留。
 */
public class DisplayBuffer {
	private static final float CHANNEL = 1F / 255F;
	/** 画布底色，与模型背板颜色一致。 */
	private static final int BACKGROUND = 0x565666;
	/** 已废弃的画布，延后一帧释放显存以避开正在绘制的批次。 */
	private static final List<DisplayBuffer> RETIRED = new ArrayList<>();
	private final RenderType renderType;
	private final PoseStack pose = new PoseStack();
	private int color = 0xFFFFFFFF;
	private float stroke = 1F;
	private RenderTarget target;
	private int width, height;
	public DisplayBuffer(int width, int height) {
		this.width = width;
		this.height = height;
		target = new TextureTarget(width, height, false, Minecraft.ON_OSX);
		// 顶点色和亮度都要提供
		// 光影包的回退程序缺少该属性时会渲染为透明材质
		renderType = RenderType.create(
			"mlog_tile_logic_display_canvas",
			DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,
			Mode.QUADS,
			1536,
			false,
			false,
			CompositeState.builder()
				// 屏幕颜色不受世界光照影响
				.setShaderState(new ShaderStateShard(GameRenderer::getPositionColorTexLightmapShader))
				// 直接绑定离屏颜色纹理，不经过贴图管理器
				// 否则纹理名注销后采样将回落至缺省贴图
				.setTextureState(new EmptyTextureStateShard(this::bind, () -> {}))
				// 缓冲的 alpha 会被内部混合破坏
				// 按不透明方式绘制，否则会透出后方方块
				.setTransparencyState(RenderStateShard.NO_TRANSPARENCY)
				.setCullState(RenderStateShard.NO_CULL)
				.setWriteMaskState(RenderStateShard.COLOR_DEPTH_WRITE)
				.createCompositeState(false)
		);
		filter();
		// 批次引用画布后马上就会采样，要先清除底色，避免暴露未初始化的显存
		reset();
	}
	/**
	 * 裁剪框会截断离屏绘制，清除与复制同样受影响。
	 * 返回进入前的裁剪状态供恢复。
	 */
	private static boolean offscreen() {
		var scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
		RenderSystem.disableScissor();
		return scissor;
	}
	private static void restoreScissor(boolean scissor) {
		if (scissor) GlStateManager._enableScissorTest();
	}
	private static void clear(int red, int green, int blue) {
		RenderSystem.clearColor(red * CHANNEL, green * CHANNEL, blue * CHANNEL, 1F);
		RenderSystem.clear(GlConst.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
	}
	/**
	 * 离屏绘制的混合函数。
	 * alpha 要按 {@code ONE/ONE_MINUS_SRC_ALPHA} 累积，否则全透明图形会破坏缓冲的 alpha。
	 */
	private static void blend() {
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(
			GlConst.GL_SRC_ALPHA,
			GlConst.GL_ONE_MINUS_SRC_ALPHA,
			GlConst.GL_ONE,
			GlConst.GL_ONE_MINUS_SRC_ALPHA
		);
	}
	/**
	 * 将画布 alpha 置为不透明。
	 * 字体批次以字形覆盖率写入 alpha，填充批次会丢弃 alpha 低于 0.1 的像素。
	 * alpha 无法通过混合恢复，要整体覆盖。
	 */
	private static void makeOpaque(int width, int height) {
		var builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		var matrix = new Matrix4f();
		builder.addVertex(matrix, 0F, 0F, 0F).setColor(0xFFFFFFFF);
		builder.addVertex(matrix, width, 0F, 0F).setColor(0xFFFFFFFF);
		builder.addVertex(matrix, width, height, 0F).setColor(0xFFFFFFFF);
		builder.addVertex(matrix, 0F, height, 0F).setColor(0xFFFFFFFF);
		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlConst.GL_ZERO, GlConst.GL_ONE, GlConst.GL_ONE, GlConst.GL_ZERO);
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferUploader.drawWithShader(builder.buildOrThrow());
		// 恢复离屏使用的混合函数，供后续帧使用
		blend();
	}
	private static void line(Batch batch, PoseStack pose, int color, double x0, double y0, double x1, double y1, float width) {
		var dx = x1 - x0;
		var dy = y1 - y0;
		var length = Math.sqrt(dx * dx + dy * dy);
		if (length < 1E-6) return;
		// 沿方向和垂直方向各取半个线宽，垂直方向即沿方向旋转 90°
		var half = width / 2;
		var ux = dx / length * half;
		var uy = dy / length * half;
		quad(
			batch,
			pose,
			color,
			x0 - ux - uy,
			y0 - uy + ux,
			x0 - ux + uy,
			y0 - uy - ux,
			x1 + ux + uy,
			y1 + uy - ux,
			x1 + ux - uy,
			y1 + uy + ux
		);
	}
	private static void regular(DrawCmd command, PoseStack pose, Batch batch, int color, float stroke, boolean outline) {
		var sides = Mth.clamp((int) command.p1(), 3, GraphicsType.MAX_SIDES);
		var radius = command.p2();
		var rotation = Math.toRadians(command.p3());
		var x = command.x();
		var y = command.y();
		var step = Math.PI * 2 / sides;
		// 轮廓内外半径分别按「半个线宽 / cos(半夹角)」向内、向外偏移，相邻两边的四边形在径向线上相接
		var miter = stroke / 2 / Math.cos(step / 2);
		var inner = radius - miter;
		var outer = radius + miter;
		for (var i = 0; i < sides; i++) {
			var from = rotation + i * step;
			var to = from + step;
			if (outline) {
				quad(
					batch,
					pose,
					color,
					x + Math.cos(from) * inner,
					y + Math.sin(from) * inner,
					x + Math.cos(to) * inner,
					y + Math.sin(to) * inner,
					x + Math.cos(to) * outer,
					y + Math.sin(to) * outer,
					x + Math.cos(from) * outer,
					y + Math.sin(from) * outer
				);
				continue;
			}
			var consumer = batch.builder();
			vertex(consumer, pose, color, x, y);
			vertex(consumer, pose, color, x + Math.cos(from) * radius, y + Math.sin(from) * radius);
			vertex(consumer, pose, color, x + Math.cos(to) * radius, y + Math.sin(to) * radius);
		}
	}
	private static void image(Batch batch, PoseStack pose, int color, DrawCmd command) {
		var packed = (int) command.p1() & 0x3FF | (int) command.p4() << 10;
		if (packed < 0) return;
		// 类型 0 为物品、1 为方块，编号取自各自的注册表
		var type = packed & 0x1F;
		var id = packed >> 5;
		var item = type == 1 ? BuiltInRegistries.BLOCK.byId(id).asItem() : BuiltInRegistries.ITEM.byId(id);
		if (item == Items.AIR) return;
		// 取物品的粒子图标
		// 物品与方块均有该贴图
		var sprite = ClientUtil.mc.getItemRenderer().getModel(new ItemStack(item), null, null, 0).getParticleIcon(ModelData.EMPTY);
		RenderSystem.setShaderTexture(0, sprite.atlasLocation());
		var rotation = Math.toRadians(command.p3());
		var cos = (float) Math.cos(rotation);
		var sin = (float) Math.sin(rotation);
		var half = (float) command.p2() / 2;
		var x = (float) command.x();
		var y = (float) command.y();
		// 图标的 v 轴向下、画布 y 轴向上，故上沿取 v1、下沿取 v0
		batch.vertex(pose, color, x + half * -cos + half * sin, y + half * -sin - half * cos, sprite.getU0(), sprite.getV1());
		batch.vertex(pose, color, x + half * cos + half * sin, y + half * sin - half * cos, sprite.getU1(), sprite.getV1());
		batch.vertex(pose, color, x + half * cos - half * sin, y + half * sin + half * cos, sprite.getU1(), sprite.getV0());
		batch.vertex(pose, color, x + half * -cos - half * sin, y + half * -sin + half * cos, sprite.getU0(), sprite.getV0());
	}
	private static void print(PoseStack pose, DrawCmd command, int color) {
		var text = command.text();
		if (text.isEmpty()) return;
		var font = ClientUtil.mc.font;
		var align = DrawAlign.values()[Mth.clamp((int) command.p1(), 0, DrawAlign.values().length - 1)];
		var lines = text.split("\n", -1);
		var lineHeight = font.lineHeight;
		// 画布 y 轴向上，对齐量向上累加
		// 整块文本的上沿即首行上沿
		var top = (float) (command.y() + align.vertical() * lines.length * lineHeight);
		var buffers = MultiBufferSource.immediate(new ByteBufferBuilder(1536));
		for (var i = 0; i < lines.length; i++) {
			var line = lines[i];
			var x = (float) (command.x() - align.horizontal() * font.width(line));
			// 字体的 y 轴向下，该行局部翻转后绘制到 y 轴向上的画布
			pose.pushPose();
			pose.translate(0F, top - i * lineHeight, 0F);
			pose.scale(1F, -1F, 1F);
			font.drawInBatch(
				Component.literal(line).getVisualOrderText(),
				x,
				0F,
				color,
				false,
				pose.last().pose(),
				buffers,
				DisplayMode.NORMAL,
				0,
				LightTexture.FULL_BRIGHT
			);
			pose.popPose();
		}
		buffers.endBatch();
	}
	/**
	 * 将命令中 0~255 的（红、绿、蓝、透明）折算为一个颜色值。
	 * {@link ARGB32#color} 的参数顺序为 alpha 在前。
	 */
	private static int channel(double r, double g, double b, double a) {
		return ARGB32.color(
			(int) Mth.clamp(a, 0D, 255D),
			(int) Mth.clamp(r, 0D, 255D),
			(int) Mth.clamp(g, 0D, 255D),
			(int) Mth.clamp(b, 0D, 255D)
		);
	}
	private static void quad(
		Batch batch,
		PoseStack pose,
		int color,
		double x0,
		double y0,
		double x1,
		double y1,
		double x2,
		double y2,
		double x3,
		double y3
	) {
		var consumer = batch.builder();
		vertex(consumer, pose, color, x0, y0);
		vertex(consumer, pose, color, x1, y1);
		vertex(consumer, pose, color, x2, y2);
		vertex(consumer, pose, color, x0, y0);
		vertex(consumer, pose, color, x2, y2);
		vertex(consumer, pose, color, x3, y3);
	}
	private static void quad(Batch batch, PoseStack pose, int color, double minX, double minY, double maxX, double maxY) {
		quad(batch, pose, color, minX, minY, maxX, minY, maxX, maxY, minX, maxY);
	}
	private static void vertex(VertexConsumer consumer, PoseStack pose, int color, double x, double y) {
		consumer.addVertex(pose.last(), (float) x, (float) y, 0F).setColor(color);
	}
	public static void releaseRetired() {
		if (RETIRED.isEmpty()) return;
		for (var buffer : RETIRED) buffer.close();
		RETIRED.clear();
	}
	private void bind() {
		RenderSystem.setShaderTexture(0, target.getColorTextureId());
	}
	/**
	 * 按最近邻采样。
	 * 画布与贴图像素为一比一，插值会模糊边缘。
	 */
	private void filter() {
		RenderSystem.activeTexture(GlConst.GL_TEXTURE0);
		GlStateManager._bindTexture(target.getColorTextureId());
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
		GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
	}
	private void reset() {
		fillBackground();
		color = 0xFFFFFFFF;
		stroke = 1F;
		pose.setIdentity();
	}
	private void fillBackground() {
		var scissor = offscreen();
		target.bindWrite(true);
		clear(BACKGROUND >> 16 & 0xFF, BACKGROUND >> 8 & 0xFF, BACKGROUND & 0xFF);
		restoreScissor(scissor);
		ClientUtil.mc.getMainRenderTarget().bindWrite(true);
	}
	/** 越界部分由 GL 裁剪，此处不进行边界检查。 */
	public void copyFrom(DisplayBuffer source, int dx, int dy) {
		blitFrom(source.target, source.width, source.height, dx, dy);
		ClientUtil.mc.getMainRenderTarget().bindWrite(true);
	}
	/** 调用方负责恢复帧缓冲绑定。 */
	private void blitFrom(RenderTarget source, int sourceWidth, int sourceHeight, int dx, int dy) {
		var scissor = offscreen();
		target.bindWrite(true);
		GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, source.frameBufferId);
		GlStateManager._glBlitFrameBuffer(
			0,
			0,
			sourceWidth,
			sourceHeight,
			dx,
			dy,
			dx + sourceWidth,
			dy + sourceHeight,
			GL11.GL_COLOR_BUFFER_BIT,
			GL11.GL_NEAREST
		);
		restoreScissor(scissor);
	}
	private void replay(List<DrawCmd> commands, Batch shapes, Batch images) {
		for (var command : commands)
			switch (command.type()) {
				case clear -> {
					// 清屏会丢弃已经积累的图形，要先按顺序提交
					shapes.flush();
					images.flush();
					clear((int) command.x(), (int) command.y(), (int) command.p1());
				}
				case color -> color = channel(command.x(), command.y(), command.p1(), command.p2());
				case stroke -> stroke = (float) command.x();
				case line -> {
					images.flush();
					line(shapes, pose, color, command.x(), command.y(), command.p1(), command.p2(), stroke);
				}
				case rect -> {
					images.flush();
					var bounds = new Bounds(command);
					quad(shapes, pose, color, bounds.minX(), bounds.minY(), bounds.maxX(), bounds.maxY());
				}
				case lineRect -> {
					images.flush();
					// 四条边沿矩形内侧绘制，四角由相邻两边各覆盖一次
					var bounds = new Bounds(command);
					quad(shapes, pose, color, bounds.minX(), bounds.minY(), bounds.maxX(), bounds.minY() + stroke);
					quad(shapes, pose, color, bounds.minX(), bounds.maxY() - stroke, bounds.maxX(), bounds.maxY());
					quad(shapes, pose, color, bounds.maxX() - stroke, bounds.minY(), bounds.maxX(), bounds.maxY());
					quad(shapes, pose, color, bounds.minX(), bounds.minY(), bounds.minX() + stroke, bounds.maxY());
				}
				case poly, linePoly -> {
					images.flush();
					regular(command, pose, shapes, color, stroke, command.type() == GraphicsType.linePoly);
				}
				case triangle -> {
					images.flush();
					var consumer = shapes.builder();
					vertex(consumer, pose, color, command.x(), command.y());
					vertex(consumer, pose, color, command.p1(), command.p2());
					vertex(consumer, pose, color, command.p3(), command.p4());
				}
				case image -> {
					shapes.flush();
					// 贴图在批次提交时绑定，图标属于不同的图集，要先提交上一批
					images.flush();
					image(images, pose, color, command);
				}
				case print -> {
					shapes.flush();
					images.flush();
					print(pose, command, color);
				}
				case translate -> pose.translate((float) command.x(), (float) command.y(), 0F);
				case scale ->
					pose.scale((float) (command.x() * GraphicsType.SCALE_STEP), (float) (command.y() * GraphicsType.SCALE_STEP), 1F);
				case rotate -> pose.mulPose(Axis.ZP.rotationDegrees((float) command.p1()));
				case reset -> pose.setIdentity();
			}
	}
	/**
	 * 尺寸变化时在原缓冲上重建离屏目标。
	 * 替换缓冲会使已提交的批次引用已销毁的纹理。
	 */
	public void resize(int width, int height, int dx, int dy) {
		if (matches(width, height)) return;
		var previous = target;
		var previousWidth = this.width;
		var previousHeight = this.height;
		this.width = width;
		this.height = height;
		target = new TextureTarget(width, height, false, Minecraft.ON_OSX);
		filter();
		fillBackground();
		blitFrom(previous, previousWidth, previousHeight, dx, dy);
		// destroyBuffers 会把帧缓冲绑定回 0，恢复要放在它后面
		previous.destroyBuffers();
		ClientUtil.mc.getMainRenderTarget().bindWrite(true);
	}
	public boolean matches(int width, int height) {
		return this.width == width && this.height == height;
	}
	public void close() {
		target.destroyBuffers();
		// destroyBuffers 会将帧缓冲绑定回 0
		// 不恢复则本帧剩余绘制写入屏幕帧缓冲
		ClientUtil.mc.getMainRenderTarget().bindWrite(true);
	}
	/** 本帧仍可能被绘制，故推迟至下一次渲染前释放。 */
	public void retire() {
		RETIRED.add(this);
	}
	public RenderType renderType() {
		return renderType;
	}
	/**
	 * 将命令增量绘制到画布，原点在左下、y 轴向上。
	 * 不进行半格平移，否则奇数尺寸图形会偏移。
	 */
	public void apply(List<DrawCmd> commands) {
		var main = ClientUtil.mc.getMainRenderTarget();
		target.bindWrite(true);
		var scissor = offscreen();
		RenderSystem.backupProjectionMatrix();
		RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0F, width, 0F, height, -1000, 1000), VertexSorting.ORTHOGRAPHIC_Z);
		var stack = RenderSystem.getModelViewStack();
		stack.pushMatrix();
		stack.identity();
		RenderSystem.applyModelViewMatrix();
		blend();
		RenderSystem.disableCull();
		RenderSystem.disableDepthTest();
		var shapes = new Batch(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR, GameRenderer::getPositionColorShader);
		var images = new Batch(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR, GameRenderer::getPositionTexColorShader);
		replay(commands, shapes, images);
		shapes.flush();
		images.flush();
		// 结束时将 alpha 置为不透明
		// 低于 0.1 的边缘会被填充批次的 alpha 测试丢弃
		makeOpaque(width, height);
		RenderSystem.enableDepthTest();
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
		stack.popMatrix();
		RenderSystem.applyModelViewMatrix();
		RenderSystem.restoreProjectionMatrix();
		restoreScissor(scissor);
		main.bindWrite(true);
	}
	/**
	 * {@code (x, y)} 为矩形的左下角边界。
	 * 以中心定位会使 1×1 矩形位于采样格之外。
	 */
	private record Bounds(double minX, double minY, double maxX, double maxY) {
		private Bounds(DrawCmd command) {
			this(command.x(), command.y(), command.x() + command.p1(), command.y() + command.p2());
		}
	}
	/**
	 * 累积的一批顶点。
	 * 两类图形的顶点格式不同，无法合并，换批时按顺序分别绘制。
	 */
	private static class Batch {
		private final Mode mode;
		private final VertexFormat format;
		private final Supplier<ShaderInstance> shader;
		private BufferBuilder builder;
		private boolean used;
		private Batch(Mode mode, VertexFormat format, Supplier<ShaderInstance> shader) {
			this.mode = mode;
			this.format = format;
			this.shader = shader;
			builder = Tesselator.getInstance().begin(mode, format);
		}
		private void vertex(PoseStack pose, int color, float x, float y, float u, float v) {
			builder().addVertex(pose.last(), x, y, 0F).setColor(color).setUv(u, v);
		}
		/** 返回本批的构建器，调用后本批视为非空。 */
		private VertexConsumer builder() {
			used = true;
			return builder;
		}
		private void flush() {
			if (!used) return;
			// 文本批次经 RenderType 提交时会关闭混合
			// 不恢复则后续图形不参与混合
			blend();
			RenderSystem.setShader(shader);
			BufferUploader.drawWithShader(builder.buildOrThrow());
			builder = Tesselator.getInstance().begin(mode, format);
			used = false;
		}
	}
}
