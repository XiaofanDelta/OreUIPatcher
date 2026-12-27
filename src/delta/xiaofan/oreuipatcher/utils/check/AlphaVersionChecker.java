package delta.xiaofan.oreuipatcher.utils.check;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Minecraft Alpha 版本目录检查器, 校验版本 JSON 与对应的 Alpha JAR
 */
public final class AlphaVersionChecker {
	private static final Pattern OLD_ALPHA_TYPE = Pattern.compile("\"type\"\\s*:\\s*\"old_alpha\"");

	private AlphaVersionChecker() {
	}

	/**
	 * 判断输入的路径是否是合法的 Minecraft Alpha 版本目录
	 * @param versionDir 待检查的版本目录
	 * @return 目录内存在 id 与目录名一致、type 为 old_alpha 的版本 JSON 和合法的 Alpha JAR 时返回 true, 否则返回 false
	 */
	public static boolean isValid(Path versionDir) {
		if (versionDir == null) {
			return false;
		}

		try {
			if (!Files.isDirectory(versionDir)) {
				return false;
			}

			Path dirName = versionDir.getFileName();
			if (dirName == null) {
				return false;
			}
			String versionName = dirName.toString();

			Path jsonFile = versionDir.resolve(versionName + ".json");
			if (!Files.isRegularFile(jsonFile)) {
				return false;
			}

			String json = readJson(jsonFile);
			if (json == null
					|| !OLD_ALPHA_TYPE.matcher(json).find()
					|| !hasMatchingId(json, versionName)) {
				return false;
			}

			Path jar = findJar(versionDir, versionName);
			return jar != null && AlphaJarChecker.isValid(jar);
		} catch (IOException | SecurityException e) {
			return false;
		}
	}

	/**
	 * 读取版本 JSON 文本并去掉可能存在的 UTF-8 BOM
	 * @param jsonFile 版本 JSON 文件
	 * @return JSON 文本
	 * @throws IOException 读取文件失败时抛出
	 */
	private static String readJson(Path jsonFile) throws IOException {
		String json = new String(Files.readAllBytes(jsonFile), StandardCharsets.UTF_8);
		if (!json.isEmpty() && json.charAt(0) == '\uFEFF') {
			json = json.substring(1);
		}
		return json;
	}

	/**
	 * 判断版本 JSON 中是否存在与目录名一致的 id 字段
	 * @param json 版本 JSON 文本
	 * @param versionName 版本目录名
	 * @return 找到匹配的 id 字段时返回 true, 否则返回 false
	 */
	private static boolean hasMatchingId(String json, String versionName) {
		Pattern idPattern = Pattern.compile("\"id\"\\s*:\\s*\"" + Pattern.quote(versionName) + "\"");
		return idPattern.matcher(json).find();
	}

	/**
	 * 查找版本目录对应的 JAR, 优先使用与目录同名的 JAR, 否则使用目录内唯一的 JAR
	 * @param versionDir 版本目录
	 * @param versionName 版本目录名
	 * @return 找到的 JAR 路径, 无法唯一确定时返回 null
	 * @throws IOException 遍历目录失败时抛出
	 */
	private static Path findJar(Path versionDir, String versionName) throws IOException {
		Path namedJar = versionDir.resolve(versionName + ".jar");
		if (Files.isRegularFile(namedJar)) {
			return namedJar;
		}

		List<Path> jars = new ArrayList<>();
		try (DirectoryStream<Path> children = Files.newDirectoryStream(versionDir)) {
			for (Path child : children) {
				if (Files.isRegularFile(child) && isJarName(child)) {
					jars.add(child);
				}
			}
		}
		return jars.size() == 1 ? jars.get(0) : null;
	}

	/**
	 * 判断路径的文件名是否以 .jar 结尾 (忽略大小写)
	 * @param path 待判断的路径
	 * @return 文件名以 .jar 结尾时返回 true, 否则返回 false
	 */
	private static boolean isJarName(Path path) {
		Path fileName = path.getFileName();
		return fileName != null
				&& fileName.toString().toLowerCase(Locale.ROOT).endsWith(".jar");
	}
}
