package delta.xiaofan.oreuipatcher.utils;

/**
 * 命令行参数解析结果
 */
public final class ParsedArgs {
	private final boolean version;
	private final boolean skipLang;
	private final String language;
	private final boolean languagePrompt;
	private final String invalidLanguageValue;
	private final boolean debugLog;

	ParsedArgs(boolean version, boolean skipLang, String language,
			boolean languagePrompt, String invalidLanguageValue, boolean debugLog) {
		this.version = version;
		this.skipLang = skipLang;
		this.language = language;
		this.languagePrompt = languagePrompt;
		this.invalidLanguageValue = invalidLanguageValue;
		this.debugLog = debugLog;
	}

	/**
	 * 是否请求输出版本信息
	 * @return 存在 version/ver/v 参数时返回 true, 否则返回 false
	 */
	public boolean isVersion() {
		return version;
	}

	/**
	 * 是否跳过系统语言自动检测
	 * @return 存在 no-auto-lang/default-lang/skip-lang 参数时返回 true, 否则返回 false
	 */
	public boolean isSkipLang() {
		return skipLang;
	}

	/**
	 * 拿到显式指定的规范化语言代码
	 * @return "en" 或 "zh_cn", 未指定或需要开机询问时返回 null
	 */
	public String getLanguage() {
		return language;
	}

	/**
	 * 是否需要通过 prompt.lang 在开局询问语言
	 * @return 存在不带值的 lang 参数时返回 true, 否则返回 false
	 */
	public boolean isLanguagePrompt() {
		return languagePrompt;
	}

	/**
	 * 拿到无法识别的 lang 参数值
	 * @return 非法的原始语言值, 没有非法值时返回 null
	 */
	public String getInvalidLanguageValue() {
		return invalidLanguageValue;
	}

	/**
	 * 是否启用逐步调试日志
	 * @return 存在 debug-log 参数时返回 true, 否则返回 false
	 */
	public boolean isDebugLog() {
		return debugLog;
	}
}
