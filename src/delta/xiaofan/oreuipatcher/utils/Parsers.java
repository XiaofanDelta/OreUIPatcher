package delta.xiaofan.oreuipatcher.utils;

import java.util.ArrayList;
import java.util.List;

public final class Parsers {
	/**
	 * 接受 1/Y/Yes/T/True/是/对 (-> true)
	 * <p>
	 * 或 0/N/No/F/False/否/错 (-> false)
	 *
	 * @param input 输入值, 可以为 null
	 * @return 输出值, 可能为 null
	 */
	public static Boolean parseYesOrNo(String input) {
		if (input == null) {
			return null;
		}

		String in = input.trim();

		if (equal(in, "1", "y", "yes", "t", "true", "是", "对")) {
			return true;
		}
		if (equal(in, "0", "n", "no", "f", "false", "否", "错")) {
			return false;
		}
		return null; // 无效输入
	}

	/**
	 * 接受 en/en_us/en-us/English (-> "en")
	 * <p>
	 * 或 zh/zh_cn/zh-cn/cn/Chinese/中/中文/简体中文/汉语 (-> "zh_cn")
	 *
	 * @param input 输入值, 可以为 null
	 * @return 规范化后的语言代码 ("en" / "zh_cn"), 无法识别时返回 null
	 */
	public static String parseLang(String input) {
		if (input == null) {
			return null;
		}
		String in = input.trim();

		if (equal(in, "en", "en_us", "en-us", "English")) {
			return "en";
		}
		if (equal(in, "zh", "zh_cn", "zh-cn", "cn", "Chinese", "中", "中文", "简体中文", "汉语")) {
			return "zh_cn";
		}

		return null;
	}

	/**
	 * 解析命令行参数, 支持 help/h、version/ver/v、no-auto-lang/default-lang/skip-lang、debug-log 以及可选值的 lang 参数
	 * <p>
	 * lang 支持 {@code -lang value}、{@code -lang=value}、{@code --lang value}、{@code --lang=value};
	 * 值必须是 parseLang 可识别的语言, 不带值或值的下一个参数是另一个选项时表示开局询问语言
	 * @param args 命令行参数, 可以为 null
	 * @return 解析结果, 多次指定 lang 时以最后一次为准
	 */
	public static ParsedArgs parseArgs(String[] args) {
		boolean help = false;
		boolean version = false;
		boolean skipLang = false;
		boolean languagePrompt = false;
		String language = null;
		String invalidLanguageValue = null;
		boolean debugLog = false;
		List<String> unknownArguments = new ArrayList<>();

		if (args != null) {
			for (int i = 0; i < args.length; i++) {
				String arg = args[i];
				if (arg == null) {
					continue;
				}

				String in = arg.trim();
				if (in.isEmpty()) {
					continue;
				}

				if (isLangFlag(in)) {
					String next = i + 1 < args.length ? args[i + 1] : null;
					String nextValue = next == null ? null : next.trim();
					if (nextValue != null && !nextValue.isEmpty() && !nextValue.startsWith("-")) {
						i++;
						String parsed = parseLang(nextValue);
						if (parsed == null) {
							language = null;
							languagePrompt = false;
							invalidLanguageValue = nextValue;
						} else {
							language = parsed;
							languagePrompt = false;
							invalidLanguageValue = null;
						}
					} else if (nextValue != null && nextValue.isEmpty()) {
						i++;
						language = null;
						languagePrompt = true;
						invalidLanguageValue = null;
					} else {
						language = null;
						languagePrompt = true;
						invalidLanguageValue = null;
					}
				} else if (isLangValueFlag(in)) {
					String value = extractLangValue(in).trim();
					if (value.isEmpty()) {
						language = null;
						languagePrompt = true;
						invalidLanguageValue = null;
					} else {
						String parsed = parseLang(value);
						if (parsed == null) {
							language = null;
							languagePrompt = false;
							invalidLanguageValue = value;
						} else {
							language = parsed;
							languagePrompt = false;
							invalidLanguageValue = null;
						}
					}
				} else if (equalIgnoreHeadSymbols(in, "help", "h")) {
					help = true;
				} else if (equalIgnoreHeadSymbols(in, "version", "ver", "v")) {
					version = true;
				} else if (equalIgnoreHeadSymbols(in, "no-auto-lang", "default-lang", "skip-lang")) {
					skipLang = true;
				} else if (equalIgnoreHeadSymbols(in, "debug-log")) {
					debugLog = true;
				} else {
					unknownArguments.add(in);
				}
			}
		}

		return new ParsedArgs(help, version, skipLang, language, languagePrompt, invalidLanguageValue,
				debugLog, unknownArguments);
	}

	/**
	 * 判断参数是否为不带内联值的 lang 选项
	 * @param input 已去除首尾空白的参数
	 * @return 参数名是 lang 时返回 true, 否则返回 false
	 */
	private static boolean isLangFlag(String input) {
		return "lang".equalsIgnoreCase(stripHeadSymbols(input));
	}

	/**
	 * 判断参数是否为带等号内联值的 lang 选项
	 * @param input 已去除首尾空白的参数
	 * @return 形如 lang=value 时返回 true, 否则返回 false
	 */
	private static boolean isLangValueFlag(String input) {
		String body = stripHeadSymbols(input);
		int equals = body.indexOf('=');
		return equals > 0 && "lang".equalsIgnoreCase(body.substring(0, equals));
	}

	/**
	 * 提取 lang=value 中等号后的原始值
	 * @param input 已去除首尾空白的参数
	 * @return 等号后的原始值
	 */
	private static String extractLangValue(String input) {
		String body = stripHeadSymbols(input);
		return body.substring(body.indexOf('=') + 1);
	}

	private Parsers() {
	}

	private static boolean equal(String input, String ...matches) {
		if (input == null || matches == null) {
			return false;
		}

		for (String match: matches) {
			if (input.equalsIgnoreCase(match)) {
				return true;
			}
		}

		return false;
	}

	private static boolean equalIgnoreHeadSymbols(String input, String ...matches) {
		if (input == null || matches == null) {
			return false;
		}

		return equal(stripHeadSymbols(input.trim()), matches);
	}

	/**
	 * 忽略参数开头的单个或两个横线
	 * @param input 已去除首尾空白的参数
	 * @return 去掉开头横线后的参数名
	 */
	private static String stripHeadSymbols(String input) {
		String in = input;
		if (in.startsWith("--")) {
			in = in.substring(2);
		} else if (in.startsWith("-")) {
			in = in.substring(1);
		}
		return in;
	}
}
