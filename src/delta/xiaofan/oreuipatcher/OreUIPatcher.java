package delta.xiaofan.oreuipatcher;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.patcher.Interactive;
import delta.xiaofan.oreuipatcher.utils.ParsedArgs;
import delta.xiaofan.oreuipatcher.utils.Parsers;

public class OreUIPatcher {
	private OreUIPatcher() {
	}

	public static final String VERSION = "v1.0.0";
	public static String versionInformation;

	public static void main(String[] args) {
		ParsedArgs options = Parsers.parseArgs(args);

		if (options.getInvalidLanguageValue() != null) {
			if (!options.isSkipLang()) {
				LangManager.syncLanguageFromSystem();
			}
			System.err.println(LangManager.format("error.invalid_lang", options.getInvalidLanguageValue()));
			System.exit(1);
			return;
		}

		if (!options.isSkipLang()) {
			LangManager.syncLanguageFromSystem();
		}
		if (options.getLanguage() != null) {
			LangManager.setLanguage(options.getLanguage());
		}

		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
		if (options.isLanguagePrompt()) {
			String selectedLanguage = Interactive.promptLanguage(reader);
			if (selectedLanguage == null) {
				System.out.println(LangManager.get("msg.cancel"));
				return;
			}
			LangManager.setLanguage(selectedLanguage);
		}

		refreshVersionInformation();

		if (options.isVersion()) {
			System.out.println(versionInformation);
			return;
		}

		Interactive.runInteractive(reader);
	}

	/**
	 * 按当前语言重新生成版本信息
	 */
	private static void refreshVersionInformation() {
		versionInformation = LangManager.get("app.title") + " - " + VERSION;
	}
}
