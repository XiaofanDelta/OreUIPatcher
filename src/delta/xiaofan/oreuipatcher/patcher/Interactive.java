package delta.xiaofan.oreuipatcher.patcher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

import delta.xiaofan.oreuipatcher.OreUIPatcher;
import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.DebugLogger;
import delta.xiaofan.oreuipatcher.utils.Parsers;
import delta.xiaofan.oreuipatcher.utils.check.AlphaCheckResult;
import delta.xiaofan.oreuipatcher.utils.check.AlphaChecker;

/**
 * 无参数交互式向导, 询问目标 JAR 与材质文件夹, 确认后执行补丁
 */
public final class Interactive {
	private Interactive() {
	}

	/**
	 * 运行交互式向导, 直到用户退出或完成一次补丁
	 */
	public static void runInteractive() {
		runInteractive(new BufferedReader(new InputStreamReader(System.in)));
	}

	/**
	 * 使用指定输入读取器运行交互式向导, 直到用户退出或完成一次补丁
	 * @param reader 输入读取器
	 */
	public static void runInteractive(BufferedReader reader) {
		DebugLogger.log("log.wizard.start");
		System.out.println(OreUIPatcher.getVersionInformation());

		DebugLogger.log("log.wizard.exampleQuestion");
		Boolean showExample = askYesOrNo(reader, "prompt.example");
		if (showExample == null) {
			DebugLogger.log("log.wizard.cancelled");
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}
		DebugLogger.log("log.wizard.exampleAnswer", showExample);
		if (showExample) {
			DebugLogger.log("log.wizard.exampleShown");
			System.out.println(LangManager.get("example.path"));
		} else {
			DebugLogger.log("log.wizard.exampleSkipped");
		}

		AlphaCheckResult target = askTarget(reader);
		if (target == null) {
			DebugLogger.log("log.wizard.cancelled");
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}

		DebugLogger.log("log.wizard.targetSelected", target.getJarPath().toString(),
				target.getVersionPath().toString());
		System.out.println(LangManager.format("msg.target", target.getJarPath().toString()));

		PatchSource source = askPatchSource(reader);
		if (source == null) {
			DebugLogger.log("log.wizard.cancelled");
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}
		DebugLogger.log("log.wizard.sourceSelected", source.getDirectory().toString(),
				source.getEntries().size());
		System.out.println(LangManager.format("msg.patch_source",
				source.getDirectory().toString(), source.getEntries().size()));

		DebugLogger.log("log.wizard.confirmQuestion");
		Boolean confirmed = askYesOrNo(reader, "prompt.confirm");
		if (confirmed == null) {
			DebugLogger.log("log.wizard.cancelled");
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}
		DebugLogger.log("log.wizard.confirmAnswer", confirmed);
		if (!confirmed) {
			DebugLogger.log("log.wizard.cancelled");
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}

		DebugLogger.log("log.wizard.patchStart");
		boolean modified;
		try {
			modified = JarPatcher.patch(target.getJarPath(), source.getEntries());
		} catch (IOException | IllegalArgumentException e) {
			DebugLogger.log("log.wizard.patchError", errorMessage(e));
			System.out.println(LangManager.format("error.patch_failed", errorMessage(e)));
			return;
		}
		if (!modified) {
			DebugLogger.log("log.wizard.nothingToPatch");
			System.out.println(LangManager.get("error.nothing_to_patch"));
			return;
		}
		DebugLogger.log("log.wizard.jarDone", target.getJarPath().toString());

		DebugLogger.log("log.wizard.pclStart", target.getVersionPath().toString());
		try {
			PclSetupPatcher.patch(target.getVersionPath());
		} catch (IOException | IllegalArgumentException e) {
			DebugLogger.log("log.wizard.pclError", errorMessage(e));
			System.out.println(LangManager.format("error.pcl_failed_after_jar",
					JarPatcher.getBackupPath(target.getJarPath()).toString(), errorMessage(e)));
			return;
		}

		DebugLogger.log("log.wizard.done");
		System.out.println(LangManager.get("msg.done"));
	}

	/**
	 * 使用 prompt.lang 在开局询问界面语言, 输入非法时提示并重新询问
	 * @param reader 输入读取器
	 * @return 规范化后的语言代码 ("en" / "zh_cn"), 遇到 EOF 或读取失败时返回 null
	 */
	public static String promptLanguage(BufferedReader reader) {
		DebugLogger.log("log.lang.promptStart");
		while (true) {
			String input = readLine(reader, LangManager.get("prompt.lang"));
			if (input == null) {
				DebugLogger.log("log.lang.promptEof");
				return null;
			}

			DebugLogger.log("log.lang.promptInput", input);
			String raw = stripQuotes(input);
			String language = Parsers.parseLang(raw);
			if (language != null) {
				return language;
			}
			DebugLogger.log("log.lang.promptInvalid", raw);
			System.out.println(LangManager.format("error.invalid_lang", raw));
		}
	}

	/**
	 * 循环询问目标路径, 直到得到合法的 Minecraft Alpha JAR, 输入 Q 或遇到 EOF 时返回 null
	 * @param reader 输入读取器
	 * @return Alpha 检查结果, 用户退出时返回 null
	 */
	private static AlphaCheckResult askTarget(BufferedReader reader) {
		while (true) {
			String input = readLine(reader, LangManager.get("prompt.path"));
			if (input == null) {
				return null;
			}

			String raw = stripQuotes(input);
			if (raw.isEmpty()) {
				continue;
			}
			if ("q".equalsIgnoreCase(raw)) {
				return null;
			}

			DebugLogger.log("log.wizard.targetRaw", raw);
			AlphaCheckResult result = resolveTarget(raw);
			if (result != null) {
				return result;
			}
		}
	}

