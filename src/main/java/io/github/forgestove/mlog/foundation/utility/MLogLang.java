package io.github.forgestove.mlog.foundation.utility;
import com.demonwav.mcdev.annotations.Translatable;
import io.github.forgestove.mlog.MLog;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
/** 翻译键的构造入口，调用处只写命名空间之后的部分。 */
public class MLogLang {
	public static String key(@Translatable(prefix = MLog.ID + '.') String path) {
		return MLog.ID + '.' + path;
	}
	public static MutableComponent translatable(@Translatable(prefix = MLog.ID + '.') String path, Object... args) {
		return Component.translatable(key(path), args);
	}
	/** 判断运行时拿到的完整键是否存在。 */
	public static boolean exists(String key) {
		return Language.getInstance().has(key);
	}
}
