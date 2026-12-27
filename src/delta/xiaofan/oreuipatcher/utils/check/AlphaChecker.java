package delta.xiaofan.oreuipatcher.utils.check;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.DebugLogger;

/**
 * Minecraft Alpha 路径检查主入口, 接受 JAR 文件或版本目录并返回检查结果
 */
public final class AlphaChecker {
	private AlphaChecker() {
	}

	/**
	 * 检查输入的路径并返回包含 JAR 路径与版本目录路径的检查结果
	 * <p>
	 * 输入为 JAR 文件时先校验 JAR, 再校验其上级目录; 输入为目录时校验该目录 (同时校验其中的 JAR)
	 * @param input 待检查的 JAR 文件或版本目录
	 * @return 包含规范化绝对 JAR 路径与版本目录路径的检查结果
	 * @throws IOException 路径不存在、JAR 不是合法的 Minecraft Alpha JAR 或目录不是合法的 Minecraft Alpha 版本目录时抛出
	 */
	public static AlphaCheckResult check(Path input) throws IOException {
		if (input == null) {
			throw new IllegalArgumentException(LangManager.get("error.input_null"));
		}

		DebugLogger.log("log.check.start", input.toString());
		Path path = input.toAbsolutePath().normalize();
		DebugLogger.log("log.check.normalized", path.toString());
		if (!Files.exists(path)) {
			DebugLogger.log("log.check.notFound", path.toString());
			throw new IOException(LangManager.format("error.input_not_found", path.toString()));
		}

		if (Files.isRegularFile(path)) {
			DebugLogger.log("log.check.fileBranch", path.toString());
			if (!AlphaJarChecker.isValid(path)) {
				DebugLogger.log("log.check.jarInvalid", path.toString());
				throw new IOException(LangManager.format("error.invalid_alpha_jar", path.toString()));
			}
			DebugLogger.log("log.check.jarValid", path.toString());

			Path parent = path.getParent();
			DebugLogger.log("log.check.parent", String.valueOf(parent));
			if (parent == null || !AlphaVersionChecker.isValid(parent)) {
				DebugLogger.log("log.check.parentInvalid", String.valueOf(parent));
				throw new IOException(LangManager.format("error.invalid_alpha_version_parent", String.valueOf(parent)));
			}
			DebugLogger.log("log.check.success", path.toString(), parent.toString());
			return new AlphaCheckResult(path, parent);
		}

		if (Files.isDirectory(path)) {
			DebugLogger.log("log.check.dirBranch", path.toString());
			if (!AlphaVersionChecker.isValid(path)) {
				DebugLogger.log("log.check.dirInvalid", path.toString());
				throw new IOException(LangManager.format("error.invalid_alpha_version", path.toString()));
			}

			Path dirName = path.getFileName();
			Path jar = dirName == null ? null : AlphaVersionChecker.findJar(path, dirName.toString());
			if (jar == null) {
				throw new IOException(LangManager.format("error.alpha_jar_missing_in_version", path.toString()));
			}
			Path normalizedJar = jar.toAbsolutePath().normalize();
			DebugLogger.log("log.check.success", normalizedJar.toString(), path.toString());
			return new AlphaCheckResult(normalizedJar, path);
		}

		DebugLogger.log("log.check.dirInvalid", path.toString());
		throw new IOException(LangManager.format("error.input_not_jar_or_dir", path.toString()));
	}
}
