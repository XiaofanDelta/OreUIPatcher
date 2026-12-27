package delta.xiaofan.oreuipatcher.patcher;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import delta.xiaofan.oreuipatcher.lang.LangManager;
import delta.xiaofan.oreuipatcher.utils.DebugLogger;

/**
 * 补丁资源来源, 目前支持从外部材质文件夹递归加载允许的资源文件
 */
public final class PatchSource {
	private static final Set<String> ALLOWED_EXTENSIONS = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
			"png", "jpg", "jpeg", "gif", "bmp", "tga", "webp",
			"txt", "json", "mcmeta", "lang", "properties",
			"fnt", "ttf", "otf", "woff", "woff2",
			"ogg", "wav")));
	private static final Set<String> IGNORED_NAMES = new HashSet<>(Arrays.asList("thumbs.db", "desktop.ini"));
	private static final int BUFFER_SIZE = 8192;
	private static final int MAX_FILE_SIZE = 16 * 1024 * 1024;
	private static final long MAX_TOTAL_SIZE = 64L * 1024 * 1024;

	private final Path directory;
	private final Map<String, byte[]> entries;

	private PatchSource(Path directory, Map<String, byte[]> entries) {
		this.directory = directory;
		this.entries = Collections.unmodifiableMap(entries);
	}

	/**
	 * 从外部材质文件夹加载补丁条目, 子文件夹中的文件也会被递归加载
	 * <p>
	 * 只加载常见图片、文本、字体、音频资源; 隐藏文件/目录、系统文件、备份/临时文件、符号链接及其他扩展名会被忽略. 顶层 txt/json/mcmeta 视为元数据也会被忽略.
	 * 单文件上限 16 MB, 总大小上限 64 MB; 条目键为相对于该文件夹的正斜杠路径, 按路径排序; 没有允许的文件时返回空条目表
	 * @param directory 材质文件夹
	 * @return 补丁资源来源
	 * @throws IOException 文件夹不存在、不是目录、读取失败或资源超过大小上限时抛出
	 */
	public static PatchSource loadDirectory(Path directory) throws IOException {
		if (directory == null) {
			throw new IllegalArgumentException(LangManager.get("error.directory_null"));
		}

		Path root = directory.toAbsolutePath().normalize();
		DebugLogger.log("log.source.start", root.toString());
		if (!Files.exists(root)) {
			DebugLogger.log("log.source.missing", root.toString());
			throw new IOException(LangManager.format("error.patch_dir_not_found", root.toString()));
		}
		if (!Files.isDirectory(root)) {
			DebugLogger.log("log.source.not_directory", root.toString());
			throw new IOException(LangManager.format("error.patch_path_not_dir", root.toString()));
		}

		List<Path> files;
		try (Stream<Path> paths = Files.walk(root)) {
			files = paths.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))
					.sorted(Comparator.comparing(path -> root.relativize(path).toString()))
					.collect(Collectors.toList());
		} catch (UncheckedIOException e) {
			throw e.getCause();
		}
		DebugLogger.log("log.source.scan_summary", files.size());

		Map<String, byte[]> entries = new LinkedHashMap<>();
		long totalSize = 0;
		for (Path file : files) {
			String name = root.relativize(file).toString().replace('\\', '/');
			if (!isAllowedEntry(name)) {
				DebugLogger.log("log.source.skipped_file", name);
				continue;
			}
			if (entries.containsKey(name)) {
				DebugLogger.log("log.source.duplicate", name);
				throw new IOException(LangManager.format("error.patch_path_duplicate", name));
			}
			byte[] data = readFileLimited(file, name);
			totalSize += data.length;
			if (totalSize > MAX_TOTAL_SIZE) {
				DebugLogger.log("log.source.folder_too_large", root.toString());
				throw new IOException(LangManager.format("error.patch_folder_too_large", root.toString()));
			}
			entries.put(name, data);
			DebugLogger.log("log.source.loaded_file", name, data.length);
		}
		DebugLogger.log("log.source.ready", root.toString(), entries.size(), totalSize);
		return new PatchSource(root, entries);
	}

	/**
	 * 判断相对路径是否是允许加载的资源文件
	 * @param name 正斜杠分隔的相对路径
	 * @return 扩展名允许且不是隐藏/系统/备份/顶层元数据文件时返回 true, 否则返回 false
	 */
	private static boolean isAllowedEntry(String name) {
		String[] parts = name.split("/");
		for (String part : parts) {
			if (part.startsWith(".")) {
				return false;
			}
		}

		String fileName = parts[parts.length - 1].toLowerCase(Locale.ROOT);
		if (IGNORED_NAMES.contains(fileName)) {
			return false;
		}
		if (fileName.endsWith(".bak") || fileName.endsWith(".tmp") || fileName.endsWith("~") || fileName.startsWith("~$")) {
			return false;
		}

		int dot = fileName.lastIndexOf('.');
		if (dot <= 0) {
			return false;
		}
		String extension = fileName.substring(dot + 1);
		if (!ALLOWED_EXTENSIONS.contains(extension)) {
			return false;
		}
		if (parts.length == 1 && ("txt".equals(extension) || "json".equals(extension) || "mcmeta".equals(extension))) {
			return false;
		}
		return true;
	}

	/**
	 * 读取有大小上限的文件内容
	 * @param file 待读取的文件
	 * @param entryName 补丁条目名, 用于错误信息
	 * @return 文件字节
	 * @throws IOException 读取失败或文件超过单文件上限时抛出
	 */
	private static byte[] readFileLimited(Path file, String entryName) throws IOException {
		try (InputStream in = Files.newInputStream(file);
				ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			byte[] buffer = new byte[BUFFER_SIZE];
			int total = 0;
			int read;
			while ((read = in.read(buffer)) != -1) {
				total += read;
				if (total > MAX_FILE_SIZE) {
					DebugLogger.log("log.source.file_too_large", entryName);
					throw new IOException(LangManager.format("error.patch_file_too_large", entryName));
				}
				out.write(buffer, 0, read);
			}
			return out.toByteArray();
		}
	}

	/**
	 * 拿到材质文件夹路径
	 * @return 规范化后的绝对材质文件夹路径
	 */
	public Path getDirectory() {
		return directory;
	}

	/**
	 * 拿到加载的补丁条目
	 * @return 键为 JAR 内条目路径、值为文件字节的只读映射
	 */
	public Map<String, byte[]> getEntries() {
		return entries;
	}
}
