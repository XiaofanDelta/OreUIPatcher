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

		put(LangTypes.EN, "error.invalid_lang",
				"Unsupported language: %s (valid values: en, en_us, en-us, English, zh, zh_cn, zh-cn, cn, Chinese, 中, 中文, 简体中文, 汉语)");
		put(LangTypes.ZH_CN, "error.invalid_lang",
				"不支持的语言: %s (可用值: en, en_us, en-us, English, zh, zh_cn, zh-cn, cn, Chinese, 中, 中文, 简体中文, 汉语)");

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

		put(LangTypes.EN, "error.patch_entries_null", "Patch entries must not be null");
		put(LangTypes.ZH_CN, "error.patch_entries_null", "补丁条目不能为空 (null)");
		put(LangTypes.EN, "error.patched_jar_invalid", "Patched JAR failed Alpha validation: %s");
		put(LangTypes.ZH_CN, "error.patched_jar_invalid", "修补后的 JAR 未通过 Alpha 校验: %s");
		put(LangTypes.EN, "error.jar_file_null", "JAR file path must not be null");
		put(LangTypes.ZH_CN, "error.jar_file_null", "JAR 文件路径不能为空 (null)");
		put(LangTypes.EN, "error.patch_data_null", "Patch entry data must not be null: %s");
		put(LangTypes.ZH_CN, "error.patch_data_null", "补丁条目内容不能为空 (null): %s");
		put(LangTypes.EN, "error.patch_entry_protected", "Protected JAR entry cannot be patched: %s");
		put(LangTypes.ZH_CN, "error.patch_entry_protected", "受保护的 JAR 条目不允许修补: %s");
		put(LangTypes.EN, "error.patch_entry_duplicate", "Duplicate patch entry: %s");
		put(LangTypes.ZH_CN, "error.patch_entry_duplicate", "补丁条目重复: %s");
		put(LangTypes.EN, "error.patch_entry_name_null", "Patch entry name must not be null");
		put(LangTypes.ZH_CN, "error.patch_entry_name_null", "补丁条目名不能为空 (null)");
		put(LangTypes.EN, "error.patch_entry_name_invalid", "Invalid patch entry name: %s");
		put(LangTypes.ZH_CN, "error.patch_entry_name_invalid", "补丁条目名不合法: %s");
		put(LangTypes.EN, "error.backup_copy_invalid", "Backup copy failed Alpha validation: %s");
		put(LangTypes.ZH_CN, "error.backup_copy_invalid", "备份副本未通过 Alpha 校验: %s");
		put(LangTypes.EN, "error.backup_not_regular", "Backup path exists but is not a regular file: %s");
		put(LangTypes.ZH_CN, "error.backup_not_regular", "备份路径已存在但不是普通文件: %s");
		put(LangTypes.EN, "error.backup_invalid_existing", "Existing backup is not a valid Minecraft Alpha JAR: %s");
		put(LangTypes.ZH_CN, "error.backup_invalid_existing", "已有备份不是合法的 Minecraft Alpha JAR: %s");
		put(LangTypes.EN, "error.replace_failed_restore_failed",
				"Failed to replace JAR and failed to restore previous contents. Backup is available at %s");
		put(LangTypes.ZH_CN, "error.replace_failed_restore_failed",
				"替换 JAR 失败，且恢复原内容也失败。可从备份恢复: %s");
		put(LangTypes.EN, "error.replace_failed_restored",
				"Failed to replace JAR; previous contents were restored. Backup is available at %s");
		put(LangTypes.ZH_CN, "error.replace_failed_restored",
				"替换 JAR 失败，已恢复原内容。备份位于: %s");
		put(LangTypes.EN, "error.tmpdir_unavailable", "java.io.tmpdir is not available");
		put(LangTypes.ZH_CN, "error.tmpdir_unavailable", "系统临时目录 java.io.tmpdir 不可用");
		put(LangTypes.EN, "error.sha256_unavailable", "SHA-256 is not available");
		put(LangTypes.ZH_CN, "error.sha256_unavailable", "SHA-256 算法不可用");

		put(LangTypes.EN, "error.directory_null", "Directory must not be null");
		put(LangTypes.ZH_CN, "error.directory_null", "文件夹路径不能为空 (null)");
		put(LangTypes.EN, "error.patch_dir_not_found", "Patch directory not found: %s");
		put(LangTypes.ZH_CN, "error.patch_dir_not_found", "材质文件夹未找到: %s");
		put(LangTypes.EN, "error.patch_path_not_dir", "Patch path is not a directory: %s");
		put(LangTypes.ZH_CN, "error.patch_path_not_dir", "材质路径不是文件夹: %s");
		put(LangTypes.EN, "error.patch_path_duplicate", "Duplicate patch entry path: %s");
		put(LangTypes.ZH_CN, "error.patch_path_duplicate", "补丁条目路径重复: %s");
		put(LangTypes.EN, "error.patch_folder_too_large", "Patch folder is too large: %s");
		put(LangTypes.ZH_CN, "error.patch_folder_too_large", "材质文件夹总大小超过上限: %s");
		put(LangTypes.EN, "error.patch_file_too_large", "Patch file is too large: %s");
		put(LangTypes.ZH_CN, "error.patch_file_too_large", "材质文件大小超过上限: %s");

		put(LangTypes.EN, "error.setup_not_regular", "Setup.ini is not a regular file: %s");
		put(LangTypes.ZH_CN, "error.setup_not_regular", "Setup.ini 不是普通文件: %s");
		put(LangTypes.EN, "error.setup_invalid_utf8", "Setup.ini is not valid UTF-8: %s");
		put(LangTypes.ZH_CN, "error.setup_invalid_utf8", "Setup.ini 不是合法的 UTF-8 编码: %s");
		put(LangTypes.EN, "error.setup_contains_nul",
				"Setup.ini contains NUL characters and is not supported UTF-8 text: %s");
		put(LangTypes.ZH_CN, "error.setup_contains_nul",
				"Setup.ini 包含 NUL 字符，不是受支持的 UTF-8 文本: %s");

		put(LangTypes.EN, "error.input_null", "Input must not be null");
		put(LangTypes.ZH_CN, "error.input_null", "输入路径不能为空 (null)");
		put(LangTypes.EN, "error.input_not_found", "Input path not found: %s");
		put(LangTypes.ZH_CN, "error.input_not_found", "输入路径未找到: %s");
		put(LangTypes.EN, "error.invalid_alpha_jar", "Not a valid Minecraft Alpha JAR: %s");
		put(LangTypes.ZH_CN, "error.invalid_alpha_jar", "不是合法的 Minecraft Alpha JAR: %s");
		put(LangTypes.EN, "error.invalid_alpha_version_parent",
				"JAR parent is not a valid Minecraft Alpha version directory: %s");
		put(LangTypes.ZH_CN, "error.invalid_alpha_version_parent",
				"JAR 的上级目录不是合法的 Minecraft Alpha 版本目录: %s");
		put(LangTypes.EN, "error.invalid_alpha_version", "Not a valid Minecraft Alpha version directory: %s");
		put(LangTypes.ZH_CN, "error.invalid_alpha_version", "不是合法的 Minecraft Alpha 版本目录: %s");
		put(LangTypes.EN, "error.alpha_jar_missing_in_version",
				"Cannot find the Alpha JAR in version directory: %s");
		put(LangTypes.ZH_CN, "error.alpha_jar_missing_in_version",
				"版本目录中找不到 Alpha JAR: %s");
		put(LangTypes.EN, "error.input_not_jar_or_dir", "Input is neither a JAR file nor a version directory: %s");
		put(LangTypes.ZH_CN, "error.input_not_jar_or_dir", "输入既不是 JAR 文件也不是版本目录: %s");

		put(LangTypes.EN, "error.version_json_invalid_utf8", "Version JSON is not valid UTF-8: %s");
		put(LangTypes.ZH_CN, "error.version_json_invalid_utf8", "版本 JSON 不是合法的 UTF-8 编码: %s");
		put(LangTypes.EN, "error.version_json_contains_nul", "Version JSON contains NUL characters: %s");
		put(LangTypes.ZH_CN, "error.version_json_contains_nul", "版本 JSON 包含 NUL 字符: %s");

		put(LangTypes.EN, "error.json_syntax", "%s at position %d");
		put(LangTypes.ZH_CN, "error.json_syntax", "%s（位置 %d）");
		put(LangTypes.EN, "error.json_trailing_content", "Unexpected trailing content");
		put(LangTypes.ZH_CN, "error.json_trailing_content", "JSON 末尾存在多余内容");
		put(LangTypes.EN, "error.json_too_deep", "JSON nesting is too deep");
		put(LangTypes.ZH_CN, "error.json_too_deep", "JSON 嵌套层级过深");
		put(LangTypes.EN, "error.json_unexpected_end", "Unexpected end of JSON");
		put(LangTypes.ZH_CN, "error.json_unexpected_end", "JSON 意外结束");
		put(LangTypes.EN, "error.json_unexpected_char", "Unexpected character '%s'");
		put(LangTypes.ZH_CN, "error.json_unexpected_char", "意外的字符 '%s'");
		put(LangTypes.EN, "error.json_expected_key", "Expected object key");
		put(LangTypes.ZH_CN, "error.json_expected_key", "此处应为对象的键");
		put(LangTypes.EN, "error.json_duplicate_key", "Duplicate object key: %s");
		put(LangTypes.ZH_CN, "error.json_duplicate_key", "对象键重复: %s");
		put(LangTypes.EN, "error.json_unterminated_object", "Unterminated object");
		put(LangTypes.ZH_CN, "error.json_unterminated_object", "对象未闭合");
		put(LangTypes.EN, "error.json_unexpected_separator", "Expected ',' or '%s'");
		put(LangTypes.ZH_CN, "error.json_unexpected_separator", "此处应为 ',' 或 '%s'");
		put(LangTypes.EN, "error.json_unterminated_array", "Unterminated array");
		put(LangTypes.ZH_CN, "error.json_unterminated_array", "数组未闭合");
		put(LangTypes.EN, "error.json_expected_string", "Expected string");
		put(LangTypes.ZH_CN, "error.json_expected_string", "此处应为字符串");
		put(LangTypes.EN, "error.json_unterminated_escape", "Unterminated escape sequence");
		put(LangTypes.ZH_CN, "error.json_unterminated_escape", "转义序列未完成");
		put(LangTypes.EN, "error.json_incomplete_unicode_escape", "Incomplete unicode escape");
		put(LangTypes.ZH_CN, "error.json_incomplete_unicode_escape", "Unicode 转义不完整");
		put(LangTypes.EN, "error.json_invalid_unicode_escape", "Invalid unicode escape");
		put(LangTypes.ZH_CN, "error.json_invalid_unicode_escape", "Unicode 转义不合法");
		put(LangTypes.EN, "error.json_invalid_escape", "Invalid escape character");
		put(LangTypes.ZH_CN, "error.json_invalid_escape", "转义字符不合法");
		put(LangTypes.EN, "error.json_control_char", "Unescaped control character in string");
		put(LangTypes.ZH_CN, "error.json_control_char", "字符串中包含未转义的控制字符");
		put(LangTypes.EN, "error.json_unterminated_string", "Unterminated string");
		put(LangTypes.ZH_CN, "error.json_unterminated_string", "字符串未闭合");
		put(LangTypes.EN, "error.json_invalid_number", "Invalid number");
		put(LangTypes.ZH_CN, "error.json_invalid_number", "数字格式不合法");
		put(LangTypes.EN, "error.json_invalid_literal", "Invalid literal");
		put(LangTypes.ZH_CN, "error.json_invalid_literal", "字面量不合法");
		put(LangTypes.EN, "error.json_expected_char", "Expected '%s'");
		put(LangTypes.ZH_CN, "error.json_expected_char", "此处应为 '%s'");
	}

	private LangEntries() {
	}

	// 初始化辅助
	private static void put(LangTypes lang, String key, String value) {
		LANG.computeIfAbsent(lang,
				(k) -> new HashMap<>()).put(key, value);
	}
}
