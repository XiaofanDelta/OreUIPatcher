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

	public static List<String> parseArgs(String[] args) {
		if (args == null) {
			return new ArrayList<>();
		}

		List<String> out = new ArrayList<>();

		for (String arg: args) {
			if (arg == null) {
				continue;
			}

			String in = arg.trim();

			if (equalIgnoreHeadSymbols(in, "version", "ver", "v")) {
				if (!out.contains("VERSION")) {
					out.add("VERSION");
				}
			}
			if (equalIgnoreHeadSymbols(in, "no-auto-lang", "default-lang", "skip-lang")) {
				if (!out.contains("SKIP_LANG")) {
					out.add("SKIP_LANG");
				}
			}
		}

		return out;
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

		String in = input.trim();

		if (in.startsWith("--")) {
			in = in.substring(2);
		} else if (in.startsWith("-")) {
			in = in.substring(1);
		}

		return equal(in, matches);
	}
}
