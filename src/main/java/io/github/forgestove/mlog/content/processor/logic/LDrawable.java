package io.github.forgestove.mlog.content.processor.logic;
import java.util.List;
/** 接收 {@code drawflush} 提交的绘制命令的目标。 */
public interface LDrawable {
	/** 由目标按自身权限判定。 */
	default boolean drawable(LExecutor exec) {
		return true;
	}
	/**
	 * 追加绘制命令。
	 * 缓冲区由调用方负责清空。
	 */
	void draw(List<DrawCmd> buffer);
}
