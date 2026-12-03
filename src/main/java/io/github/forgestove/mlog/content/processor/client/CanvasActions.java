package io.github.forgestove.mlog.content.processor.client;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Node;
import io.github.forgestove.mlog.content.processor.client.ParamElement.Picker;
import io.github.forgestove.mlog.content.processor.client.StatementCard.HeaderAction;
/** 画布提供给卡片与参数控件的操作。 */
public interface CanvasActions {
	boolean privileged();
	void openPicker(Picker picker);
	void handleHeaderAction(StatementCard card, HeaderAction action);
	void beginCardDrag(StatementCard card, double mouseX, double mouseY);
	void dragCard(double mouseX, double mouseY);
	void endCardDrag();
	void beginLink(Node node, StatementCard source, double mouseX, double mouseY);
	void dragLink(double mouseX, double mouseY);
	void endLink(double mouseX, double mouseY);
}
