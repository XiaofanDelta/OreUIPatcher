package delta.xiaofan.oreuipatcher.utils.check;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.DebugLogger;

/**
 * Minecraft Alpha 版本目录检查器, 校验版本 JSON 与对应的 Alpha JAR
 */
public final class AlphaVersionChecker {
	private AlphaVersionChecker() {
	}

	/**
	 * 判断输入的路径是否是合法的 Minecraft Alpha 版本目录
	 * @param versionDir 待检查的版本目录
	 * @return 目录内存在 id 与目录名一致、type 为 old_alpha 的合法版本 JSON 和合法的 Alpha JAR 时返回 true, 否则返回 false
	 */
	public static boolean isValid(Path versionDir) {
		return validateAndGetJar(versionDir) != null;
	}

	/**
	 * 校验版本目录, 成功时返回选中的 JAR 路径
	 * @param versionDir 待检查的版本目录
	 * @return 校验通过时返回目录内选中的 JAR 路径, 否则返回 null
	 */
	static Path validateAndGetJar(Path versionDir) {
		if (versionDir == null) {
			return null;
		}

		DebugLogger.log("log.ver.start", versionDir.toString());
		try {
			if (!Files.isDirectory(versionDir)) {
				DebugLogger.log("log.ver.not_directory", versionDir.toString());
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}

			Path dirName = versionDir.getFileName();
			if (dirName == null) {
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}
			String versionName = dirName.toString();

			Path jsonFile = versionDir.resolve(versionName + ".json");
			if (!Files.isRegularFile(jsonFile)) {
				DebugLogger.log("log.ver.json_missing", jsonFile.toString());
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}

			String json;
			try {
				json = readJson(jsonFile);
			} catch (IOException e) {
				DebugLogger.log("log.ver.json_invalid", jsonFile.toString(), String.valueOf(e.getMessage()));
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}
			Object parsed;
			try {
				parsed = new JsonParser(json).parseDocument();
			} catch (IllegalArgumentException e) {
				DebugLogger.log("log.ver.json_invalid", jsonFile.toString(), String.valueOf(e.getMessage()));
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}
			if (!(parsed instanceof Map)) {
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}
			@SuppressWarnings("unchecked")
			Map<String, Object> root = (Map<String, Object>) parsed;
			if (!"old_alpha".equals(root.get("type")) || !versionName.equals(root.get("id"))) {
				DebugLogger.log("log.ver.metadata_mismatch", String.valueOf(root.get("type")),
						String.valueOf(root.get("id")));
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}
			DebugLogger.log("log.ver.metadata_ok", versionName);

			Path jar = findJar(versionDir, versionName);
			if (jar == null) {
				DebugLogger.log("log.ver.jar_missing", versionDir.toString());
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}
			DebugLogger.log("log.ver.jar_path", jar.toString());
			if (!AlphaJarChecker.isValid(jar)) {
				DebugLogger.log("log.ver.invalid", versionDir.toString());
				return null;
			}
			DebugLogger.log("log.ver.valid", versionDir.toString());
			return jar;
		} catch (IOException | SecurityException e) {
			DebugLogger.log("log.ver.invalid", versionDir.toString());
			return null;
		}
	}

