package delta.xiaofan.oreuipatcher.utils;

import delta.xiaofan.oreuipatcher.lang.LangManager;

/**
 * 调试日志开关与输出, 日志写入标准错误并带当前语言代码前缀
 */
public final class DebugLogger {
	private static volatile boolean enabled = false;

	private DebugLogger() {
	}

	/**
	 * 设置是否启用调试日志
	 * @param value 启用时传 true, 关闭时传 false
	 */
	public static void setEnabled(boolean value) {
		enabled = value;
	}

	/**
	 * 判断调试日志是否已启用
	 * @return 已启用时返回 true, 否则返回 false
	 */
	public static boolean isEnabled() {
		return enabled;
	}

	/**
	 * 启用时输出一条本地化调试日志到标准错误
	 * <p>
	 * 格式为 {@code [DEBUG][当前语言代码] 日志文本}; 未启用时什么都不做
	 * @param key 日志文本的语言键
	 * @param args 填充占位符的参数
	 */
	public static void log(String key, Object... args) {
		if (!enabled) {
			return;
		}
		System.err.println("[DEBUG][" + LangManager.getLanguage() + "] " + LangManager.format(key, args));
	}
}
