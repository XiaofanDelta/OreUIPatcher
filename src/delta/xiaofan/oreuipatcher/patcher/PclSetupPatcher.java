package delta.xiaofan.oreuipatcher.patcher;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.DebugLogger;
import delta.xiaofan.oreuipatcher.utils.check.AlphaChecker;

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
	 * @param target 目标 JAR 文件或 Minecraft Alpha 版本目录
	 * @return 创建或修改了 Setup.ini 时返回 true, 无需修改时返回 false
	 * @throws IOException 目标不是合法的 Minecraft Alpha JAR 或版本目录或读写 Setup.ini 失败时抛出
	 */
	public static boolean patch(Path target) throws IOException {
		DebugLogger.log("log.pcl.start", String.valueOf(target));
		Path versionDir = AlphaChecker.check(target).getVersionPath();
		DebugLogger.log("log.pcl.version_dir", versionDir.toString());

		Path pclDir = versionDir.resolve(PCL_DIR_NAME);
		Path setupFile = pclDir.resolve(SETUP_FILE_NAME);
		DebugLogger.log("log.pcl.setup_path", setupFile.toString());

		if (!Files.exists(setupFile)) {
			DebugLogger.log("log.pcl.creating_new");
			Files.createDirectories(pclDir);
			writeAtomically(setupFile,
					(ADVANCE_ASSETS_LINE + DEFAULT_NEWLINE).getBytes(StandardCharsets.UTF_8));
			DebugLogger.log("log.pcl.success", setupFile.toString(), true);
			return true;
		}
		if (!Files.isRegularFile(setupFile)) {
			throw new IOException(LangManager.format("error.setup_not_regular", setupFile.toString()));
		}

		byte[] bytes = Files.readAllBytes(setupFile);
		DebugLogger.log("log.pcl.reading", bytes.length);
		boolean hasBom = hasUtf8Bom(bytes);
		int offset = hasBom ? 3 : 0;
		String text = decodeUtf8Strictly(bytes, offset, setupFile);
		DebugLogger.log("log.pcl.decoded", hasBom);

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
			DebugLogger.log("log.pcl.already_true");
			DebugLogger.log("log.pcl.unchanged", setupFile.toString());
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
		DebugLogger.log("log.pcl.prepared", content.length);
		writeAtomically(setupFile, content);
		DebugLogger.log("log.pcl.success", setupFile.toString(), true);
		return true;
	}

	/**
	 * 严格按 UTF-8 解码已有 Setup.ini 内容并拒绝 NUL 字符
	 * @param bytes 文件原始字节
	 * @param offset 解码起始偏移, 用于跳过 UTF-8 BOM
	 * @param setupFile Setup.ini 路径, 用于错误信息
	 * @return 解码后的文本
	 * @throws IOException 字节不是合法 UTF-8 或包含 NUL 字符时抛出
	 */
	private static String decodeUtf8Strictly(byte[] bytes, int offset, Path setupFile) throws IOException {
		CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
				.onMalformedInput(CodingErrorAction.REPORT)
				.onUnmappableCharacter(CodingErrorAction.REPORT);
		String text;
		try {
			text = decoder.decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset)).toString();
		} catch (CharacterCodingException e) {
			throw new IOException(LangManager.format("error.setup_invalid_utf8", setupFile.toString()), e);
		}
		if (text.indexOf('\0') >= 0) {
			throw new IOException(LangManager.format("error.setup_contains_nul", setupFile.toString()));
		}
		return text;
	}

	/**
	 * 在目标同目录写入临时文件, 刷盘后原子替换目标, 避免原地截断损坏配置
	 * @param target 目标文件
	 * @param content 新内容
	 * @throws IOException 写入或替换失败时抛出
	 */
	private static void writeAtomically(Path target, byte[] content) throws IOException {
		Path tempFile = Files.createTempFile(target.getParent(), target.getFileName().toString() + ".", ".tmp");
		DebugLogger.log("log.pcl.atomic_temp", tempFile.toString());
		try {
			Files.write(tempFile, content, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
			try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.WRITE)) {
				channel.force(true);
			}
			try {
				Files.move(tempFile, target,
						StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
				DebugLogger.log("log.pcl.atomic_published", target.toString());
			} catch (AtomicMoveNotSupportedException e) {
				DebugLogger.log("log.pcl.atomic_fallback");
				Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING);
				DebugLogger.log("log.pcl.atomic_published", target.toString());
			}
		} finally {
			try {
				Files.deleteIfExists(tempFile);
			} catch (IOException ignored) {
				// 清理临时文件失败不覆盖原始异常
			}
		}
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
