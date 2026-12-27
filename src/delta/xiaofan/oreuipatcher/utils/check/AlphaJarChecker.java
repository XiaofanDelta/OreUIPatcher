package delta.xiaofan.oreuipatcher.utils.check;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Minecraft Alpha JAR 检查器, 通过客户端主类中的版本标记判断 JAR 是否合法
 */
public final class AlphaJarChecker {
	private static final String MINECRAFT_CLASS = "net/minecraft/client/Minecraft.class";
	private static final byte[] ALPHA_MARKER = "Minecraft Alpha".getBytes(StandardCharsets.US_ASCII);
	private static final int MAX_CLASS_SIZE = 16 * 1024 * 1024;

	private AlphaJarChecker() {
	}

	/**
	 * 判断输入的路径是否是合法的 Minecraft Alpha JAR
	 * @param path 待检查的路径
	 * @return 是存在的 .jar 文件、可正常读取且客户端主类包含 Alpha 版本标记时返回 true, 否则返回 false
	 */
	public static boolean isValid(Path path) {
		if (path == null || !Files.isRegularFile(path) || !isJarName(path)) {
			return false;
		}

		try (ZipFile zip = new ZipFile(path.toFile())) {
			ZipEntry entry = zip.getEntry(MINECRAFT_CLASS);
			if (entry == null || entry.isDirectory()) {
				return false;
			}

			byte[] bytes = readEntry(zip, entry);
			if (bytes == null || !hasClassMagic(bytes)) {
				return false;
			}
			return contains(bytes, ALPHA_MARKER);
		} catch (IOException | SecurityException error) {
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
	 * 判断字节内容是否以 Java 类文件魔数 CAFEBABE 开头
	 * @param bytes 文件字节
	 * @return 以 CAFEBABE 开头时返回 true, 否则返回 false
	 */
	private static boolean hasClassMagic(byte[] bytes) {
		return bytes.length >= 4
				&& (bytes[0] & 0xFF) == 0xCA
				&& (bytes[1] & 0xFF) == 0xFE
				&& (bytes[2] & 0xFF) == 0xBA
				&& (bytes[3] & 0xFF) == 0xBE;
	}

	/**
	 * 判断字节数组中是否包含指定字节序列
	 * @param source 被搜索的字节数组
	 * @param target 要查找的字节序列
	 * @return 找到时返回 true, 否则返回 false
	 */
	private static boolean contains(byte[] source, byte[] target) {
		if (target.length == 0) {
			return true;
		}
		if (source.length < target.length) {
			return false;
		}

		int lastStart = source.length - target.length;
		for (int i = 0; i <= lastStart; i++) {
			boolean matched = true;
			for (int j = 0; j < target.length; j++) {
				if (source[i + j] != target[j]) {
					matched = false;
					break;
				}
			}
			if (matched) {
				return true;
			}
		}
		return false;
	}
}
