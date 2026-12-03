package io.github.forgestove.mlog.content.processor.client;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Color;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Effect;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Field;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Label;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Node;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Option;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Picker;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Select;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Spacer;
import io.github.forgestove.mlog.content.processor.logic.LStatements.JumpStatement;
import io.github.forgestove.mlog.content.processor.logic.LStatements.SenseNames;
import io.github.forgestove.mlog.content.processor.logic.MLogStatement;
import io.github.forgestove.mlog.content.processor.logic.Param;
import io.github.forgestove.mlog.content.processor.logic.Param.GroupedOption;
import io.github.forgestove.mlog.content.processor.logic.Param.UnitTypes;
import io.github.forgestove.mlog.content.processor.logic.Table.OptionGroup;
import io.github.forgestove.mlog.foundation.gui.LogicColors;
import io.github.forgestove.mlog.foundation.gui.LogicCursor;
import io.github.forgestove.mlog.foundation.gui.LogicFont;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import io.github.forgestove.mlog.foundation.gui.LogicIcons;
import io.github.forgestove.mlog.foundation.gui.component.LogicCellButton;
import io.github.forgestove.mlog.foundation.gui.component.LogicDragHandle;
import io.github.forgestove.mlog.foundation.gui.component.LogicDragHandle.Handler;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/** 语句卡片，包含类别配色的边框与头部栏、参数区。 */
public class StatementCard {
	private static final float ASPECT = 12.85F;
	/** 卡片内边距、参数间距、头部内容左边距。 */
	private static final int PAD = 4, GAP = 2, HEADER_X = 2;
	/** 参数整体相对头部栏下沿的抬升量。 */
	private static final int RAISE = 2;
	/** 头部小按钮尺寸，紧贴卡片右边缘且彼此不留缝。 */
	private static final int BTN = 13;
	/** 头部栏高度与按钮一致，按钮正好占满整栏。 */
	public static final int HEADER_H = BTN;
	/** {@code end}/{@code stop} 无参数时的卡片高度，为头部栏 13 与底边 4 之和。 */
	private static final int THIN_H = 17;
	private final List<ParamElement> elements = new ArrayList<>();
	private final CanvasActions canvas;
	/** 头部三个按钮，按 {@link HeaderAction} 序排列。 */
	private final LogicCellButton[] headerButtons = new LogicCellButton[HeaderAction.values().length];
	/** 头部栏的拖拽区，排在子控件之后以使头部按钮优先。 */
	private final LogicDragHandle dragHandle;
	public MLogStatement statement;
	public int index;
	public int x, y, width = 100, height;
	/** 未压缩高度，仅用于计算九宫格边框粗细，压缩后的卡片边框不随之变细。 */
	private int fullH;
	/** 算子等参数变化会改变布局，置位后在下次布局时重建元素。 */
	private boolean dirty = true;
	/** 参数元素断成的行，宽度与元素均未变化时复用，见 {@link #measure(int)}。 */
	private List<List<ParamElement>> rows = List.of();
	private int rowsWidth = -1;
	/**
	 * 头部标题与地址序号。
	 * 两者仅在卡片重建或重排后变化，由 {@link #refreshHeader()} 重算。
	 */
	private Component header = Component.empty(), address = Component.empty();
	private int addressWidth;
	public StatementCard(MLogStatement statement, CanvasActions canvas) {
		this.statement = statement;
		this.canvas = canvas;
		for (var action : HeaderAction.values()) {
			var button = new LogicCellButton(
				BTN,
				BTN,
				(self, gui, mouseX, mouseY, hovered, pressed) -> action.icon.render(
					gui,
					self.getX() + Math.round((BTN - action.icon.width()) / 2F),
					LogicIcons.centerY(self.getY(), BTN),
					LogicColors.HEADER_TEXT
				)
			);
			button.setAction(() -> canvas.handleHeaderAction(this, action));
			headerButtons[action.ordinal()] = button;
		}
		dragHandle = new LogicDragHandle(
			0, 0, new Handler() {
			@Override
			public void press(double mouseX, double mouseY) {
				canvas.beginCardDrag(StatementCard.this, mouseX, mouseY);
			}
			@Override
			public void drag(double mouseX, double mouseY) {
				canvas.dragCard(mouseX, mouseY);
			}
			@Override
			public void release(double mouseX, double mouseY, int button) {
				canvas.endCardDrag();
			}
		}
		);
	}
	/** 语句不变但参数个数可能变化，下次布局时重建控件。 */
	public void invalidate() {
		dirty = true;
	}
	/** 不是 {@code jump} 语句时返回 {@code null}。 */
	public @Nullable Node node() {
		for (var element : elements) if (element instanceof Node node) return node;
		return null;
	}
	/** 序号与跳转目标定下后由画布调用。 */
	public void refreshHeader() {
		var name = LogicFont.text(statement.nameKey());
		// jump 在标题后接上跳转目标
		header = statement instanceof JumpStatement jump && jump.dest != null ? name.copy().append(" -> " + jump.destIndex) : name;
		address = LogicFont.literal(String.valueOf(index));
		addressWidth = ClientUtil.mc.font.width(address);
	}
	public void sync() {
		for (var element : elements) element.sync();
	}
	public void unfocus() {
		for (var element : elements) element.unfocus();
	}
	public @Nullable ParamElement elementAt(double mouseX, double mouseY) {
		for (var element : elements) if (element.isOver(mouseX, mouseY)) return element;
		return null;
	}
	private int buttonX(HeaderAction action) {
		var delete = x + width - BTN;
		return switch (action) {
			case DELETE -> delete;
			case COPY -> delete - BTN;
			case ADD -> delete - BTN * 2;
		};
	}
	public boolean isOver(double mouseX, double mouseY) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}
	/**
	 * 按宽度断行并计算卡片高度。
	 * 断行仅在宽度或元素变化时重算，位置由 {@link #place()} 布置。
	 */
	public void measure(int width) {
		if (dirty) rebuildElements();
		this.width = width;
		if (rowsWidth != width) {
			rows = split(width);
			rowsWidth = width;
		}
		var contentH = HEADER_H + PAD * 2 + rows.size() * ParamElement.SIZE + Math.max(0, rows.size() - 1) * GAP;
		// 按长宽比撑开
		// 参数行过多时以内容为准，避免被裁掉
		fullH = Math.max(contentH, Math.round(width / ASPECT));
		// 参数区为空的语句（{@code end} / {@code stop} / 无法解析的占位）使用窄卡片，不按长宽比撑开
		height = elements.isEmpty() ? THIN_H : fullH;
	}
	private void rebuildElements() {
		var old = elements.stream().filter(Picker.class::isInstance).toList();
		var params = new ArrayList<Param>();
		statement.build(params::add);
		elements.clear();
		for (var param : params) elements.add(toElement(param));
		// 参数个数未变时接回上次弹窗的浏览状态
		// 不接回则每次选完再打开都回到第一组、滚回顶部
		var now = elements.stream().filter(Picker.class::isInstance).toList();
		if (old.size() == now.size()) for (var i = 0; i < now.size(); i++) ((Picker) now.get(i)).adopt((Picker) old.get(i));
		dirty = false;
		rowsWidth = -1;
	}
	private ParamElement toElement(Param param) {
		var color = statement.category().color;
		return switch (param) {
			case Param.Label l -> {
				var label = new Label(l.literal() ? LogicFont.literal(l.text()) : LogicFont.text(l.text()), LogicColors.TEXT, l.token());
				if (l.tipped()) statement.param(label);
				yield label;
			}
			case Param.Field f -> new Field(f.get(), f.set(), f.width(), color);
			case Param.Color c -> new Color(c.get(), c.set(), c.width(), color, canvas);
			case Param.Effect e -> new Effect(e.get(), e.set(), e.width(), color, canvas);
			case Param.Option o ->
				new Option(o.get(), o.set(), o.options(), o.display(), o.tipKey(), o.width(), color, o.cols(), o.search(), canvas);
			case Param.Select s -> s.sideGroups().isEmpty() ? new Select(
				s.get(),
				s.set(),
				s.groups(),
				s.display(),
				s.width(),
				color,
				canvas,
				s.sidebar(),
				s.preview()
			) : new Select(s.get(), s.set(), s.groups(), s.sideGroups(), s.display(), s.width(), color, canvas);
			case GroupedOption g -> new Option(
				g.get(),
				g.set(),
				g.groups().getFirst().options(),
				g.groups(),
				g.display(),
				g.width(),
				color,
				canvas,
				g.sidebar(),
				g.preview()
			);
			case UnitTypes u -> new Select(
				u.get(),
				u.set(),
				List.of(new OptionGroup("", () -> UnitTypeNames.all(canvas.privileged()), u.cols())),
				SenseNames::entityDisplay,
				u.width(),
				color,
				canvas,
				false,
				false
			);
			case Param.Node n -> new Node(n.get(), n.set(), this, canvas);
			case Param.Spacer ignored -> new Spacer();
		};
	}
	private List<List<ParamElement>> split(int width) {
		var left = PAD;
		var right = width - PAD;
		var rows = new ArrayList<List<ParamElement>>();
		List<ParamElement> current = new ArrayList<>();
		var cursor = left;
		for (var element : elements) {
			// 弹性元素的宽度取决于本行的剩余空间，断行时先按 0 计算，避免其占满整行
			var w = element.stretch() ? 0 : element.width();
			if (!current.isEmpty() && cursor + w > right) {
				rows.add(current);
				current = new ArrayList<>();
				cursor = left;
			}
			current.add(element);
			cursor += w + GAP;
		}
		if (!current.isEmpty()) rows.add(current);
		return rows;
	}
	public void place() {
		dragHandle.setX(x);
		dragHandle.setY(y);
		dragHandle.setWidth(width);
		dragHandle.setHeight(HEADER_H);
		for (var action : HeaderAction.values()) {
			var button = headerButtons[action.ordinal()];
			button.setX(buttonX(action));
			button.setY(y);
			button.setWidth(BTN);
			button.setHeight(BTN);
		}
		var left = x + PAD;
		var right = x + width - PAD;
		var cursor = left;
		// 含 spacer 的行将其后的元素右对齐
		for (var r = 0; r < rows.size(); r++) {
			var items = rows.get(r);
			var rowY = y + HEADER_H + PAD - RAISE + r * (ParamElement.SIZE + GAP);
			// 弹性元素占据本行的剩余空间，其余元素仍按自身宽度排列
			for (var element : items) {
				if (!element.stretch()) continue;
				var used = 0;
				for (var other : items) if (other != element) used += other.width() + GAP;
				element.setWidth(Math.max(0, right - left - used));
				break;
			}
			var spacerAt = -1;
			for (var i = 0; i < items.size(); i++)
				if (items.get(i) instanceof Spacer) {
					spacerAt = i;
					break;
				}
			var head = spacerAt < 0 ? items : items.subList(0, spacerAt);
			cursor = left;
			for (var element : head) {
				element.setPosition(cursor, rowY);
				cursor += element.width() + GAP;
			}
			if (spacerAt < 0) continue;
			var tail = items.subList(spacerAt + 1, items.size());
			var tailWidth = 0;
			for (var element : tail) tailWidth += element.width() + GAP;
			cursor = Math.max(left, right - tailWidth + GAP);
			for (var element : tail) {
				element.setPosition(cursor, rowY);
				cursor += element.width() + GAP;
			}
		}
	}
	public void render(GuiGraphics gui, int mouseX, int mouseY) {
		var color = statement.category().color;
		// 悬停在头部栏上时显示手型，它整条都能按下拖动
		if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + HEADER_H) LogicCursor.setHand();
		// 绘制顺序为投影 → 半透明黑底 → 头部实心条 → 类别色边框
		gui.fill(x + 2, y + 2, x + width + 2, y + height + 2, LogicColors.SHADOW);
		gui.fill(x, y, x + width, y + height, LogicColors.CARD_BG);
		gui.fill(x, y, x + width, y + HEADER_H, color);
		LogicGuiTextures.WHITE_PANE.renderTinted(gui, x, y, width, height, color, LogicGuiTextures.WHITE_PANE.scaleFor(width, fullH));
		LogicFont.drawOutlined(gui, header, x + HEADER_X, y + (HEADER_H - 8) / 2, color);
		LogicFont.drawOutlined(gui, address, buttonX(HeaderAction.ADD) - addressWidth, y + (HEADER_H - 8) / 2, color);
		// 不做悬停高亮，光标由头部栏统一处理
		for (var button : headerButtons) button.render(gui, mouseX, mouseY, 0F);
		for (var element : elements) element.render(gui, mouseX, mouseY);
	}
	/** 收集卡片内需要参与事件分发的控件，拖拽区最后加入以保证子控件优先。 */
	public void collectWidgets(List<GuiEventListener> out) {
		Collections.addAll(out, headerButtons);
		for (var element : elements) element.collectWidgets(out);
		out.add(dragHandle);
	}
	public enum HeaderAction {
		ADD(LogicIcons.ADD),
		COPY(LogicIcons.COPY),
		DELETE(LogicIcons.CANCEL),
		;
		final LogicIcons icon;
		HeaderAction(LogicIcons icon) {
			this.icon = icon;
		}
	}
}
