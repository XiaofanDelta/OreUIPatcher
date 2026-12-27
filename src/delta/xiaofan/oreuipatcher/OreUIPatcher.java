package delta.xiaofan.oreuipatcher;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.patcher.Interactive;
import delta.xiaofan.oreuipatcher.utils.DebugLogger;
import delta.xiaofan.oreuipatcher.utils.ParsedArgs;
import delta.xiaofan.oreuipatcher.utils.Parsers;

public class OreUIPatcher {
	private OreUIPatcher() {
	}

	public static final String VERSION = "v1.0.0";
	public static String getVersionInformation() {
		return LangManager.get("app.title") + " - " + VERSION;
	}

	public static void main(String[] args) {
		ParsedArgs options = Parsers.parseArgs(args);
		DebugLogger.setEnabled(options.isDebugLog());
		DebugLogger.log("log.cli.parsed", options.isVersion(), options.isSkipLang(),
				options.getLanguage(), options.isLanguagePrompt(), options.isDebugLog());

		if (options.getInvalidLanguageValue() != null) {
			if (!options.isSkipLang()) {
				LangManager.syncLanguageFromSystem();
				DebugLogger.log("log.lang.system", LangManager.getLanguage());
			}
			DebugLogger.log("log.lang.invalid", options.getInvalidLanguageValue());
			System.err.println(LangManager.format("error.invalid_lang", options.getInvalidLanguageValue()));
			System.exit(1);
			return;
		}

		if (!options.isSkipLang()) {
			LangManager.syncLanguageFromSystem();
			DebugLogger.log("log.lang.system", LangManager.getLanguage());
		}
		if (options.getLanguage() != null) {
			LangManager.setLanguage(options.getLanguage());
			DebugLogger.log("log.lang.explicit", LangManager.getLanguage());
		}
		if (!options.getUnknownArguments().isEmpty()) {
			String unknown = String.join(", ", options.getUnknownArguments());
			DebugLogger.log("log.cli.unknown_arguments", unknown);
			System.err.println(LangManager.format("error.unknown_arguments", unknown));
			System.exit(1);
			return;
		}

		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
		if (options.isLanguagePrompt()) {
			String selectedLanguage = Interactive.promptLanguage(reader);
			if (selectedLanguage == null) {
				System.out.println(LangManager.get("msg.cancel"));
				return;
			}
			LangManager.setLanguage(selectedLanguage);
			DebugLogger.log("log.lang.prompt_selected", LangManager.getLanguage());
		}

		if (options.isVersion()) {
			DebugLogger.log("log.version.output");
			System.out.println(getVersionInformation());
			return;
		}

		Interactive.runInteractive(reader);
	}
}
