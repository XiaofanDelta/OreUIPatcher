package delta.xiaofan.oreuipatcher.patcher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import delta.xiaofan.oreuipatcher.utils.check.AlphaCheckResult;
import delta.xiaofan.oreuipatcher.utils.check.AlphaChecker;

/**
 * Minecraft Alpha JAR 修补器, 备份原 JAR 后用补丁条目替换或新增 JAR 内资源
 */
public final class JarPatcher {
	private static final String BACKUP_SUFFIX = ".bak";
	private static final String META_INF_PREFIX = "META-INF/";
	private static final int BUFFER_SIZE = 8192;

	private JarPatcher() {
	}

	/**
	 * 用补丁条目修补 Minecraft Alpha JAR, 替换已有条目并追加不存在的条目
	 * <p>
	 * 首次修改前会把原 JAR 复制为同目录下的 {@code <jar 文件名>.bak}, 已存在的备份不会覆盖
	 * @param target 目标 JAR 文件或 Minecraft Alpha 版本目录
	 * @param patchEntries 补丁条目, 键为 JAR 内条目路径 (允许使用反斜杠, 会自动转为斜杠), 值为条目内容
	 * @throws IOException 目标不合法、读写 JAR 失败或临时文件替换失败时抛出
	 */
	public static void patch(Path target, Map<String, byte[]> patchEntries) throws IOException {
		if (patchEntries == null) {
			throw new IllegalArgumentException("patchEntries must not be null");
		}

		AlphaCheckResult checkResult = AlphaChecker.check(target);
		Path jarFile = checkResult.getJarPath();
		Map<String, byte[]> patches = normalizePatches(patchEntries);
		if (patches.isEmpty()) {
			return;
		}

		Path parent = jarFile.getParent();
		Path tempFile = Files.createTempFile(parent, jarFile.getFileName().toString() + ".", ".tmp");
		try {
			writePatchedJar(jarFile, tempFile, patches);
			createBackupIfNeeded(jarFile);
			moveReplacing(tempFile, jarFile);
		} finally {
			try {
				Files.deleteIfExists(tempFile);
			} catch (IOException ignored) {
				// 清理临时文件失败不覆盖原始异常
			}
		}
	}

	/**
	 * 校验并规范化补丁条目, 忽略签名文件条目
	 * @param patchEntries 原始补丁条目
	 * @return 键为规范 JAR 条目路径的有序补丁表
	 */
	private static Map<String, byte[]> normalizePatches(Map<String, byte[]> patchEntries) {
		Map<String, byte[]> normalized = new LinkedHashMap<>();
		for (Map.Entry<String, byte[]> raw : patchEntries.entrySet()) {
			String name = normalizeEntryName(raw.getKey());
			byte[] data = raw.getValue();
			if (data == null) {
				throw new IllegalArgumentException("Patch entry data must not be null: " + raw.getKey());
			}
			if (isSignatureFile(name)) {
				continue;
			}
			if (normalized.containsKey(name)) {
				throw new IllegalArgumentException("Duplicate patch entry: " + name);
			}
			normalized.put(name, data);
		}
		return normalized;
	}

	/**
	 * 把补丁条目名规范化为 JAR 内使用的正斜杠相对路径
	 * @param rawName 原始条目名
	 * @return 规范化后的条目名
	 */
	private static String normalizeEntryName(String rawName) {
		if (rawName == null) {
			throw new IllegalArgumentException("Patch entry name must not be null");
		}

		String name = rawName.replace('\\', '/');
		if (name.isEmpty() || name.startsWith("/") || name.endsWith("/")) {
			throw new IllegalArgumentException("Invalid patch entry name: " + rawName);
		}
		if (name.length() >= 2 && name.charAt(1) == ':') {
			throw new IllegalArgumentException("Invalid patch entry name: " + rawName);
		}

		String[] parts = name.split("/", -1);
		for (String part : parts) {
			if (part.isEmpty() || ".".equals(part) || "..".equals(part)) {
				throw new IllegalArgumentException("Invalid patch entry name: " + rawName);
			}
		}
		return name;
	}

	/**
	 * 判断条目是否为需要跳过的 JAR 签名文件
	 * @param entryName JAR 内条目名
	 * @return META-INF 下的 .SF、.RSA 或 .DSA 文件返回 true, 否则返回 false
	 */
	private static boolean isSignatureFile(String entryName) {
		if (!entryName.startsWith(META_INF_PREFIX)) {
			return false;
		}
		String upper = entryName.toUpperCase(Locale.ROOT);
		return upper.endsWith(".SF") || upper.endsWith(".RSA") || upper.endsWith(".DSA");
	}

