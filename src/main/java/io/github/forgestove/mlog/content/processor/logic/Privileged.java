package io.github.forgestove.mlog.content.processor.logic;
public interface Privileged {
	default boolean privileged() {
		return false;
	}
}
