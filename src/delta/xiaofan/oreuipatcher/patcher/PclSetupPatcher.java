package delta.xiaofan.oreuipatcher.patcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import delta.xiaofan.oreuipatcher.utils.check.AlphaVersionChecker;

/**
 * PCL 版本配置修补器, 确保版本目录的 PCL/Setup.ini 启用 VersionAdvanceAssetsV2
 */
public final class PclSetupPatcher {
	private static final String PCL_DIR_NAME = "PCL";
	private static final String SETUP_FILE_NAME = "Setup.ini";
	private static final String ADVANCE_ASSETS_KEY = "VersionAdvanceAssetsV2";
	private static final String ADVANCE_ASSETS_LINE = ADVANCE_ASSETS_KEY + ":True";
	private static final String DEFAULT_NEWLINE = "\r\n";

	private PclSetupPatcher() {
	}

	/**
	 * 在合法的 Minecraft Alpha 版本目录下创建或更新 PCL/Setup.ini, 确保存在 VersionAdvanceAssetsV2:True 并保留其它配置行
	 * @param versionDir 目标版本目录
	 * @return 创建或修改了 Setup.ini 时返回 true, 无需修改时返回 false
	 * @throws IOException 版本目录不存在、不是合法的 Minecraft Alpha 版本或读写 Setup.ini 失败时抛出
	 */
	public static boolean patch(Path versionDir) throws IOException {
		if (versionDir == null) {
			throw new IllegalArgumentException("versionDir must not be null");
		}
		if (!Files.isDirectory(versionDir)) {
			throw new IOException("Version directory not found: " + versionDir);
		}
		if (!AlphaVersionChecker.isValid(versionDir)) {
			throw new IOException("Not a valid Minecraft Alpha version directory: " + versionDir);
		}

		Path pclDir = versionDir.resolve(PCL_DIR_NAME);
		Path setupFile = pclDir.resolve(SETUP_FILE_NAME);

		if (!Files.exists(setupFile)) {
			Files.createDirectories(pclDir);
			Files.write(setupFile, (ADVANCE_ASSETS_LINE + DEFAULT_NEWLINE).getBytes(StandardCharsets.UTF_8));
			return true;
		}
		if (!Files.isRegularFile(setupFile)) {
			throw new IOException("Setup.ini is not a regular file: " + setupFile);
		}

		byte[] bytes = Files.readAllBytes(setupFile);
		boolean hasBom = hasUtf8Bom(bytes);
		int offset = hasBom ? 3 : 0;
		String text = new String(bytes, offset, bytes.length - offset, StandardCharsets.UTF_8);

		StringBuilder updated = new StringBuilder(text.length() + 32);
		boolean found = false;
		boolean changed = false;

		int i = 0;
		while (i < text.length()) {
			int lineStart = i;
			while (i < text.length() && text.charAt(i) != '\r' && text.charAt(i) != '\n') {
				i++;
			}
			String line = text.substring(lineStart, i);

			String newline;
			if (i >= text.length()) {
				newline = "";
			} else if (text.charAt(i) == '\r') {
				if (i + 1 < text.length() && text.charAt(i + 1) == '\n') {
					newline = "\r\n";
					i += 2;
				} else {
					newline = "\r";
					i++;
				}
			} else {
				newline = "\n";
				i++;
			}

			if (isAdvanceAssetsLine(line)) {
				found = true;
				if (!ADVANCE_ASSETS_LINE.equals(line)) {
					changed = true;
				}
				updated.append(ADVANCE_ASSETS_LINE).append(newline);
			} else {
				updated.append(line).append(newline);
			}
		}

		if (!found) {
			String newline = detectNewline(text);
			if (text.isEmpty()) {
				updated.append(ADVANCE_ASSETS_LINE).append(newline);
			} else {
				if (!endsWithLineBreak(text)) {
					updated.append(newline);
				}
				updated.append(ADVANCE_ASSETS_LINE).append(newline);
			}
			changed = true;
		}

		if (!changed) {
			return false;
		}

		byte[] content = updated.toString().getBytes(StandardCharsets.UTF_8);
		if (hasBom) {
			byte[] withBom = new byte[content.length + 3];
			withBom[0] = (byte) 0xEF;
			withBom[1] = (byte) 0xBB;
			withBom[2] = (byte) 0xBF;
			System.arraycopy(content, 0, withBom, 3, content.length);
			content = withBom;
		}
		Files.write(setupFile, content);
		return true;
	}

	/**
	 * 判断一行是否为 VersionAdvanceAssetsV2 配置行
	 * @param line 不含换行符的一行文本
	 * @return 冒号前的键名匹配时返回 true, 否则返回 false
	 */
	private static boolean isAdvanceAssetsLine(String line) {
		int colon = line.indexOf(':');
		if (colon < 0) {
			return false;
		}
		return ADVANCE_ASSETS_KEY.equals(line.substring(0, colon).trim());
	}

	/**
	 * 判断字节内容是否以 UTF-8 BOM 开头
	 * @param bytes 文件原始字节
	 * @return 以 EF BB BF 开头时返回 true, 否则返回 false
	 */
	private static boolean hasUtf8Bom(byte[] bytes) {
		return bytes.length >= 3
				&& (bytes[0] & 0xFF) == 0xEF
				&& (bytes[1] & 0xFF) == 0xBB
				&& (bytes[2] & 0xFF) == 0xBF;
	}

	/**
	 * 取得文本使用的第一个换行符, 不存在时使用 PCL 默认的 CRLF
	 * @param text 文件文本
	 * @return 检测到的换行符, 或默认的 CRLF
	 */
	private static String detectNewline(String text) {
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c == '\r') {
				if (i + 1 < text.length() && text.charAt(i + 1) == '\n') {
					return "\r\n";
				}
				return "\r";
			}
			if (c == '\n') {
				return "\n";
			}
		}
		return DEFAULT_NEWLINE;
	}

	/**
	 * 判断文本是否以换行符结尾
	 * @param text 非空文件文本
	 * @return 最后一个字符是 CR 或 LF 时返回 true, 否则返回 false
	 */
	private static boolean endsWithLineBreak(String text) {
		char last = text.charAt(text.length() - 1);
		return last == '\r' || last == '\n';
	}
}
