package io.github.forgestove.mlog.content.processor.client;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Node;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Picker;
import io.github.forgestove.mlog.content.processor.client.StatementCard.HeaderAction;
import io.github.forgestove.mlog.content.processor.logic.LAssembler;
import io.github.forgestove.mlog.content.processor.logic.LStatements.JumpStatement;
import io.github.forgestove.mlog.content.processor.logic.MLogStatement;
import io.github.forgestove.mlog.foundation.gui.LogicClip;
import io.github.forgestove.mlog.foundation.gui.LogicFont;
import io.github.forgestove.mlog.foundation.gui.LogicGuiTextures;
import io.github.forgestove.mlog.foundation.gui.LogicSounds;
import io.github.forgestove.mlog.foundation.gui.component.Clippable;
import io.github.forgestove.mlog.foundation.gui.component.ScrollBar;
import io.github.forgestove.mlog.foundation.gui.component.WidgetContainer;
import io.github.forgestove.mlog.foundation.utility.ClientUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
/**
 * 语句画布，垂直单列的卡片列表，右侧绘制 {@code jump} 的连线。
 * 拖拽重排与连线委托给 {@link CardDragController}、{@link LinkDragController}。
 */
public class LogicCanvas extends WidgetContainer implements CanvasActions {
	private static final int GAP = 4;
	/** 两侧余下的空间留给连线。 */
	private static final float COLUMN_RATIO = 0.7F;
	/** 边缘自动滚动的触发距离（像素，按 100 单位折算）与速度（像素/秒）。 */
	private static final float SCROLL_MARGIN = 40, SCROLL_SPEED = 15 * 60;
	public final List<StatementCard> cards = new ArrayList<>();
	private final JumpCurveLayer curves;
	private final CardDragController drag = new CardDragController(cards);
	private final LinkDragController link = new LinkDragController(cards);
	private final ScrollBar scrollbar = new ScrollBar();
	private final Host host;
	private int placeholderY;
	/** 卡片集合、边界或尺寸变化后置位，下一帧重排。 */
	private boolean layoutDirty = true;
	/** 上次排版时的滚动量，滚动条可能绕过 update 直接写入。 */
	private double laidOutScroll = Double.NaN;
	/** 鼠标按在画布空白处（卡片、控件与滚动条之外），按住时靠近边缘即滚动列表。 */
	private boolean blankPress;
	private int contentHeight;
	private double mouseY;
	public LogicCanvas(Host host) {
		super();
		this.host = host;
		curves = new JumpCurveLayer(cards);
	}
	/** 界面开着时只能查 GLFW，{@code MouseHandler} 只在无界面时跟踪按键。 */
	private static boolean leftDown() {
		return GLFW.glfwGetMouseButton(ClientUtil.mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
	}
	private static void applyClip(GuiEventListener child, int left, int top, int right, int bottom) {
		if (child instanceof Clippable clipped) clipped.setClip(left, top, right, bottom);
	}
	public void setStatements(List<MLogStatement> statements) {
		cards.clear();
		drag.cancel();
		for (var statement : statements) cards.add(new StatementCard(statement, this));
		scrollbar.reset();
		refresh();
	}
	public void refresh() {
		for (var i = 0; i < cards.size(); i++) cards.get(i).index = i;
		LAssembler.reindex(statements());
		// 序号与跳转目标此时均已确定，头部标题一并重算
		for (var card : cards) card.refreshHeader();
		curves.rebuild();
		layoutDirty = true;
		layout();
	}
	public List<MLogStatement> statements() {
		return cards.stream().map(card -> card.statement).toList();
	}
	public void layout() {
		var cardW = columnWidth();
		var top = measureCards(cardW);
		placeCards(cardW, top);
		rebuildChildren();
		layoutDirty = false;
		laidOutScroll = scrollbar.scroll();
	}
	/**
	 * 量出全部卡片高度，返回滚动后整列的起始 y。
	 * 内容不足一屏时居中。
	 */
	private int measureCards(int cardW) {
		var total = 0;
		for (var card : cards) {
			card.measure(cardW);
			total += card.height + GAP;
		}
		contentHeight = Math.max(0, total - GAP);
		// 滚动量整体取整后统一平移整列
		// 各卡片分别取整会产生间隙抖动
		return getY() + Math.max(0, (getHeight() - contentHeight) / 2) - (int) Math.round(scrollbar.scroll());
	}
	/** 排列卡片，拖动中的卡片另行定位，插入点之后的卡片下移一格空出位置。 */
	private void placeCards(int cardW, int top) {
		var cardX = getX() + (getWidth() - cardW) / 2;
		var dragging = drag.dragging();
		var cursor = top;
		var placed = new ArrayList<StatementCard>();
		for (var card : cards) {
			if (card == dragging) {
				card.measure(cardW);
				card.place();
				continue;
			}
			card.x = cardX;
			card.y = cursor;
			card.measure(cardW);
			if (needsPlace(card)) card.place();
			cursor += card.height + GAP;
			placed.add(card);
		}
		var shift = dragging == null ? 0 : dragging.height + GAP;
		var insert = dragging == null ? -1 : drag.insertPosition(placed);
		// 插入点之后的卡片下移一格空出位置
		// 只动位置，数据待松手后重排
		for (var i = Math.max(0, insert); i < placed.size(); i++) {
			var card = placed.get(i);
			card.y += shift;
			if (needsPlace(card)) card.place();
		}
		placeholderY = insert <= 0 ? top : placed.get(insert - 1).y + placed.get(insert - 1).height + GAP;
	}
	/** 只登记可见卡片的控件，位置与裁剪区每帧同步，滚出视野的控件不参与命中。 */
	private void rebuildChildren() {
		children.clear();
		children.add(scrollbar);
		var dragging = drag.dragging();
		for (var card : cards) {
			if (!visible(card) && card != dragging) continue;
			card.collectWidgets(children);
		}
		var left = getX();
		var top = getY();
		var right = getX() + getWidth();
		var bottom = getY() + getHeight();
		for (var child : children) applyClip(child, left, top, right, bottom);
		// 连线拖动中的控件属于旧卡片，保留焦点以继续接收拖动与松开
		var focused = getFocused();
		if (focused != null && !children.contains(focused) && !link.active()) setFocused(null);
	}
	private int columnWidth() {
		return Math.round(getWidth() * COLUMN_RATIO);
	}
	/** 跳转卡片即使滚出视野也要定位，连线起点取自它的节点。 */
	private boolean needsPlace(StatementCard card) {
		return visible(card) || card.node() != null;
	}
	private boolean visible(StatementCard card) {
		return card.y + card.height >= getY() && card.y <= getY() + getHeight();
	}
	public void update() {
		var delta = ClientUtil.mc.getTimer().getRealtimeDeltaTicks();
		var scrolling = drag.dragging() != null || link.active() || blankPress && leftDown();
		if (scrolling && mouseY >= 0) {
			var dst = Math.min(mouseY - getY(), getY() + getHeight() - mouseY);
			if (dst < SCROLL_MARGIN) scrollbar.scrollBy(Math.signum(mouseY - (getY() + getHeight() / 2.0)) * SCROLL_SPEED * (delta / 20.0));
		}
		scrollbar.area(getX() + getWidth() - ScrollBar.WIDTH, getY(), getHeight(), contentHeight);
		// 钳制与平滑均在滚动条内完成
		scrollbar.update();
		// 静止时跳过重排，只有内容、边界、拖动或滚动量变化才需要
		if (layoutDirty || drag.dragging() != null || link.active() || scrollbar.scroll() != laidOutScroll) layout();
		curves.tick(delta, curveLimit());
	}
	/** 右侧余下的空间要避开滚动条。 */
	private int curveLimit() {
		return (getWidth() - columnWidth()) / 2 - ScrollBar.WIDTH;
	}
	public void setBounds(int x, int y, int width, int height) {
		setX(x);
		setY(y);
		setWidth(width);
		setHeight(height);
		layoutDirty = true;
		layout();
	}
	public void insert(int index, MLogStatement statement) {
		cards.add(Math.clamp(index, 0, cards.size()), new StatementCard(statement, this));
		refresh();
	}
	public void sync() {
		for (var card : cards) card.sync();
	}
	public void unfocus() {
		setFocused(null);
		for (var card : cards) card.unfocus();
	}
	//region 渲染
	@Override
	protected void renderWidget(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
		// 子对话框以 -1 重画父界面，该坐标不用于自动滚动
		if (mouseY >= 0) this.mouseY = mouseY;
		var dragging = drag.dragging();
		var clip = LogicClip.begin(gui, getX(), getY(), getX() + getWidth(), getY() + getHeight());
		// 被裁剪的区域（标题栏、按钮栏）不响应事件
		var mx = clip.mouseX(mouseX);
		var my = clip.mouseY(mouseY);
		renderPlaceholder(gui);
		for (var card : cards) {
			if (card == dragging) continue;
			if (!visible(card)) continue;
			card.render(gui, mx, my);
		}
		clip.end();
		// 连线画在裁剪区外，否则右伸部分会被截断
		// 拖动卡片时移到顶层，否则终点箭头被遮挡
		if (dragging == null) curves.render(gui, link, getX(), getY(), getWidth(), getHeight(), mouseX, mouseY);
		scrollbar.render(gui, mouseX, mouseY, partialTick);
		renderParamTip(gui, mouseX, mouseY);
	}
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		blankPress = false;
		if (!isMouseOver(mouseX, mouseY)) return false;
		// 按下即收起输入框焦点，命中输入框时由它重新聚焦
		setFocused(null);
		// 快照遍历，节点按下会触发重建，避免边遍历边改 children
		for (var child : List.copyOf(children)) {
			if (!child.mouseClicked(mouseX, mouseY, button)) continue;
			setFocused(child);
			if (button == 0) setDragging(true);
			return true;
		}
		// 空白处按住也参与边缘滚动
		// 卡片范围内的按下由卡片的拖拽控件处理
		blankPress = button == 0;
		return false;
	}
	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		blankPress = false;
		if (super.mouseReleased(mouseX, mouseY, button)) return true;
		if (link.active()) {
			// 未登记控件的回退路径，结束连线并刷新
			if (link.end(mouseX, mouseY)) refresh();
			return true;
		}
		return true;
	}
	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true;
		if (link.active()) {
			link.drag(mouseX, mouseY);
			return true;
		}
		return true;
	}
	private void renderPlaceholder(GuiGraphics gui) {
		var card = drag.dragging();
		if (card == null) return;
		// 占位框始终在列内，只跟随纵向插入位置
		var cardX = getX() + (getWidth() - columnWidth()) / 2;
		LogicGuiTextures.PANE_SOLID.render(gui, cardX, placeholderY, card.width, card.height);
	}
	private void renderParamTip(GuiGraphics gui, int mouseX, int mouseY) {
		// 同一时刻只允许一个界面显示提示
		// 上层重画父界面时会临时换回 ClientUtil.mc.screen，所以还要查一下 LogicTooltip
		if (!LogicTooltip.available() || !(ClientUtil.mc.screen instanceof ProcessorScreen)) return;
		LogicTooltip.render(gui, hoveredTip(mouseX, mouseY), mouseX, mouseY, getWidth(), getHeight());
	}
	private @Nullable Component hoveredTip(int mouseX, int mouseY) {
		if (drag.dragging() != null || !isMouseOver(mouseX, mouseY)) return null;
		for (var card : cards) {
			if (!card.isOver(mouseX, mouseY)) continue;
			var element = card.elementAt(mouseX, mouseY);
			var key = element == null ? null : element.tipKey();
			return key != null && Language.getInstance().has(key) ? LogicFont.text(key) : null;
		}
		return null;
	}
	/**
	 * 拖拽中的卡片与连线不受裁剪。
	 * 要由界面在 {@code super.render} 之后调用。
	 */
	public void renderTopLayer(GuiGraphics gui, int mouseX, int mouseY) {
		var dragging = drag.dragging();
		if (dragging == null) return;
		// 先画被拖卡片，再画连线，连线与跳转起点保持在最上层
		dragging.render(gui, mouseX, mouseY);
		curves.render(gui, link, getX(), getY(), getWidth(), getHeight(), mouseX, mouseY);
	}
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (!isMouseOver(mouseX, mouseY)) return false;
		// 一格滚动两行卡片，高度随参数个数变化，要先告知滚动条
		if (!cards.isEmpty()) scrollbar.step((cards.getFirst().height + GAP) * 2);
		scrollbar.wheel(scrollY);
		return true;
	}
	//endregion
	//region 事件
	private void rebuildCards() {
		for (var card : cards) card.invalidate();
		refresh();
	}
	@Override
	public boolean privileged() {
		return host.privileged();
	}
	/** 参数按钮打开选择列表或取色器。 */
	@Override
	public void openPicker(Picker picker) {
		LogicSounds.button();
		host.openPicker(picker, this::rebuildCards);
	}
	@Override
	public void handleHeaderAction(StatementCard card, HeaderAction action) {
		LogicSounds.button();
		switch (action) {
			case ADD -> host.addStatement(card.index + 1);
			case COPY -> {
				var copy = card.statement.copy();
				if (copy != null) {
					// jump 的目标是语句引用，复制往返文本时带不过来
					// 行号由 refresh 重算
					if (card.statement instanceof JumpStatement from && copy instanceof JumpStatement to) to.dest = from.dest;
					insert(card.index + 1, copy);
				}
			}
			case DELETE -> {
				cards.remove(card);
				refresh();
			}
		}
	}
	@Override
	public void beginCardDrag(StatementCard card, double mouseX, double mouseY) {
		drag.begin(card, mouseX, mouseY);
	}
	@Override
	public void dragCard(double mouseX, double mouseY) {
		drag.drag(mouseX, mouseY);
	}
	@Override
	public void endCardDrag() {
		if (!drag.end()) return;
		LogicSounds.button();
		refresh();
	}
	@Override
	public void beginLink(Node node, StatementCard source, double mouseX, double mouseY) {
		link.begin(node, source, mouseX, mouseY);
		// 开始拖动时已断开旧目标，立即重建才会让原连线消失
		refresh();
	}
	@Override
	public void dragLink(double mouseX, double mouseY) {
		link.drag(mouseX, mouseY);
	}
	@Override
	public void endLink(double mouseX, double mouseY) {
		// 拖出连线与直接点击节点都在松开时发声
		LogicSounds.button();
		if (link.end(mouseX, mouseY)) refresh();
	}
	/** 画布向编辑器请求的界面操作。 */
	public interface Host {
		void addStatement(int index);
		void openPicker(Picker picker, Runnable rebuild);
		boolean privileged();
	}
	//endregion
}
