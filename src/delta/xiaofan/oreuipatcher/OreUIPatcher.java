package delta.xiaofan.oreuipatcher;

import java.util.List;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.Parsers;

public class OreUIPatcher {
	public static final String VERSION = "v1.0.0";

	public static void main(String[] args) {
		List<String> flags = Parsers.parseArgs(args);

		if (!flags.contains("SKIP_LANG")) {
			LangManager.syncLanguageFromSystem();
		}

		if (flags.contains("VERSION")) {
			System.out.println(LangManager.get("app.title") + " - " + VERSION);
			return;
		}

		System.out.println("Incomplete yet");
	}
}