package delta.xiaofan.oreuipatcher.lang;

import java.util.HashMap;
import java.util.Map;

final class LangEntries {
	// {lang:{key:item}}, 如 {"en":{"app.title":"OreUI Patcher"}}
	static final Map<LangTypes, Map<String, String>> LANG = new HashMap<>();

	static {
		put(LangTypes.EN, "app.title", "OreUI Patcher");
		put(LangTypes.ZH_CN, "app.title", "OreUI 补丁器");

		put(LangTypes.EN, "prompt.path", "Enter/drag Minecraft jar file or game version path (Q to quit): ");
		put(LangTypes.ZH_CN, "prompt.path", "请输入/拖入 Minecraft jar 文件或游戏版本路径 (Q 退出): ");

		put(LangTypes.EN, "prompt.example", "Should give you some examples (Y/N)? ");
		put(LangTypes.ZH_CN, "prompt.example", "需要给你些例子吗 (是/否)? ");

		put(LangTypes.EN, "prompt.patch", "Enter/drag resource folder to inject (Q to quit): ");
		put(LangTypes.ZH_CN, "prompt.patch", "请输入/拖入要注入的材质文件夹路径 (Q 退出): ");

		put(LangTypes.EN, "prompt.lang", "Please specify language (English/中文): ");
		put(LangTypes.ZH_CN, "prompt.lang", "请手动指定语言 (English/中文): ");

		put(LangTypes.EN, "prompt.confirm", "Start patching? Backup (.bak) will be created (Y/N): ");
		put(LangTypes.ZH_CN, "prompt.confirm", "确认开始打补丁? 会自动生成 .bak 备份 (是/否): ");

		put(LangTypes.EN, "msg.cancel", "Cancelled.");
		put(LangTypes.ZH_CN, "msg.cancel", "已取消.");

		put(LangTypes.EN, "msg.done", "Done.");
		put(LangTypes.ZH_CN, "msg.done", "完成.");

		put(LangTypes.EN, "msg.target", "Target JAR: %s");
		put(LangTypes.ZH_CN, "msg.target", "目标 JAR: %s");

		put(LangTypes.EN, "msg.patch_source", "Resource folder: %s (%d files)");
		put(LangTypes.ZH_CN, "msg.patch_source", "材质文件夹: %s (共 %d 个文件)");

		put(LangTypes.EN, "error.invalid_input", "You can only input 1/Y/Yes/T/True or 0/N/No/F/False");
		put(LangTypes.ZH_CN, "error.invalid_input", "你只可以输入 1/Y/Yes/T/True/是/对 或 0/N/No/F/False/否/错");

		put(LangTypes.EN, "example.path",
				"Example: if version folder is D:/.minecraft/versions/alpha1.1.2_01,\n"
						+ "you can input D:/.minecraft/versions/alpha1.1.2_01 or D:/.minecraft/versions/alpha1.1.2_01/alpha1.1.2_01.jar");
		put(LangTypes.ZH_CN, "example.path",
				"例: 游戏版本文件夹为 D:/.minecraft/versions/alpha1.1.2_01,\n"
						+ "则可以输入 D:/.minecraft/versions/alpha1.1.2_01 或 D:/.minecraft/versions/alpha1.1.2_01/alpha1.1.2_01.jar");

		put(LangTypes.EN, "error.path", "Invalid path: %s");
		put(LangTypes.ZH_CN, "error.path", "路径不正确: %s");

		put(LangTypes.EN, "error.not_found", "File not found: %s");
		put(LangTypes.ZH_CN, "error.not_found", "文件未找到: %s");

		put(LangTypes.EN, "error.invalid_version", "Invalid version: %s");
		put(LangTypes.ZH_CN, "error.invalid_version", "版本不正确: %s");

		put(LangTypes.EN, "error.invalid_version_reason", "Invalid version: %s (%s)");
		put(LangTypes.ZH_CN, "error.invalid_version_reason", "版本不正确: %s (%s)");

		put(LangTypes.EN, "error.patch_dir", "Not a folder: %s");
		put(LangTypes.ZH_CN, "error.patch_dir", "不是文件夹: %s");

		put(LangTypes.EN, "error.patch_empty", "No files found in resource folder: %s");
		put(LangTypes.ZH_CN, "error.patch_empty", "材质文件夹中没有可用文件: %s");

		put(LangTypes.EN, "error.patch_source", "Cannot read resource folder %s: %s");
		put(LangTypes.ZH_CN, "error.patch_source", "无法读取材质文件夹 %s: %s");

		put(LangTypes.EN, "error.patch_failed", "Patching failed: %s");
		put(LangTypes.ZH_CN, "error.patch_failed", "打补丁失败: %s");

		put(LangTypes.EN, "error.pcl_failed_after_jar",
				"JAR patched successfully (backup: %s), but updating PCL/Setup.ini failed: %s");
		put(LangTypes.ZH_CN, "error.pcl_failed_after_jar",
				"JAR 已成功打补丁 (备份: %s)，但更新 PCL/Setup.ini 失败: %s");

		put(LangTypes.EN, "error.nothing_to_patch", "No injectable entries found. Nothing has been modified.");
		put(LangTypes.ZH_CN, "error.nothing_to_patch", "没有可注入的补丁条目，未修改任何文件。");

		put(LangTypes.EN, "error.input_read", "Failed to read input: %s");
		put(LangTypes.ZH_CN, "error.input_read", "读取输入失败: %s");
	}

	private LangEntries() {
	}

	// 初始化辅助
	private static void put(LangTypes lang, String key, String value) {
		LANG.computeIfAbsent(lang,
				(k) -> new HashMap<>()).put(key, value);
	}
}