	/**
	 * 把原 JAR 与补丁条目写入临时 JAR
	 * @param jarFile 原 JAR
	 * @param tempFile 临时 JAR
	 * @param patches 已规范化的补丁条目
	 * @throws IOException 读写 ZIP 失败时抛出
	 */
	private static void writePatchedJar(Path jarFile, Path tempFile, Map<String, byte[]> patches) throws IOException {
		Set<String> remaining = new LinkedHashSet<>(patches.keySet());

		try (ZipFile zip = new ZipFile(jarFile.toFile());
				ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(tempFile))) {
			Enumeration<? extends ZipEntry> entries = zip.entries();
			while (entries.hasMoreElements()) {
				ZipEntry entry = entries.nextElement();
				String name = entry.getName();
				if (isSignatureFile(name)) {
					continue;
				}

				byte[] replacement = patches.get(name);
				if (replacement != null) {
					if (!remaining.remove(name)) {
						continue;
					}
					writeBytesEntry(out, name, replacement, entry.getTime());
				} else {
					copyEntry(zip, out, entry);
				}
			}

			for (String name : remaining) {
				writeBytesEntry(out, name, patches.get(name), -1);
			}
		}
	}

	/**
	 * 把原 JAR 中未修改的条目原样解压后写入临时 JAR
	 * @param zip 已打开的原 JAR
	 * @param out 临时 JAR 输出流
	 * @param source 原条目
	 * @throws IOException 读取或写入失败时抛出
	 */
	private static void copyEntry(ZipFile zip, ZipOutputStream out, ZipEntry source) throws IOException {
		ZipEntry target = newZipEntry(source.getName(), source.getTime());
		if (source.getComment() != null) {
			target.setComment(source.getComment());
		}

		if (source.isDirectory()) {
			target.setMethod(ZipEntry.STORED);
			target.setSize(0);
			target.setCompressedSize(0);
			target.setCrc(0);
			out.putNextEntry(target);
			out.closeEntry();
			return;
		}

		target.setMethod(ZipEntry.DEFLATED);
		out.putNextEntry(target);
		try (InputStream in = zip.getInputStream(source)) {
			byte[] buffer = new byte[BUFFER_SIZE];
			int read;
			while ((read = in.read(buffer)) != -1) {
				out.write(buffer, 0, read);
			}
		}
		out.closeEntry();
	}

	/**
	 * 把一个补丁条目写入临时 JAR
	 * @param out 临时 JAR 输出流
	 * @param name 条目路径
	 * @param data 条目内容
	 * @param time 条目时间戳, 小于 0 时使用当前时间
	 * @throws IOException 写入失败时抛出
	 */
	private static void writeBytesEntry(ZipOutputStream out, String name, byte[] data, long time) throws IOException {
		ZipEntry entry = newZipEntry(name, time);
		entry.setMethod(ZipEntry.DEFLATED);
		out.putNextEntry(entry);
		out.write(data);
		out.closeEntry();
	}

	/**
	 * 创建 ZIP 条目并保留有效的时间戳
	 * @param name 条目路径
	 * @param time 原条目时间戳
	 * @return 新建的 ZIP 条目
	 */
	private static ZipEntry newZipEntry(String name, long time) {
		ZipEntry entry = new ZipEntry(name);
		if (time >= 0) {
			entry.setTime(time);
		}
		return entry;
	}

	/**
	 * 原 JAR 还没有备份时创建 .bak 备份
	 * @param jarFile 原 JAR
	 * @return 备份文件路径
	 * @throws IOException 备份已存在但不是普通文件或复制失败时抛出
	 */
	private static Path createBackupIfNeeded(Path jarFile) throws IOException {
		Path backupFile = jarFile.resolveSibling(jarFile.getFileName().toString() + BACKUP_SUFFIX);
		if (Files.exists(backupFile)) {
			if (!Files.isRegularFile(backupFile)) {
				throw new IOException("Backup path exists but is not a regular file: " + backupFile);
			}
			return backupFile;
		}
		Files.copy(jarFile, backupFile, StandardCopyOption.COPY_ATTRIBUTES);
		return backupFile;
	}

	/**
	 * 用写完并关闭的临时文件替换目标 JAR, 支持时优先原子移动
	 * @param tempFile 临时 JAR
	 * @param jarFile 目标 JAR
	 * @throws IOException 替换失败时抛出
	 */
	private static void moveReplacing(Path tempFile, Path jarFile) throws IOException {
		try {
			Files.move(tempFile, jarFile,
					StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(tempFile, jarFile, StandardCopyOption.REPLACE_EXISTING);
		}
	}
}
