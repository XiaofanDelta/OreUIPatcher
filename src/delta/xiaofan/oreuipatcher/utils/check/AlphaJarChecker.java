package delta.xiaofan.oreuipatcher.utils.check;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.Locale;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import delta.xiaofan.oreuipatcher.utils.DebugLogger;

/**
 * Minecraft Alpha JAR 检查器, 通过客户端主类常量池中的版本标记判断 JAR 是否合法
 */
public final class AlphaJarChecker {
	private static final String MINECRAFT_CLASS = "net/minecraft/client/Minecraft.class";
	private static final String ALPHA_TITLE_MARKER = "Minecraft Alpha v";
	private static final int MAX_CLASS_SIZE = 16 * 1024 * 1024;
	private static final long MAX_ARCHIVE_UNCOMPRESSED_SIZE = 256L * 1024 * 1024;

	private AlphaJarChecker() {
	}

	/**
	 * 判断输入的路径是否是合法的 Minecraft Alpha JAR
	 * @param path 待检查的路径
	 * @return 是存在的 .jar 文件、可完整读取且客户端主类常量池包含 Alpha 版本标题时返回 true, 否则返回 false
	 */
	public static boolean isValid(Path path) {
		if (path == null || !Files.isRegularFile(path) || !isJarName(path)) {
			DebugLogger.log("log.jar.not_jar_file", String.valueOf(path));
			return false;
		}
		return isValidArchive(path);
	}

