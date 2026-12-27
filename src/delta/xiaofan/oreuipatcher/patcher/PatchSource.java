package delta.xiaofan.oreuipatcher.patcher;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 补丁资源来源, 目前支持从外部材质文件夹递归加载资源
 */
public final class PatchSource {
	private final Path directory;
	private final Map<String, byte[]> entries;

	private PatchSource(Path directory, Map<String, byte[]> entries) {
		this.directory = directory;
		this.entries = Collections.unmodifiableMap(entries);
	}

	/**
	 * 从外部材质文件夹加载补丁条目, 子文件夹中的文件也会被递归加载
	 * <p>
	 * 条目键为相对于该文件夹的正斜杠路径, 按路径排序; 空文件夹返回空条目表
	 * @param directory 材质文件夹
	 * @return 补丁资源来源
	 * @throws IOException 文件夹不存在、不是目录或读取文件失败时抛出
	 */
	public static PatchSource loadDirectory(Path directory) throws IOException {
		if (directory == null) {
			throw new IllegalArgumentException("directory must not be null");
		}

		Path root = directory.toAbsolutePath().normalize();
		if (!Files.exists(root)) {
			throw new IOException("Patch directory not found: " + root);
		}
		if (!Files.isDirectory(root)) {
			throw new IOException("Patch path is not a directory: " + root);
		}

		List<Path> files;
		try (Stream<Path> paths = Files.walk(root)) {
			files = paths.filter(Files::isRegularFile)
					.sorted(Comparator.comparing(path -> root.relativize(path).toString()))
					.collect(Collectors.toList());
		} catch (UncheckedIOException e) {
			throw e.getCause();
		}

		Map<String, byte[]> entries = new LinkedHashMap<>();
		for (Path file : files) {
			String name = root.relativize(file).toString().replace('\\', '/');
			if (entries.containsKey(name)) {
				throw new IOException("Duplicate patch entry path: " + name);
			}
			entries.put(name, Files.readAllBytes(file));
		}
		return new PatchSource(root, entries);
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