	/**
	 * 把用户输入解析成 Alpha 检查结果, 失败时打印对应错误
	 * @param raw 去除空白与成对引号后的输入
	 * @return 检查结果, 解析失败时返回 null
	 */
	private static AlphaCheckResult resolveTarget(String raw) {
		Path path;
		try {
			path = Paths.get(raw);
		} catch (InvalidPathException e) {
			System.out.println(LangManager.format("error.path", raw));
			return null;
		}

		if (!Files.exists(path)) {
			System.out.println(LangManager.format("error.not_found", path.toString()));
			return null;
		}

		if (!Files.isRegularFile(path) && !Files.isDirectory(path)) {
			System.out.println(LangManager.format("error.path", path.toString()));
			return null;
		}

		try {
			return AlphaChecker.check(path);
		} catch (IOException e) {
			System.out.println(LangManager.format("error.invalid_version_reason", path.toString(), errorMessage(e)));
			return null;
		}
	}

	/**
	 * 循环询问材质文件夹路径, 直到加载到非空的补丁资源, 输入 Q 或遇到 EOF 时返回 null
	 * @param reader 输入读取器
	 * @return 补丁资源来源, 用户退出时返回 null
	 */
	private static PatchSource askPatchSource(BufferedReader reader) {
		while (true) {
			String input = readLine(reader, LangManager.get("prompt.patch"));
			if (input == null) {
				return null;
			}

			String raw = stripQuotes(input);
			if (raw.isEmpty()) {
				continue;
			}
			if ("q".equalsIgnoreCase(raw)) {
				return null;
			}

			DebugLogger.log("log.wizard.sourceRaw", raw);
			PatchSource source = resolvePatchSource(raw);
			if (source != null) {
				return source;
			}
		}
	}

	/**
	 * 把用户输入解析成补丁资源来源, 失败时打印对应错误
	 * @param raw 去除空白与成对引号后的输入
	 * @return 补丁资源来源, 解析失败时返回 null
	 */
	private static PatchSource resolvePatchSource(String raw) {
		Path path;
		try {
			path = Paths.get(raw);
		} catch (InvalidPathException e) {
			System.out.println(LangManager.format("error.path", raw));
			return null;
		}

		if (!Files.exists(path)) {
			System.out.println(LangManager.format("error.not_found", path.toString()));
			return null;
		}
		if (!Files.isDirectory(path)) {
			System.out.println(LangManager.format("error.patch_dir", path.toString()));
			return null;
		}

		try {
			PatchSource source = PatchSource.loadDirectory(path);
			if (source.getEntries().isEmpty()) {
				System.out.println(LangManager.format("error.patch_empty", source.getDirectory().toString()));
				return null;
			}
			return source;
		} catch (IOException e) {
			System.out.println(LangManager.format("error.patch_source",
					path.toString(), String.valueOf(e.getMessage())));
			return null;
		}
	}

	/**
	 * 循环询问是/否问题, 输入无法识别时提示并重新询问
	 * @param reader 输入读取器
	 * @param promptKey 提示文本的语言键
	 * @return 用户的选择, 遇到 EOF 时返回 null
	 */
	private static Boolean askYesOrNo(BufferedReader reader, String promptKey) {
		while (true) {
			String input = readLine(reader, LangManager.get(promptKey));
			if (input == null) {
				return null;
			}

			Boolean answer = Parsers.parseYesOrNo(stripQuotes(input));
			if (answer != null) {
				return answer;
			}
			DebugLogger.log("log.wizard.invalidYesNo", stripQuotes(input));
			System.out.println(LangManager.get("error.invalid_input"));
		}
	}

	/**
	 * 去掉输入首尾的空白和成对引号, 兼容终端拖入文件时自动包裹的双引号
	 * @param input 原始输入, 可以为 null
	 * @return 清理后的输入, 输入为 null 时返回空字符串
	 */
	private static String stripQuotes(String input) {
		if (input == null) {
			return "";
		}

		String out = input.trim();
		if (out.length() >= 2) {
			char first = out.charAt(0);
			char last = out.charAt(out.length() - 1);
			if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
				out = out.substring(1, out.length() - 1).trim();
			}
		}
		return out;
	}

	/**
	 * 打印提示并读取一行
	 * @param reader 输入读取器
	 * @param prompt 提示文本
	 * @return 读取到的行, 遇到 EOF 或读取失败时返回 null
	 */
	private static String readLine(BufferedReader reader, String prompt) {
		System.out.print(prompt);
		System.out.flush();
		try {
			return reader.readLine();
		} catch (IOException e) {
			System.out.println();
			System.out.println(LangManager.format("error.input_read", errorMessage(e)));
			return null;
		}
	}

	/**
	 * 取得异常的可读信息, 信息为 null 时退回异常类名
	 * @param e 异常
	 * @return 可读错误信息
	 */
	private static String errorMessage(Exception e) {
		String message = e.getMessage();
		return message == null ? e.getClass().getSimpleName() : message;
	}
}