	/**
	 * 严格按 UTF-8 读取版本 JSON 文本并去掉可能存在的 UTF-8 BOM
	 * @param jsonFile 版本 JSON 文件
	 * @return JSON 文本
	 * @throws IOException 读取失败或内容不是合法 UTF-8 时抛出
	 */
	private static String readJson(Path jsonFile) throws IOException {
		byte[] bytes = Files.readAllBytes(jsonFile);
		CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
				.onMalformedInput(CodingErrorAction.REPORT)
				.onUnmappableCharacter(CodingErrorAction.REPORT);
		String json;
		try {
			json = decoder.decode(ByteBuffer.wrap(bytes)).toString();
		} catch (CharacterCodingException e) {
			throw new IOException(LangManager.format("error.version_json_invalid_utf8", jsonFile.toString()), e);
		}
		if (!json.isEmpty() && json.charAt(0) == '\uFEFF') {
			json = json.substring(1);
		}
		if (json.indexOf('\0') >= 0) {
			throw new IOException(LangManager.format("error.version_json_contains_nul", jsonFile.toString()));
		}
		return json;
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

	/**
	 * 零依赖的严格 JSON 解析器, 只接受单个完整 JSON 值并拒绝重复键与尾随内容
	 */
	private static final class JsonParser {
		private static final int MAX_DEPTH = 128;

		private final String text;
		private int pos;

		private JsonParser(String text) {
			this.text = text;
		}

		/**
		 * 解析整个文档
		 * @return 解析得到的 JSON 值
		 * @throws IllegalArgumentException JSON 语法错误时抛出
		 */
		private Object parseDocument() {
			skipWhitespace();
			Object value = parseValue(0);
			skipWhitespace();
			if (pos != text.length()) {
				throw error(LangManager.get("error.json_trailing_content"));
			}
			return value;
		}

		/**
		 * 解析任意 JSON 值
		 * @param depth 当前嵌套深度
		 * @return Map、List、String、Boolean、数字文本或 null
		 * @throws IllegalArgumentException JSON 语法错误时抛出
		 */
		private Object parseValue(int depth) {
			if (depth > MAX_DEPTH) {
				throw error(LangManager.get("error.json_too_deep"));
			}
			skipWhitespace();
			if (pos >= text.length()) {
				throw error(LangManager.get("error.json_unexpected_end"));
			}

			char c = text.charAt(pos);
			switch (c) {
				case '{':
					return parseObject(depth);
				case '[':
					return parseArray(depth);
				case '"':
					return parseString();
				case 't':
					return parseLiteral("true", Boolean.TRUE);
				case 'f':
					return parseLiteral("false", Boolean.FALSE);
				case 'n':
					return parseLiteral("null", null);
				default:
					if (c == '-' || (c >= '0' && c <= '9')) {
						return parseNumber();
					}
					throw error(LangManager.format("error.json_unexpected_char", String.valueOf(c)));
			}
		}

		/**
		 * 解析 JSON 对象并拒绝重复键
		 * @param depth 当前嵌套深度
		 * @return 保留字段顺序的对象映射
		 * @throws IllegalArgumentException JSON 语法错误时抛出
		 */
		private Map<String, Object> parseObject(int depth) {
			pos++;
			Map<String, Object> map = new LinkedHashMap<>();
			skipWhitespace();
			if (pos < text.length() && text.charAt(pos) == '}') {
				pos++;
				return map;
			}

			while (true) {
				skipWhitespace();
				if (pos >= text.length() || text.charAt(pos) != '"') {
					throw error(LangManager.get("error.json_expected_key"));
				}
				String key = parseString();
				skipWhitespace();
				expect(':');
				Object value = parseValue(depth + 1);
				if (map.containsKey(key)) {
					throw error(LangManager.format("error.json_duplicate_key", key));
				}
				map.put(key, value);
				skipWhitespace();
				if (pos >= text.length()) {
					throw error(LangManager.get("error.json_unterminated_object"));
				}
				char c = text.charAt(pos++);
				if (c == '}') {
					return map;
				}
				if (c != ',') {
					throw error(LangManager.format("error.json_unexpected_separator", "}"));
				}
			}
		}

		/**
		 * 解析 JSON 数组
		 * @param depth 当前嵌套深度
		 * @return 数组元素列表
		 * @throws IllegalArgumentException JSON 语法错误时抛出
		 */
		private List<Object> parseArray(int depth) {
			pos++;
			List<Object> list = new ArrayList<>();
			skipWhitespace();
			if (pos < text.length() && text.charAt(pos) == ']') {
				pos++;
				return list;
			}

			while (true) {
				list.add(parseValue(depth + 1));
				skipWhitespace();
				if (pos >= text.length()) {
					throw error(LangManager.get("error.json_unterminated_array"));
				}
				char c = text.charAt(pos++);
				if (c == ']') {
					return list;
				}
				if (c != ',') {
					throw error(LangManager.format("error.json_unexpected_separator", "]"));
				}
			}
		}

		/**
		 * 解析 JSON 字符串并处理转义与 Unicode 代理对字符
		 * @return 解码后的字符串
		 * @throws IllegalArgumentException JSON 语法错误时抛出
		 */
		private String parseString() {
			if (pos >= text.length() || text.charAt(pos) != '"') {
				throw error(LangManager.get("error.json_expected_string"));
			}
			pos++;
			StringBuilder out = new StringBuilder();
			while (pos < text.length()) {
				char c = text.charAt(pos++);
				if (c == '"') {
					return out.toString();
				}
				if (c == '\\') {
					if (pos >= text.length()) {
						throw error(LangManager.get("error.json_unterminated_escape"));
					}
					char escape = text.charAt(pos++);
					switch (escape) {
						case '"':
						case '\\':
						case '/':
							out.append(escape);
							break;
						case 'b':
							out.append('\b');
							break;
						case 'f':
							out.append('\f');
							break;
						case 'n':
							out.append('\n');
							break;
						case 'r':
							out.append('\r');
							break;
						case 't':
							out.append('\t');
							break;
						case 'u':
							if (pos + 4 > text.length()) {
								throw error(LangManager.get("error.json_incomplete_unicode_escape"));
							}
							int code = 0;
							for (int i = 0; i < 4; i++) {
								int digit = hexValue(text.charAt(pos++));
								if (digit < 0) {
									throw error(LangManager.get("error.json_invalid_unicode_escape"));
								}
								code = (code << 4) | digit;
							}
							out.append((char) code);
							break;
						default:
							throw error(LangManager.get("error.json_invalid_escape"));
					}
				} else if (c < 0x20) {
					throw error(LangManager.get("error.json_control_char"));
				} else {
					out.append(c);
				}
			}
			throw error(LangManager.get("error.json_unterminated_string"));
		}

		/**
		 * 按 JSON 数字语法校验一个数字
		 * @return 原始数字文本
		 * @throws IllegalArgumentException JSON 语法错误时抛出
		 */
		private String parseNumber() {
			int start = pos;
			if (text.charAt(pos) == '-') {
				pos++;
			}
			if (pos >= text.length()) {
				throw error(LangManager.get("error.json_invalid_number"));
			}
			if (text.charAt(pos) == '0') {
				pos++;
			} else if (text.charAt(pos) >= '1' && text.charAt(pos) <= '9') {
				while (pos < text.length() && isDigit(text.charAt(pos))) {
					pos++;
				}
			} else {
				throw error(LangManager.get("error.json_invalid_number"));
			}

			if (pos < text.length() && text.charAt(pos) == '.') {
				pos++;
				requireDigits();
			}
			if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
				pos++;
				if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) {
					pos++;
				}
				requireDigits();
			}
			return text.substring(start, pos);
		}

