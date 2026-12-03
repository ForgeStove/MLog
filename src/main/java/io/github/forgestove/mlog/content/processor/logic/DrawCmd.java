package io.github.forgestove.mlog.content.processor.logic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
/**
 * 传输为 1 字节类型 + 6 个单精度分量 + 变长文本，单条约 25 字节。
 * 坐标降为单精度是因为画布只有几百像素，精度足够而体积减半。
 * {@code print} 的字形尺寸由客户端掌握，逐字符展开故留在渲染时做。
 */
public record DrawCmd(GraphicsType type, double x, double y, double p1, double p2, double p3, double p4, String text) {
	/** 编码时长度在前。 */
	public static final StreamCodec<FriendlyByteBuf, List<DrawCmd>> LIST_CODEC = StreamCodec.of(DrawCmd::writeAll, DrawCmd::readAll);
	/** 防止坏包声明的长度导致内存耗尽。 */
	private static final int MAX_BATCH = 1024;
	/** 分量的次序为 {@code x, y, p1..p4}。 */
	private static final int FIELDS = 6;
	public DrawCmd(GraphicsType type, double x, double y, double p1, double p2, double p3, double p4) {
		this(type, x, y, p1, p2, p3, p4, "");
	}
	/**
	 * 类型无法识别时返回 {@code null}。
	 * 此时字段数未知、无法定位后续命令的起点，调用方要中止这一批。
	 */
	public static @Nullable DrawCmd read(FriendlyByteBuf buf) {
		var ordinal = buf.readByte();
		var types = GraphicsType.values();
		if (ordinal < 0 || ordinal >= types.length) return null;
		var type = types[ordinal];
		var values = new float[FIELDS];
		switch (type) {
			case reset -> {}
			case rotate -> values[2] = buf.readFloat();
			case stroke -> read(buf, values, 1);
			case translate, scale -> read(buf, values, 2);
			case clear, print -> read(buf, values, 3);
			case color, line, rect, lineRect -> read(buf, values, 4);
			case poly, linePoly -> read(buf, values, 5);
			case triangle, image, col -> read(buf, values, 6);
		}
		return new DrawCmd(type, values[0], values[1], values[2], values[3], values[4], values[5], buf.readUtf());
	}
	private static void read(FriendlyByteBuf buf, float[] values, int count) {
		for (var i = 0; i < count; i++) values[i] = buf.readFloat();
	}
	private static void writeAll(FriendlyByteBuf buf, List<DrawCmd> commands) {
		buf.writeVarInt(commands.size());
		for (var command : commands) command.write(buf);
	}
	private static List<DrawCmd> readAll(FriendlyByteBuf buf) {
		var size = Math.min(buf.readVarInt(), MAX_BATCH);
		var commands = new ArrayList<DrawCmd>(size);
		for (var i = 0; i < size; i++) {
			var command = read(buf);
			if (command == null) return commands;
			commands.add(command);
		}
		return commands;
	}
	public void write(FriendlyByteBuf buf) {
		buf.writeByte(type.ordinal());
		// 只写本类型用得到的字段
		switch (type) {
			case reset -> {}
			case rotate -> buf.writeFloat((float) p1);
			case stroke -> write(buf, 1);
			case translate, scale -> write(buf, 2);
			case clear, print -> write(buf, 3);
			case color, line, rect, lineRect -> write(buf, 4);
			case poly, linePoly -> write(buf, 5);
			// col 仅在指令层存在，显示端不会收到
			// 把它和写满六个操作数的分支放在一起，避免漏掉分支
			case triangle, image, col -> write(buf, 6);
		}
		buf.writeUtf(text);
	}
	private void write(FriendlyByteBuf buf, int count) {
		for (var i = 0; i < count; i++) buf.writeFloat((float) component(i));
	}
	private double component(int index) {
		return switch (index) {
			case 0 -> x;
			case 1 -> y;
			case 2 -> p1;
			case 3 -> p2;
			case 4 -> p3;
			default -> p4;
		};
	}
}
