package io.github.forgestove.mlog.foundation.gui;
public class LogicColors {
	/** 通用黑与白，用于底色、顶点色与合成。 */
	public static final int BLACK = 0xFF000000, WHITE = 0xFFFFFFFF;
	/** 强调文字与聚焦态。 */
	public static final int ACCENT = 0xFFFFD37F;
	public static final int TEXT = WHITE;
	public static final int TEXT_DIM = 0xFFA0A0A0;
	/** 较亮的正文 */
	public static final int TEXT_LIGHT = 0xFFBFBFBF;
	public static final int ERROR = 0xFFFF341C;
	/** 输入框空白时的占位文字与禁用状态的文字。 */
	public static final int HINT = 0xFF808080;
	/** 悬停提示底色，不透明度 80%。 */
	public static final int TIP_BG = 0xCC000000;
	public static final int PLACE = 0xFF6335F8;
	public static final int AMMO = 0xFFFF8947;
	public static final int BLOCKS = 0xFFD4816B;
	public static final int UNITS = 0xFFC7B59D;
	public static final int OPERATIONS = 0xFF877BAD;
	public static final int IO = 0xFFA08A8A;
	/**
	 * 变量表首格底色与左侧竖条。
	 * 名字带 {@code CELL} 用于避开变量表中同名的宽度常量 {@code STUB}，同名字段会遮蔽静态导入。
	 */
	public static final int STUB_CELL = 0xFF4D4D4D;
	public static final int STUB_DIM = 0xFF262626;
	/** 卡片底色，不透明度 30%。 */
	public static final int CARD_BG = 0x99000000;
	/**
	 * 对话框背后的暗化层，不透明度 90%。
	 * 世界和父界面已经绘制过，这里要半透明，不能用纯黑盖住。
	 */
	public static final int STAGE = 0xE6000000;
	/** 主界面的暗化层。 */
	public static final int DIM = 0xC0101010;
	public static final int SHADOW = 0x50000000;
	/** 类别色头部栏上的深色文字与图标。 */
	public static final int HEADER_TEXT = 0xFF202020;
	/** 未聚焦时的参数下划线。 */
	public static final int BORDER = 0xFF505050;
	/** 可自由输入的参数框下划线 */
	public static final int FIELD_LINE = 0xFF454545;
	public static final int HOVER = 0x40FFFFFF;
	/** 悬停时叠在底色上的暗色，不透明度 20%。 */
	public static final int HOVER_DARKEN = 0x33000000;
	public static final int FLAT_OVER = 0xFF454545;
	/**
	 * 语句表分类标题及其后的分隔线。
	 * 可自由输入的参数框下划线为 {@link #FIELD_LINE}，两者同值不同用途。
	 */
	public static final int DARKISH = 0xFF4D4D4D;
	/** 世界中描边的底色，即彩色线之下的粗灰线。 */
	public static final int GRAY = 0xFF454545;
	/** 编辑框光标与选中底色。 */
	public static final int CURSOR = 0xFFC1C1BD, SELECTION = 0xFF989AA4;
	/** 处理器名称标签的文字色，不透明度 50%。 */
	public static final int PROCESSOR_TAG = 0x80FFFFFF;
	public static int flatOver(int color) {
		return (color >> 16 & 0xFF) * 0x45 / 0xFF << 16
			| (color >> 8 & 0xFF) * 0x45 / 0xFF << 8
			| (color & 0xFF) * 0x45 / 0xFF
			| 0xFF000000;
	}
}