		/**
		 * 至少读取一位数字
		 * @throws IllegalArgumentException 没有数字时抛出
		 */
		private void requireDigits() {
			if (pos >= text.length() || !isDigit(text.charAt(pos))) {
				throw error(LangManager.get("error.json_invalid_number"));
			}
			while (pos < text.length() && isDigit(text.charAt(pos))) {
				pos++;
			}
		}

		/**
		 * 解析 true、false 或 null 字面量
		 * @param literal 字面量文本
		 * @param value 对应值
		 * @return 对应值
		 * @throws IllegalArgumentException 字面量不匹配时抛出
		 */
		private Object parseLiteral(String literal, Object value) {
			if (!text.startsWith(literal, pos)) {
				throw error(LangManager.get("error.json_invalid_literal"));
			}
			pos += literal.length();
			return value;
		}

		/**
		 * 跳过 JSON 允许的空白字符
		 */
		private void skipWhitespace() {
			while (pos < text.length()) {
				char c = text.charAt(pos);
				if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
					pos++;
				} else {
					break;
				}
			}
		}

		/**
		 * 断言当前位置为指定字符并前进
		 * @param expected 期望字符
		 * @throws IllegalArgumentException 字符不匹配时抛出
		 */
		private void expect(char expected) {
			if (pos >= text.length() || text.charAt(pos) != expected) {
				throw error(LangManager.format("error.json_expected_char", String.valueOf(expected)));
			}
			pos++;
		}

		/**
		 * 判断字符是否为十进制数字
		 * @param c 待判断字符
		 * @return 是 0 到 9 时返回 true, 否则返回 false
		 */
		private static boolean isDigit(char c) {
			return c >= '0' && c <= '9';
		}

		/**
		 * 取得单个十六进制字符的值
		 * @param c 十六进制字符
		 * @return 0 到 15, 非法字符返回 -1
		 */
		private static int hexValue(char c) {
			if (c >= '0' && c <= '9') {
				return c - '0';
			}
			if (c >= 'a' && c <= 'f') {
				return c - 'a' + 10;
			}
			if (c >= 'A' && c <= 'F') {
				return c - 'A' + 10;
			}
			return -1;
		}

		/**
		 * 构造带字符位置的语法错误
		 * @param message 错误描述
		 * @return JSON 语法异常
		 */
		private IllegalArgumentException error(String message) {
			return new IllegalArgumentException(LangManager.format("error.json_syntax", message, pos));
		}
	}
}
