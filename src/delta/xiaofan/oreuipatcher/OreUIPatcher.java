package delta.xiaofan.oreuipatcher;

import java.util.List;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.patcher.Interactive;
import delta.xiaofan.oreuipatcher.utils.Parsers;

public class OreUIPatcher {
	private OreUIPatcher() {
	}

	public static final String VERSION = "v1.0.0";
	public static String versionInformation;

	public static void main(String[] args) {
		List<String> flags = Parsers.parseArgs(args);

		if (!flags.contains("SKIP_LANG")) {
			LangManager.syncLanguageFromSystem();
		}

		// 静态初始化早于系统语言同步, 这里按最终语言重新生成版本信息
		versionInformation = LangManager.get("app.title") + " - " + VERSION;

		if (flags.contains("VERSION")) {
			System.out.println(versionInformation);
			return;
		}

		Interactive.runInteractive();
	}
}