	/**
	 * 按内容判断文件是否是合法的 Minecraft Alpha JAR, 不要求扩展名为 .jar
	 * <p>
	 * 适合校验临时文件或 .bak 备份, 会读取全部条目以校验压缩数据完整性
	 * @param path 待检查的文件路径
	 * @return 文件是完整可读的 Alpha JAR 时返回 true, 否则返回 false
	 */
	public static boolean isValidArchive(Path path) {
		if (path == null || !Files.isRegularFile(path)) {
			DebugLogger.log("log.jar.not_jar_file", String.valueOf(path));
			return false;
		}

		DebugLogger.log("log.jar.open", path.toString());
		try (ZipFile zip = new ZipFile(path.toFile())) {
			ZipEntry entry = zip.getEntry(MINECRAFT_CLASS);
			if (entry == null || entry.isDirectory()) {
				DebugLogger.log("log.jar.main_class_missing", path.toString());
				DebugLogger.log("log.jar.archive_failed", path.toString());
				return false;
			}

			byte[] bytes = readEntry(zip, entry);
			if (bytes == null) {
				DebugLogger.log("log.jar.archive_failed", path.toString());
				return false;
			}
			if (!hasAlphaVersionConstant(bytes)) {
				DebugLogger.log("log.jar.title_missing");
				DebugLogger.log("log.jar.archive_failed", path.toString());
				return false;
			}
			if (!canReadAllEntries(zip)) {
				DebugLogger.log("log.jar.archive_failed", path.toString());
				return false;
			}
			DebugLogger.log("log.jar.entries_ok", path.toString());
			DebugLogger.log("log.jar.archive_ok", path.toString());
			return true;
		} catch (IOException | SecurityException e) {
			DebugLogger.log("log.jar.archive_failed", path.toString());
			return false;
		}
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

	/**
	 * 读取 ZIP 条目内容, 超过大小上限时放弃读取
	 * @param zip 已打开的 ZIP 文件
	 * @param entry 待读取的条目
	 * @return 条目字节, 超过上限时返回 null
	 * @throws IOException 读取条目失败时抛出
	 */
	private static byte[] readEntry(ZipFile zip, ZipEntry entry) throws IOException {
		if (entry.getSize() > MAX_CLASS_SIZE) {
			return null;
		}

		try (InputStream in = zip.getInputStream(entry);
				ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			byte[] buffer = new byte[8192];
			int total = 0;
			int read;
			while ((read = in.read(buffer)) != -1) {
				total += read;
				if (total > MAX_CLASS_SIZE) {
					return null;
				}
				out.write(buffer, 0, read);
			}
			return out.toByteArray();
		}
	}

	/**
	 * 遍历所有条目并读到末尾, 确认压缩数据与 CRC 校验均能通过
	 * @param zip 已打开的 ZIP 文件
	 * @return 所有条目完整可读且解压总量未超限时返回 true, 否则返回 false
	 * @throws IOException 读取失败时抛出
	 */
	private static boolean canReadAllEntries(ZipFile zip) throws IOException {
		long total = 0;
		byte[] buffer = new byte[8192];
		Enumeration<? extends ZipEntry> entries = zip.entries();
		while (entries.hasMoreElements()) {
			ZipEntry entry = entries.nextElement();
			CRC32 crc = new CRC32();
			long entrySize = 0;
			try (InputStream in = zip.getInputStream(entry)) {
				int read;
				while ((read = in.read(buffer)) != -1) {
					crc.update(buffer, 0, read);
					entrySize += read;
					total += read;
					if (total > MAX_ARCHIVE_UNCOMPRESSED_SIZE) {
						DebugLogger.log("log.jar.archive_too_large", zip.getName());
						return false;
					}
				}
			}
			if (entry.getSize() >= 0 && entrySize != entry.getSize()) {
				DebugLogger.log("log.jar.entry_mismatch", entry.getName());
				return false;
			}
			if (entry.getCrc() >= 0 && crc.getValue() != entry.getCrc()) {
				DebugLogger.log("log.jar.entry_mismatch", entry.getName());
				return false;
			}
		}
		return true;
	}

	/**
	 * 解析 class 文件常量池, 判断是否存在 Alpha 版本标题的 CONSTANT_Utf8 常量
	 * @param bytes class 文件字节
	 * @return 存在形如 Minecraft Alpha v1.x 的 UTF-8 常量时返回 true, 否则返回 false
	 */
	private static boolean hasAlphaVersionConstant(byte[] bytes) {
		try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes))) {
			if (in.readInt() != 0xCAFEBABE) {
				return false;
			}
			in.readUnsignedShort();
			in.readUnsignedShort();
			int constantPoolCount = in.readUnsignedShort();

			for (int i = 1; i < constantPoolCount; i++) {
				int tag = in.readUnsignedByte();
				switch (tag) {
					case 1:
						String value = in.readUTF();
						if (isAlphaVersionTitle(value)) {
							DebugLogger.log("log.jar.title_found", value);
							return true;
						}
						break;
					case 3:
					case 4:
						skipFully(in, 4);
						break;
					case 5:
					case 6:
						skipFully(in, 8);
						i++;
						break;
					case 7:
					case 8:
					case 16:
					case 19:
					case 20:
						skipFully(in, 2);
						break;
					case 9:
					case 10:
					case 11:
					case 12:
					case 17:
					case 18:
						skipFully(in, 4);
						break;
					case 15:
						skipFully(in, 3);
						break;
					default:
						return false;
				}
			}
			return false;
		} catch (IOException e) {
			return false;
		}
	}

	/**
	 * 判断字符串是否为 Minecraft Alpha 的版本标题
	 * @param value 常量池中的字符串
	 * @return 包含 Minecraft Alpha v 加数字版本号时返回 true, 否则返回 false
	 */
	private static boolean isAlphaVersionTitle(String value) {
		int index = value.indexOf(ALPHA_TITLE_MARKER);
		if (index < 0) {
			return false;
		}
		int versionIndex = index + ALPHA_TITLE_MARKER.length();
		if (versionIndex >= value.length()) {
			return false;
		}
		char firstVersionChar = value.charAt(versionIndex);
		return firstVersionChar >= '0' && firstVersionChar <= '9';
	}

	/**
	 * 从输入流中跳过指定字节数, 跳过不足时抛出 EOFException
	 * @param in 输入流
	 * @param count 需要跳过的字节数
	 * @throws IOException 输入提前结束或读取失败时抛出
	 */
	private static void skipFully(DataInputStream in, int count) throws IOException {
		int remaining = count;
		while (remaining > 0) {
			int skipped = in.skipBytes(remaining);
			if (skipped <= 0) {
				if (in.read() == -1) {
					throw new java.io.EOFException();
				}
				skipped = 1;
			}
			remaining -= skipped;
		}
	}
}
