package delta.xiaofan.oreuipatcher.patcher;

import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.DebugLogger;
import delta.xiaofan.oreuipatcher.utils.check.AlphaCheckResult;
import delta.xiaofan.oreuipatcher.utils.check.AlphaChecker;
import delta.xiaofan.oreuipatcher.utils.check.AlphaJarChecker;

/**
 * Minecraft Alpha JAR 修补器, 备份原 JAR 后用补丁条目替换或新增 JAR 内资源
 */
public final class JarPatcher {
	private static final String BACKUP_SUFFIX = ".bak";
	private static final String META_INF_PREFIX = "META-INF/";
	private static final String MANIFEST_ENTRY = "META-INF/MANIFEST.MF";
	private static final String MINECRAFT_CLASS_ENTRY = "net/minecraft/client/Minecraft.class";
	private static final String LOCK_DIR_NAME = "oreuipatcher-locks";
	private static final int BUFFER_SIZE = 8192;

	private JarPatcher() {
	}

	/**
	 * 用补丁条目修补 Minecraft Alpha JAR, 替换已有条目并追加不存在的条目
	 * <p>
	 * 首次修改前会把原 JAR 校验后复制为同目录下的 {@code <jar 文件名>.bak}, 已存在的备份必须仍是合法的 Alpha JAR 且不会被覆盖
	 * @param target 目标 JAR 文件或 Minecraft Alpha 版本目录
	 * @param patchEntries 补丁条目, 键为 JAR 内条目路径 (允许使用反斜杠, 会自动转为斜杠), 值为条目内容
	 * @return 实际修改了 JAR 时返回 true, 补丁表为空或过滤签名条目后为空时返回 false
	 * @throws IOException 目标不合法、读写 JAR 失败、备份无效或临时文件替换失败时抛出
	 */
	public static synchronized boolean patch(Path target, Map<String, byte[]> patchEntries) throws IOException {
		if (patchEntries == null) {
			throw new IllegalArgumentException(LangManager.get("error.patch_entries_null"));
		}

		DebugLogger.log("log.patch.start", String.valueOf(target), patchEntries.size());
		AlphaCheckResult initialCheck = AlphaChecker.check(target);
		DebugLogger.log("log.patch.initial_validated", initialCheck.getJarPath().toString());
		Map<String, byte[]> patches = normalizePatches(patchEntries);
		DebugLogger.log("log.patch.normalized", patchEntries.size(), patches.size());
		if (patches.isEmpty()) {
			DebugLogger.log("log.patch.nothing_to_do");
			return false;
		}

		Path lockFile = lockFileFor(initialCheck.getJarPath());
		DebugLogger.log("log.patch.lock_file", lockFile.toString());
		Files.createDirectories(lockFile.getParent());
		try (FileChannel lockChannel = FileChannel.open(lockFile,
				StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
			FileLock lock = lockChannel.lock();
			DebugLogger.log("log.patch.lock_acquired", lockFile.toString());
			try {
				AlphaCheckResult checkResult = AlphaChecker.check(initialCheck.getJarPath());
				Path jarFile = checkResult.getJarPath();
				DebugLogger.log("log.patch.recheck", jarFile.toString(), checkResult.getVersionPath().toString());
				Path parent = jarFile.getParent();
				Path tempFile = Files.createTempFile(parent, jarFile.getFileName().toString() + ".", ".tmp");
				DebugLogger.log("log.patch.temp_created", tempFile.toString());
				try {
					writePatchedJar(jarFile, tempFile, patches);
					DebugLogger.log("log.patch.temp_written", tempFile.toString());
					forceFile(tempFile);
					DebugLogger.log("log.patch.temp_forced");
					if (!AlphaJarChecker.isValidArchive(tempFile)) {
						DebugLogger.log("log.patch.output_invalid", tempFile.toString());
						throw new IOException(LangManager.format("error.patched_jar_invalid", tempFile.toString()));
					}
					DebugLogger.log("log.patch.output_valid");

					Path backupFile = createBackupIfNeeded(jarFile);
					moveReplacing(tempFile, jarFile, backupFile);
					DebugLogger.log("log.patch.success", jarFile.toString());
					return true;
				} finally {
					deleteQuietly(tempFile);
				}
			} finally {
				lock.release();
				DebugLogger.log("log.patch.lock_released");
			}
		}
	}

	/**
	 * 取得目标 JAR 对应的 .bak 备份路径
	 * @param jarFile JAR 文件路径
	 * @return 同目录下追加 .bak 的备份路径
	 */
	public static Path getBackupPath(Path jarFile) {
		if (jarFile == null) {
			throw new IllegalArgumentException(LangManager.get("error.jar_file_null"));
		}
		return jarFile.resolveSibling(jarFile.getFileName().toString() + BACKUP_SUFFIX);
	}

	/**
	 * 校验并规范化补丁条目, 忽略签名文件条目并拒绝修改受保护条目
	 * @param patchEntries 原始补丁条目
	 * @return 键为规范 JAR 条目路径的有序补丁表
	 */
	private static Map<String, byte[]> normalizePatches(Map<String, byte[]> patchEntries) {
		Map<String, byte[]> normalized = new LinkedHashMap<>();
		for (Map.Entry<String, byte[]> raw : patchEntries.entrySet()) {
			String name = normalizeEntryName(raw.getKey());
			byte[] data = raw.getValue();
			if (data == null) {
				throw new IllegalArgumentException(LangManager.format("error.patch_data_null", raw.getKey()));
			}
			if (isSignatureFile(name)) {
				continue;
			}
			if (isProtectedEntry(name)) {
				throw new IllegalArgumentException(LangManager.format("error.patch_entry_protected", name));
			}
			if (normalized.containsKey(name)) {
				throw new IllegalArgumentException(LangManager.format("error.patch_entry_duplicate", name));
			}
			normalized.put(name, data);
		}
		return normalized;
	}

	/**
	 * 判断条目是否为禁止补丁修改的关键条目
	 * @param entryName JAR 内条目名
	 * @return MANIFEST.MF 或客户端主类返回 true, 否则返回 false
	 */
	private static boolean isProtectedEntry(String entryName) {
		return MANIFEST_ENTRY.equals(entryName) || MINECRAFT_CLASS_ENTRY.equals(entryName);
	}

	/**
	 * 把补丁条目名规范化为 JAR 内使用的正斜杠相对路径
	 * @param rawName 原始条目名
	 * @return 规范化后的条目名
	 */
	private static String normalizeEntryName(String rawName) {
		if (rawName == null) {
			throw new IllegalArgumentException(LangManager.get("error.patch_entry_name_null"));
		}

		String name = rawName.replace('\\', '/');
		if (name.isEmpty() || name.startsWith("/") || name.endsWith("/")) {
			throw new IllegalArgumentException(LangManager.format("error.patch_entry_name_invalid", rawName));
		}
		if (name.length() >= 2 && name.charAt(1) == ':') {
			throw new IllegalArgumentException(LangManager.format("error.patch_entry_name_invalid", rawName));
		}

		String[] parts = name.split("/", -1);
		for (String part : parts) {
			if (part.isEmpty() || ".".equals(part) || "..".equals(part)) {
				throw new IllegalArgumentException(LangManager.format("error.patch_entry_name_invalid", rawName));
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
					DebugLogger.log("log.patch.skipped_signature", name);
					continue;
				}

				byte[] replacement = patches.get(name);
				if (replacement != null) {
					if (!remaining.remove(name)) {
						continue;
					}
					writeBytesEntry(out, name, replacement, entry.getTime());
					DebugLogger.log("log.patch.replaced_entry", name, replacement.length);
				} else {
					copyEntry(zip, out, entry);
				}
			}

			for (String name : remaining) {
				byte[] data = patches.get(name);
				writeBytesEntry(out, name, data, -1);
				DebugLogger.log("log.patch.added_entry", name, data.length);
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
	 * 原 JAR 还没有备份时创建并校验 .bak 备份, 已有备份时校验其仍为合法的 Alpha JAR
	 * @param jarFile 原 JAR
	 * @return 备份文件路径
	 * @throws IOException 备份无效、已存在但不是普通文件或复制失败时抛出
	 */
	private static Path createBackupIfNeeded(Path jarFile) throws IOException {
		Path backupFile = getBackupPath(jarFile);
		if (Files.exists(backupFile, LinkOption.NOFOLLOW_LINKS)) {
			DebugLogger.log("log.patch.backup_exists", backupFile.toString());
			validateBackup(backupFile);
			return backupFile;
		}

		DebugLogger.log("log.patch.backup_creating", backupFile.toString());
		Path tempBackup = Files.createTempFile(jarFile.getParent(), backupFile.getFileName().toString() + ".", ".tmp");
		DebugLogger.log("log.patch.backup_temp", tempBackup.toString());
		try {
			Files.copy(jarFile, tempBackup, StandardCopyOption.REPLACE_EXISTING);
			forceFile(tempBackup);
			if (!AlphaJarChecker.isValidArchive(tempBackup)) {
				DebugLogger.log("log.patch.backup_invalid", tempBackup.toString());
				throw new IOException(LangManager.format("error.backup_copy_invalid", tempBackup.toString()));
			}
			try {
				Files.move(tempBackup, backupFile, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				try {
					Files.move(tempBackup, backupFile);
				} catch (FileAlreadyExistsException race) {
					validateBackup(backupFile);
				}
			} catch (FileAlreadyExistsException race) {
				validateBackup(backupFile);
			}
		} finally {
			deleteQuietly(tempBackup);
		}
		DebugLogger.log("log.patch.backup_ready", backupFile.toString());
		return backupFile;
	}

	/**
	 * 校验已有备份是普通文件且为完整可读的 Minecraft Alpha JAR
	 * @param backupFile 备份路径
	 * @throws IOException 备份类型或内容无效时抛出
	 */
	private static void validateBackup(Path backupFile) throws IOException {
		if (!Files.isRegularFile(backupFile, LinkOption.NOFOLLOW_LINKS)) {
			DebugLogger.log("log.patch.backup_invalid", backupFile.toString());
			throw new IOException(LangManager.format("error.backup_not_regular", backupFile.toString()));
		}
		if (!AlphaJarChecker.isValidArchive(backupFile)) {
			DebugLogger.log("log.patch.backup_invalid", backupFile.toString());
			throw new IOException(LangManager.format("error.backup_invalid_existing", backupFile.toString()));
		}
		DebugLogger.log("log.patch.backup_valid", backupFile.toString());
	}

	/**
	 * 用写完并关闭的临时文件替换目标 JAR, 支持时优先原子移动; 降级移动失败时尝试恢复当前内容
	 * @param tempFile 临时 JAR
	 * @param jarFile 目标 JAR
	 * @param backupFile 备份文件路径, 用于失败提示
	 * @throws IOException 替换失败时抛出
	 */
	private static void moveReplacing(Path tempFile, Path jarFile, Path backupFile) throws IOException {
		DebugLogger.log("log.patch.move_atomic", tempFile.toString(), jarFile.toString());
		try {
			Files.move(tempFile, jarFile,
					StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			DebugLogger.log("log.patch.move_success", jarFile.toString());
			return;
		} catch (AtomicMoveNotSupportedException e) {
			// 降级为普通替换前先保留当前 JAR 的完整副本, 失败时用于恢复
			DebugLogger.log("log.patch.move_fallback");
		}

		Path rollbackFile = Files.createTempFile(jarFile.getParent(), jarFile.getFileName().toString() + ".", ".rollback.tmp");
		try {
			Files.copy(jarFile, rollbackFile, StandardCopyOption.REPLACE_EXISTING);
			forceFile(rollbackFile);
			DebugLogger.log("log.patch.rollback_ready", rollbackFile.toString());
			try {
				Files.move(tempFile, jarFile, StandardCopyOption.REPLACE_EXISTING);
				DebugLogger.log("log.patch.move_success", jarFile.toString());
			} catch (IOException moveError) {
				try {
					Files.copy(rollbackFile, jarFile, StandardCopyOption.REPLACE_EXISTING);
					forceFile(jarFile);
					DebugLogger.log("log.patch.move_failed_restored");
				} catch (IOException restoreError) {
					moveError.addSuppressed(restoreError);
					DebugLogger.log("log.patch.move_failed_restore_failed", String.valueOf(restoreError.getMessage()));
					throw new IOException(LangManager.format("error.replace_failed_restore_failed", backupFile.toString()), moveError);
				}
				throw new IOException(LangManager.format("error.replace_failed_restored", backupFile.toString()), moveError);
			}
		} finally {
			deleteQuietly(rollbackFile);
		}
	}

	/**
	 * 为指定 JAR 生成跨进程锁文件路径, 位于系统临时目录的 oreuipatcher-locks 子目录
	 * @param jarFile 目标 JAR
	 * @return 锁文件路径
	 * @throws IOException 无法解析真实路径时抛出
	 */
	private static Path lockFileFor(Path jarFile) throws IOException {
		String tempDir = System.getProperty("java.io.tmpdir");
		if (tempDir == null || tempDir.isEmpty()) {
			throw new IOException(LangManager.get("error.tmpdir_unavailable"));
		}
		Path realJar = jarFile.toRealPath();
		String digest = sha256Hex(realJar.toString());
		return Paths.get(tempDir, LOCK_DIR_NAME).resolve(digest + ".lock");
	}

	/**
	 * 计算字符串的 SHA-256 十六进制摘要, 用作锁文件名
	 * @param text 输入文本
	 * @return 小写十六进制摘要
	 */
	private static String sha256Hex(String text) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
			char[] hex = new char[hash.length * 2];
			char[] digits = "0123456789abcdef".toCharArray();
			for (int i = 0; i < hash.length; i++) {
				int value = hash[i] & 0xFF;
				hex[i * 2] = digits[value >>> 4];
				hex[i * 2 + 1] = digits[value & 0x0F];
			}
			return new String(hex);
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(LangManager.get("error.sha256_unavailable"), e);
		}
	}

	/**
	 * 把文件内容强制刷写到存储设备
	 * @param file 待刷写的文件
	 * @throws IOException 打开或刷写失败时抛出
	 */
	private static void forceFile(Path file) throws IOException {
		try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE)) {
			channel.force(true);
		}
	}

	/**
	 * 静默清理临时文件, 清理失败不覆盖原始异常
	 * @param path 待删除的临时文件
	 */
	private static void deleteQuietly(Path path) {
		try {
			Files.deleteIfExists(path);
		} catch (IOException ignored) {
			// 清理失败不影响主流程结果
		}
	}
}
