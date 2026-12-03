package io.github.forgestove.mlog.foundation.gui;
import io.github.forgestove.mlog.compat.jecharacters.JEChMatch;
import io.github.forgestove.mlog.foundation.utility.Mods;
public class LogicMatcher {
	private static final boolean JEC = Mods.jecharacters.isLoaded();
	public static boolean contains(String candidate, String query) {
		return JEC ? JEChMatch.contains(candidate, query) : candidate.contains(query);
	}
}
