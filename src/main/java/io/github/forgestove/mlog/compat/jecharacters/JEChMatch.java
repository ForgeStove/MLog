package io.github.forgestove.mlog.compat.jecharacters;
import me.towdium.jecharacters.utils.Match;
public class JEChMatch {
	public static boolean contains(String candidate, String query) {
		return Match.contains(candidate, query);
	}
}
