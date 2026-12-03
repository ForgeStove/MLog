package io.github.forgestove.mlog.content.processor.client;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.forgestove.mlog.foundation.gui.LogicColors;
import io.github.forgestove.mlog.foundation.gui.LogicFont;
import io.github.forgestove.mlog.foundation.networking.UnitOwnerRequestPayload;
import io.github.forgestove.mlog.foundation.render.OutlineRenderer;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
/** 准星指向受处理器控制的单位时，在单位旁绘制指向处理器的箭头，并为处理器绘制橙色描边。 */
public class UnitMarker {
	/** 三角外接圆半径与灰色描边的外扩量，单位为格。 */
	private static final float ARROW_RADIUS = 0.2F, ARROW_OUTLINE = 0.1F;
	/**
	 * 控制来源按实体 id 缓存。
	 * 悬停时仅查询一次，之后的变化由服务端推送。
	 */
	private static final Map<Integer, BlockPos> OWNERS = new HashMap<>();
	/**
	 * 上一次 tick 所在的世界。
	 * 实体 id 在不同 Level 之间可能重复，切换时要清空缓存。
	 */
	private static @Nullable Level lastLevel;
	private static int hovered = -1;
	public static void onClientTick(Post ignoredEvent) {
		if (ClientUtil.mc.level != lastLevel) {
			lastLevel = ClientUtil.mc.level;
			OWNERS.clear();
			hovered = -1;
		}
		var level = ClientUtil.mc.level;
		if (level == null || ClientUtil.mc.player == null || LinkMode.active()) {
			hovered = -1;
			return;
		}
		// 仅有 Mob 可能受控制，指向其它实体时不查询
		var id = ClientUtil.mc.crosshairPickEntity instanceof Mob mob ? mob.getId() : -1;
		if (id == hovered) return;
		hovered = id;
		// 首次指向该实体时查询一次
		// 覆盖追踪开始前已受控、不会再有推送的情况
		if (id >= 0) PacketDistributor.sendToServer(new UnitOwnerRequestPayload(id));
	}
	/**
	 * 服务端推送或应答。
	 * 更新缓存，空值表示控制已解除。
	 */
	public static void applyOwner(int entityId, @Nullable BlockPos pos) {
		if (pos == null) OWNERS.remove(entityId);
		else OWNERS.put(entityId, pos);
	}
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() != Stage.AFTER_WEATHER || LinkMode.active()) return;
		var pos = OWNERS.get(hovered);
		if (pos == null) return;
		var level = ClientUtil.mc.level;
		if (level == null) return;
		var entity = level.getEntity(hovered);
		if (entity == null) return;
		var pose = event.getPoseStack();
		var camera = event.getCamera();
		var cam = camera.getPosition();
		pose.pushPose();
		pose.last().pose().identity();
		pose.last().normal().identity();
		var shape = level.getBlockState(pos).getShape(level, pos);
		// 与链接范围一致
		// 外层深色描边、内层主色细线
		OutlineRenderer.renderOutlinedBox(
			pose,
			cam,
			shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos),
			LogicFont.outlineColor(LogicColors.ACCENT),
			LogicColors.ACCENT
		);
		// 位置按 partial tick 插值，否则标记将比单位模型滞后一 tick
		var partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
		var shift = entity.getPosition(partial).subtract(entity.position());
		var from = entity.getBoundingBox().getCenter().add(shift);
		var to = Vec3.atCenterOf(pos);
		var delta = to.subtract(from);
		// 箭头中心距单位为 hitSize * 2
		// 距离不足时箭头会越过处理器，此时不绘制
		var length = Math.max(entity.getBbWidth() * 2F, 1F);
		if (delta.length() > length) renderArrow(pose, camera, cam, from.add(delta.normalize().scale(length)), delta.normalize());
		pose.popPose();
	}
	/**
	 * 正三角形按相机基向量定位。
	 * 一个顶点指向处理器，整体投影至屏幕平面。
	 */
	private static void renderArrow(PoseStack pose, Camera camera, Vec3 cam, Vec3 center, Vec3 direction) {
		var look = new Vec3(camera.getLookVector());
		var up = new Vec3(camera.getUpVector());
		var screenDir = direction.subtract(look.scale(direction.dot(look)));
		screenDir = screenDir.lengthSqr() < 1E-6 ? up : screenDir.normalize();
		var side = look.cross(screenDir).normalize();
		// 一个顶点在前，另两个在后方 ±120 度
		var back = screenDir.scale(-0.5F);
		var across = side.scale(0.8660254F);
		var outline = ARROW_RADIUS + ARROW_OUTLINE;
		OutlineRenderer.renderTriangle(
			pose.last(),
			cam,
			LogicColors.GRAY,
			center.add(screenDir.scale(outline)),
			center.add(back.add(across).scale(outline)),
			center.add(back.subtract(across).scale(outline))
		);
		OutlineRenderer.renderTriangle(
			pose.last(),
			cam,
			LogicColors.ACCENT,
			center.add(screenDir.scale(ARROW_RADIUS)),
			center.add(back.add(across).scale(ARROW_RADIUS)),
			center.add(back.subtract(across).scale(ARROW_RADIUS))
		);
	}
}
