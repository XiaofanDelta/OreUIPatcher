package delta.xiaofan.oreuipatcher.patcher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import delta.xiaofan.oreuipatcher.OreUIPatcher;
import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.Parsers;

/**
 * 无参数交互式向导, 询问目标 JAR, 展示示例, 确认后交给补丁核心处理
 */
public final class Interactive {
	private Interactive() {
	}

	/**
	 * 运行交互式向导, 直到用户退出或完成一次确认
	 */
	public static void runInteractive() {
		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

		System.out.println(OreUIPatcher.versionInformation);

		Path jar = askTargetJar(reader);
		if (jar == null) {
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}

		System.out.println(LangManager.format("msg.target", jar.toString()));

		Boolean showExample = askYesOrNo(reader, "prompt.example");
		if (showExample == null) {
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}
		if (showExample) {
			System.out.println(LangManager.get("example.path"));
		}

		Boolean confirmed = askYesOrNo(reader, "prompt.confirm");
		if (confirmed == null || !confirmed) {
			System.out.println(LangManager.get("msg.cancel"));
			return;
		}

		// TODO: 接入 JarPatcher / PatchSource / PclSetupPatcher
		System.out.println(LangManager.get("msg.not_implemented"));
	}

	/**
	 * 循环询问目标路径, 直到得到可用的 JAR
	 * @param reader 输入读取器
	 * @return 可用的 JAR 路径, 输入 Q 或遇到 EOF 时返回 null
	 */
	private static Path askTargetJar(BufferedReader reader) {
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

			Path jar = resolveJar(raw);
			if (jar != null) {
				return jar;
			}
		}
	}

	/**
	 * 把用户输入解析成 JAR 路径, 失败时打印对应错误
	 * @param raw 去除空白与成对引号后的输入
	 * @return JAR 路径, 解析失败时返回 null
	 */
	private static Path resolveJar(String raw) {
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

		if (Files.isRegularFile(path)) {
			if (isJar(path)) {
				return path;
			}
			System.out.println(LangManager.format("error.invalid_version", path.toString()));
			return null;
		}

		if (Files.isDirectory(path)) {
			Path dirName = path.getFileName();
			if (dirName != null) {
				Path nameJar = path.resolve(dirName.toString() + ".jar");
				if (Files.isRegularFile(nameJar)) {
					return nameJar;
				}
			}

			List<Path> jars = new ArrayList<>();
			try (Stream<Path> children = Files.list(path)) {
				children.filter(Files::isRegularFile)
						.filter(Interactive::isJar)
						.forEach(jars::add);
			} catch (IOException e) {
				System.out.println(LangManager.format("error.path", path.toString()));
				return null;
			}

			if (jars.size() == 1) {
				return jars.get(0);
			}
			System.out.println(LangManager.format("error.invalid_version", path.toString()));
			return null;
		}

		System.out.println(LangManager.format("error.path", path.toString()));
		return null;
	}

	/**
	 * 判断路径的文件名是否以 .jar 结尾 (忽略大小写)
	 * @param path 待判断的路径
	 * @return 文件名以 .jar 结尾时返回 true, 否则返回 false
	 */
	private static boolean isJar(Path path) {
		Path fileName = path.getFileName();
		return fileName != null
				&& fileName.toString().toLowerCase(Locale.ROOT).endsWith(".jar");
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
			return null;
		}
	}
}
