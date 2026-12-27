package delta.xiaofan.oreuipatcher.utils.check;

import java.nio.file.Path;

/**
 * Minecraft Alpha 路径检查结果, 保存 JAR 路径与版本目录路径
 */
public final class AlphaCheckResult {
	private final Path jarPath;
	private final Path versionPath;

	AlphaCheckResult(Path jarPath, Path versionPath) {
		this.jarPath = jarPath;
		this.versionPath = versionPath;
	}

	/**
	 * 拿到检查通过的 JAR 路径
	 * @return 规范化后的绝对 JAR 路径
	 */
	public Path getJarPath() {
		return jarPath;
	}

	/**
	 * 拿到检查通过的版本目录路径
	 * @return 规范化后的绝对版本目录路径
	 */
	public Path getVersionPath() {
		return versionPath;
	}
}
