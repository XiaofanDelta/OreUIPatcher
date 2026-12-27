package delta.xiaofan.oreuipatcher.utils;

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

	private Parsers() {
	}

	private static boolean equal(String input, String ...matches) {
		if (input == null || matches == null) {
			return false;
		}

		for (String match : matches) {
			if (input.equalsIgnoreCase(match)) {
				return true;
			}
		}

		return false;
	}
}
