package delta.xiaofan.oreuipatcher.lang;

import java.util.Locale;
import java.util.Map;

import static delta.xiaofan.oreuipatcher.lang.LangEntries.LANG;

public final class LangManager {
	private static LangTypes currentLanguage = LangTypes.EN;

	private LangManager() {
	}

	/**
	 * 从系统获取语言并同步
	 */
	public static void syncLanguageFromSystem() {
		Locale locale = Locale.getDefault(Locale.Category.DISPLAY);
		String language = locale.getLanguage();

		if ("zh".equalsIgnoreCase(language)) {
			setLanguage(LangTypes.ZH_CN);
		} else {
			setLanguage(LangTypes.EN);
		}
	}

	/**
	 * 设置当前语言
	 * @param language 被设置为的语言
	 */
	private static void setLanguage(LangTypes language) {
		if (language != null) {
			currentLanguage = language;
		}
	}

	/**
	 * 设置当前语言
	 * @param language 被设置为的语言
	 */
	public static void setLanguage(String language) {
		if (language == null) {
			return;
		}
		switch (language.toLowerCase(Locale.ROOT)) {
			case "zh_cn":
				currentLanguage = LangTypes.ZH_CN;
				break;
			case "en":
				currentLanguage = LangTypes.EN;
				break;
		}
	}

	/**
	 * 拿到当前的语言
	 * @return 当前语言
	 */
	public static String getLanguage() {
		String lang = "en";
		switch (currentLanguage) {
			case EN:
				lang = "en";
				break;
			case ZH_CN:
				lang = "zh_cn";
				break;
		}

		return lang;
	}

	/**
	 * 拿到语言键对应的值, 若当前语言中键不存在则回退英文, 若英文也不存在则返回 "[<原始键名>]"
	 * @param key 键
	 * @return 值
	 */
	public static String get(String key) {
		Map<String, String> entries = LANG.get(currentLanguage);
		if (entries != null) {
			String value = entries.get(key);
			if (value != null) {
				return value;
			}
		}

		Map<String, String> fallback = LANG.get(LangTypes.EN);
		if (fallback != null) {
			String value = fallback.get(key);
			if (value != null) {
				return value;
			}
		}

		return "[<" + key + ">]";
	}

	/**
	 * 拿到语言键对应的值并填充占位符, 若当前语言中键不存在则回退英文, 若英文也不存在则返回 "[<原始键名>]"
	 * @param key 键
	 * @param args 填充物
	 * @return 值
	 */
	public static String format(String key, Object ...args) {
		return String.format(Locale.ROOT, get(key), args);
	}
}
