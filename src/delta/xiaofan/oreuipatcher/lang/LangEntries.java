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

		put(LangTypes.EN, "log.cli.parsed",
				"Parsed arguments: version=%s, skipLang=%s, language=%s, languagePrompt=%s, debugLog=%s");
		put(LangTypes.ZH_CN, "log.cli.parsed",
				"已解析参数: version=%s, skipLang=%s, language=%s, languagePrompt=%s, debugLog=%s");
		put(LangTypes.EN, "log.lang.system", "Synchronized language from system: %s");
		put(LangTypes.ZH_CN, "log.lang.system", "已按系统语言同步: %s");
		put(LangTypes.EN, "log.lang.explicit", "Applied explicit language: %s");
		put(LangTypes.ZH_CN, "log.lang.explicit", "已应用显式指定的语言: %s");
		put(LangTypes.EN, "log.lang.invalid", "Invalid language argument: %s");
		put(LangTypes.ZH_CN, "log.lang.invalid", "非法的语言参数: %s");
		put(LangTypes.EN, "log.lang.promptStart", "Prompting language with prompt.lang");
		put(LangTypes.ZH_CN, "log.lang.promptStart", "使用 prompt.lang 询问语言");
		put(LangTypes.EN, "log.lang.promptInput", "Language input: %s");
		put(LangTypes.ZH_CN, "log.lang.promptInput", "语言输入: %s");
		put(LangTypes.EN, "log.lang.promptInvalid", "Unrecognized language input: %s");
		put(LangTypes.ZH_CN, "log.lang.promptInvalid", "无法识别的语言输入: %s");
		put(LangTypes.EN, "log.lang.promptSelected", "Selected language: %s");
		put(LangTypes.ZH_CN, "log.lang.promptSelected", "已选择语言: %s");
		put(LangTypes.EN, "log.lang.promptEof", "Language prompt reached EOF or read failure");
		put(LangTypes.ZH_CN, "log.lang.promptEof", "语言询问遇到 EOF 或读取失败");
		put(LangTypes.EN, "log.version.output", "Outputting version information and exiting");
		put(LangTypes.ZH_CN, "log.version.output", "输出版本信息并退出");

		put(LangTypes.EN, "log.wizard.start", "Starting interactive wizard");
		put(LangTypes.ZH_CN, "log.wizard.start", "开始交互式向导");
		put(LangTypes.EN, "log.wizard.exampleQuestion", "Asking whether to show examples");
		put(LangTypes.ZH_CN, "log.wizard.exampleQuestion", "询问是否查看示例");
		put(LangTypes.EN, "log.wizard.exampleAnswer", "Examples answer: %s");
		put(LangTypes.ZH_CN, "log.wizard.exampleAnswer", "是否查看示例的回答: %s");
		put(LangTypes.EN, "log.wizard.exampleShown", "Path examples shown");
		put(LangTypes.ZH_CN, "log.wizard.exampleShown", "已显示路径示例");
		put(LangTypes.EN, "log.wizard.exampleSkipped", "Path examples skipped");
		put(LangTypes.ZH_CN, "log.wizard.exampleSkipped", "已跳过路径示例");
		put(LangTypes.EN, "log.wizard.targetRaw", "Target input: %s");
		put(LangTypes.ZH_CN, "log.wizard.targetRaw", "目标输入: %s");
		put(LangTypes.EN, "log.wizard.targetSelected", "Target validated: jar=%s, version=%s");
		put(LangTypes.ZH_CN, "log.wizard.targetSelected", "目标校验通过: jar=%s, version=%s");
		put(LangTypes.EN, "log.wizard.sourceRaw", "Resource folder input: %s");
		put(LangTypes.ZH_CN, "log.wizard.sourceRaw", "材质文件夹输入: %s");
		put(LangTypes.EN, "log.wizard.sourceSelected", "Resource folder ready: %s (%d entries)");
		put(LangTypes.ZH_CN, "log.wizard.sourceSelected", "材质文件夹就绪: %s (共 %d 个条目)");
		put(LangTypes.EN, "log.wizard.confirmQuestion", "Asking for patch confirmation");
		put(LangTypes.ZH_CN, "log.wizard.confirmQuestion", "询问是否确认打补丁");
		put(LangTypes.EN, "log.wizard.confirmAnswer", "Confirmation answer: %s");
		put(LangTypes.ZH_CN, "log.wizard.confirmAnswer", "确认打补丁的回答: %s");
		put(LangTypes.EN, "log.wizard.invalidYesNo", "Invalid yes/no input: %s");
		put(LangTypes.ZH_CN, "log.wizard.invalidYesNo", "无效的是/否输入: %s");
		put(LangTypes.EN, "log.wizard.cancelled", "Wizard cancelled by user or end of input");
		put(LangTypes.ZH_CN, "log.wizard.cancelled", "向导被用户取消或输入结束");
		put(LangTypes.EN, "log.wizard.patchStart", "Starting JAR patch");
		put(LangTypes.ZH_CN, "log.wizard.patchStart", "开始修补 JAR");
		put(LangTypes.EN, "log.wizard.jarDone", "JAR patched: %s");
		put(LangTypes.ZH_CN, "log.wizard.jarDone", "JAR 已修补: %s");
		put(LangTypes.EN, "log.wizard.nothingToPatch", "No injectable entries; stopping without PCL update");
		put(LangTypes.ZH_CN, "log.wizard.nothingToPatch", "没有可注入条目，停止且不更新 PCL");
		put(LangTypes.EN, "log.wizard.pclStart", "Updating PCL configuration: %s");
		put(LangTypes.ZH_CN, "log.wizard.pclStart", "更新 PCL 配置: %s");
		put(LangTypes.EN, "log.wizard.patchError", "Patch stage threw an exception: %s");
		put(LangTypes.ZH_CN, "log.wizard.patchError", "补丁阶段抛出异常: %s");
		put(LangTypes.EN, "log.wizard.pclError", "PCL stage threw an exception after JAR patch: %s");
		put(LangTypes.ZH_CN, "log.wizard.pclError", "JAR 修补后 PCL 阶段抛出异常: %s");
		put(LangTypes.EN, "log.wizard.done", "Interactive wizard finished successfully");
		put(LangTypes.ZH_CN, "log.wizard.done", "交互式向导成功结束");

		put(LangTypes.EN, "log.check.start", "Checking input path: %s");
		put(LangTypes.ZH_CN, "log.check.start", "检查输入路径: %s");
		put(LangTypes.EN, "log.check.normalized", "Normalized path: %s");
		put(LangTypes.ZH_CN, "log.check.normalized", "规范化路径: %s");
		put(LangTypes.EN, "log.check.notFound", "Input path does not exist: %s");
		put(LangTypes.ZH_CN, "log.check.notFound", "输入路径不存在: %s");
		put(LangTypes.EN, "log.check.fileBranch", "Input is a regular file; validating JAR first: %s");
		put(LangTypes.ZH_CN, "log.check.fileBranch", "输入是普通文件，先校验 JAR: %s");
		put(LangTypes.EN, "log.check.jarValid", "Alpha JAR validation passed: %s");
		put(LangTypes.ZH_CN, "log.check.jarValid", "Alpha JAR 校验通过: %s");
		put(LangTypes.EN, "log.check.jarInvalid", "Alpha JAR validation failed: %s");
		put(LangTypes.ZH_CN, "log.check.jarInvalid", "Alpha JAR 校验未通过: %s");
		put(LangTypes.EN, "log.check.parent", "Validating JAR parent as version directory: %s");
		put(LangTypes.ZH_CN, "log.check.parent", "校验 JAR 上级版本目录: %s");
		put(LangTypes.EN, "log.check.parentInvalid", "Parent version validation failed: %s");
		put(LangTypes.ZH_CN, "log.check.parentInvalid", "上级版本目录校验未通过: %s");
		put(LangTypes.EN, "log.check.dirBranch", "Input is a directory; validating version directory: %s");
		put(LangTypes.ZH_CN, "log.check.dirBranch", "输入是目录，校验版本目录: %s");
		put(LangTypes.EN, "log.check.dirInvalid", "Version directory validation failed: %s");
		put(LangTypes.ZH_CN, "log.check.dirInvalid", "版本目录校验未通过: %s");
		put(LangTypes.EN, "log.check.success", "Path check passed: jar=%s, version=%s");
		put(LangTypes.ZH_CN, "log.check.success", "路径检查通过: jar=%s, version=%s");

		put(LangTypes.EN, "log.jar.checkFile", "Checking JAR file: %s");
		put(LangTypes.ZH_CN, "log.jar.checkFile", "检查 JAR 文件: %s");
		put(LangTypes.EN, "log.jar.notJarFile", "Not a regular .jar file: %s");
		put(LangTypes.ZH_CN, "log.jar.notJarFile", "不是普通 .jar 文件: %s");
		put(LangTypes.EN, "log.jar.open", "Opening archive: %s");
		put(LangTypes.ZH_CN, "log.jar.open", "打开归档: %s");
		put(LangTypes.EN, "log.jar.mainClassMissing", "Missing net/minecraft/client/Minecraft.class: %s");
		put(LangTypes.ZH_CN, "log.jar.mainClassMissing", "缺少 net/minecraft/client/Minecraft.class: %s");
		put(LangTypes.EN, "log.jar.titleFound", "Found Alpha version title constant: %s");
		put(LangTypes.ZH_CN, "log.jar.titleFound", "找到 Alpha 版本标题常量: %s");
		put(LangTypes.EN, "log.jar.titleMissing", "No valid Alpha version title constant in Minecraft.class");
		put(LangTypes.ZH_CN, "log.jar.titleMissing", "Minecraft.class 中未找到有效的 Alpha 版本标题常量");
		put(LangTypes.EN, "log.jar.entriesOk", "All archive entries readable and CRC verified: %s");
		put(LangTypes.ZH_CN, "log.jar.entriesOk", "全部归档条目可读且 CRC 校验通过: %s");
		put(LangTypes.EN, "log.jar.entryMismatch", "Entry size or CRC mismatch: %s");
		put(LangTypes.ZH_CN, "log.jar.entryMismatch", "条目大小或 CRC 不匹配: %s");
		put(LangTypes.EN, "log.jar.archiveTooLarge", "Uncompressed archive size exceeds limit: %s");
		put(LangTypes.ZH_CN, "log.jar.archiveTooLarge", "归档解压总大小超过上限: %s");
		put(LangTypes.EN, "log.jar.archiveOk", "Archive validation passed: %s");
		put(LangTypes.ZH_CN, "log.jar.archiveOk", "归档校验通过: %s");
		put(LangTypes.EN, "log.jar.archiveFailed", "Archive validation failed: %s");
		put(LangTypes.ZH_CN, "log.jar.archiveFailed", "归档校验未通过: %s");

		put(LangTypes.EN, "log.ver.start", "Checking version directory: %s");
		put(LangTypes.ZH_CN, "log.ver.start", "检查版本目录: %s");
		put(LangTypes.EN, "log.ver.notDirectory", "Not a directory: %s");
		put(LangTypes.ZH_CN, "log.ver.notDirectory", "不是目录: %s");
		put(LangTypes.EN, "log.ver.jsonMissing", "Version JSON not found: %s");
		put(LangTypes.ZH_CN, "log.ver.jsonMissing", "未找到版本 JSON: %s");
		put(LangTypes.EN, "log.ver.jsonInvalid", "Version JSON is invalid: %s (%s)");
		put(LangTypes.ZH_CN, "log.ver.jsonInvalid", "版本 JSON 不合法: %s (%s)");
		put(LangTypes.EN, "log.ver.metadataMismatch", "Unexpected version metadata: type=%s, id=%s");
		put(LangTypes.ZH_CN, "log.ver.metadataMismatch", "版本元数据不符合要求: type=%s, id=%s");
		put(LangTypes.EN, "log.ver.metadataOk", "Version metadata accepted: type=old_alpha, id=%s");
		put(LangTypes.ZH_CN, "log.ver.metadataOk", "版本元数据校验通过: type=old_alpha, id=%s");
		put(LangTypes.EN, "log.ver.jarMissing", "No unambiguous JAR found in version directory: %s");
		put(LangTypes.ZH_CN, "log.ver.jarMissing", "版本目录中未找到唯一的 JAR: %s");
		put(LangTypes.EN, "log.ver.jarPath", "Selected version JAR: %s");
		put(LangTypes.ZH_CN, "log.ver.jarPath", "选中的版本 JAR: %s");
		put(LangTypes.EN, "log.ver.valid", "Version directory validation passed: %s");
		put(LangTypes.ZH_CN, "log.ver.valid", "版本目录校验通过: %s");
		put(LangTypes.EN, "log.ver.invalid", "Version directory validation failed: %s");
		put(LangTypes.ZH_CN, "log.ver.invalid", "版本目录校验未通过: %s");

		put(LangTypes.EN, "log.source.start", "Loading resource folder: %s");
		put(LangTypes.ZH_CN, "log.source.start", "加载材质文件夹: %s");
		put(LangTypes.EN, "log.source.missing", "Resource folder not found: %s");
		put(LangTypes.ZH_CN, "log.source.missing", "材质文件夹不存在: %s");
		put(LangTypes.EN, "log.source.notDirectory", "Resource path is not a folder: %s");
		put(LangTypes.ZH_CN, "log.source.notDirectory", "材质路径不是文件夹: %s");
		put(LangTypes.EN, "log.source.scanSummary", "Regular files found for inspection: %d");
		put(LangTypes.ZH_CN, "log.source.scanSummary", "待检查的普通文件数量: %d");
		put(LangTypes.EN, "log.source.loadedFile", "Loaded resource: %s (%d bytes)");
		put(LangTypes.ZH_CN, "log.source.loadedFile", "已加载资源: %s (%d 字节)");
		put(LangTypes.EN, "log.source.skippedFile", "Skipped non-resource file: %s");
		put(LangTypes.ZH_CN, "log.source.skippedFile", "跳过非资源文件: %s");
		put(LangTypes.EN, "log.source.duplicate", "Duplicate resource path: %s");
		put(LangTypes.ZH_CN, "log.source.duplicate", "资源路径重复: %s");
		put(LangTypes.EN, "log.source.fileTooLarge", "Resource file exceeds size limit: %s");
		put(LangTypes.ZH_CN, "log.source.fileTooLarge", "资源文件超过大小上限: %s");
		put(LangTypes.EN, "log.source.folderTooLarge", "Resource folder total size exceeds limit: %s");
		put(LangTypes.ZH_CN, "log.source.folderTooLarge", "资源文件夹总大小超过上限: %s");
		put(LangTypes.EN, "log.source.readError", "Failed to read resource file: %s");
		put(LangTypes.ZH_CN, "log.source.readError", "读取资源文件失败: %s");
		put(LangTypes.EN, "log.source.ready", "Resource folder loaded: %s (%d files, %d bytes)");
		put(LangTypes.ZH_CN, "log.source.ready", "材质文件夹加载完成: %s (共 %d 个文件, %d 字节)");

		put(LangTypes.EN, "log.patch.start", "JarPatcher.patch called: target=%s, rawEntries=%d");
		put(LangTypes.ZH_CN, "log.patch.start", "调用 JarPatcher.patch: 目标=%s, 原始条目数=%d");
		put(LangTypes.EN, "log.patch.initialValidated", "Initial target validation passed: jar=%s");
		put(LangTypes.ZH_CN, "log.patch.initialValidated", "初始目标校验通过: jar=%s");
		put(LangTypes.EN, "log.patch.normalized", "Patch entries normalized: raw=%d, effective=%d");
		put(LangTypes.ZH_CN, "log.patch.normalized", "补丁条目规范化完成: 原始=%d, 有效=%d");
		put(LangTypes.EN, "log.patch.nothingToDo", "No effective patch entries; returning false");
		put(LangTypes.ZH_CN, "log.patch.nothingToDo", "没有有效补丁条目，返回 false");
		put(LangTypes.EN, "log.patch.lockFile", "Using lock file: %s");
		put(LangTypes.ZH_CN, "log.patch.lockFile", "使用锁文件: %s");
		put(LangTypes.EN, "log.patch.lockAcquired", "JAR lock acquired for: %s");
		put(LangTypes.ZH_CN, "log.patch.lockAcquired", "已获取 JAR 锁: %s");
		put(LangTypes.EN, "log.patch.lockReleased", "JAR lock released");
		put(LangTypes.ZH_CN, "log.patch.lockReleased", "已释放 JAR 锁");
		put(LangTypes.EN, "log.patch.recheck", "Revalidated target under lock: jar=%s, version=%s");
		put(LangTypes.ZH_CN, "log.patch.recheck", "锁内重新校验通过: jar=%s, version=%s");
		put(LangTypes.EN, "log.patch.tempCreated", "Temporary JAR created: %s");
		put(LangTypes.ZH_CN, "log.patch.tempCreated", "已创建临时 JAR: %s");
		put(LangTypes.EN, "log.patch.replacedEntry", "Replaced JAR entry: %s (%d bytes)");
		put(LangTypes.ZH_CN, "log.patch.replacedEntry", "已替换 JAR 条目: %s (%d 字节)");
		put(LangTypes.EN, "log.patch.addedEntry", "Added JAR entry: %s (%d bytes)");
		put(LangTypes.ZH_CN, "log.patch.addedEntry", "已新增 JAR 条目: %s (%d 字节)");
		put(LangTypes.EN, "log.patch.skippedSignature", "Skipped signature entry: %s");
		put(LangTypes.ZH_CN, "log.patch.skippedSignature", "已跳过签名条目: %s");
		put(LangTypes.EN, "log.patch.tempWritten", "Temporary JAR written and closed: %s");
		put(LangTypes.ZH_CN, "log.patch.tempWritten", "临时 JAR 已写入并关闭: %s");
		put(LangTypes.EN, "log.patch.tempForced", "Temporary JAR flushed to disk");
		put(LangTypes.ZH_CN, "log.patch.tempForced", "临时 JAR 已刷盘");
		put(LangTypes.EN, "log.patch.outputValid", "Patched temporary JAR passed Alpha validation");
		put(LangTypes.ZH_CN, "log.patch.outputValid", "修补后的临时 JAR 通过 Alpha 校验");
		put(LangTypes.EN, "log.patch.outputInvalid", "Patched temporary JAR failed Alpha validation: %s");
		put(LangTypes.ZH_CN, "log.patch.outputInvalid", "修补后的临时 JAR 未通过 Alpha 校验: %s");
		put(LangTypes.EN, "log.patch.backupExists", "Existing backup found; validating: %s");
		put(LangTypes.ZH_CN, "log.patch.backupExists", "发现已有备份，开始校验: %s");
		put(LangTypes.EN, "log.patch.backupValid", "Existing backup is valid: %s");
		put(LangTypes.ZH_CN, "log.patch.backupValid", "已有备份校验通过: %s");
		put(LangTypes.EN, "log.patch.backupInvalid", "Existing backup is invalid: %s");
		put(LangTypes.ZH_CN, "log.patch.backupInvalid", "已有备份无效: %s");
		put(LangTypes.EN, "log.patch.backupCreating", "Creating backup: %s");
		put(LangTypes.ZH_CN, "log.patch.backupCreating", "正在创建备份: %s");
		put(LangTypes.EN, "log.patch.backupTemp", "Temporary backup created: %s");
		put(LangTypes.ZH_CN, "log.patch.backupTemp", "已创建临时备份: %s");
		put(LangTypes.EN, "log.patch.backupReady", "Backup validated and published: %s");
		put(LangTypes.ZH_CN, "log.patch.backupReady", "备份已校验并发布: %s");
		put(LangTypes.EN, "log.patch.moveAtomic", "Replacing JAR with atomic move: %s -> %s");
		put(LangTypes.ZH_CN, "log.patch.moveAtomic", "使用原子移动替换 JAR: %s -> %s");
		put(LangTypes.EN, "log.patch.moveFallback", "Atomic move unsupported; using rollback-protected replacement");
		put(LangTypes.ZH_CN, "log.patch.moveFallback", "不支持原子移动，使用带回滚保护的普通替换");
		put(LangTypes.EN, "log.patch.rollbackReady", "Rollback copy prepared: %s");
		put(LangTypes.ZH_CN, "log.patch.rollbackReady", "已准备回滚副本: %s");
		put(LangTypes.EN, "log.patch.moveSuccess", "Temporary JAR moved into place: %s");
		put(LangTypes.ZH_CN, "log.patch.moveSuccess", "临时 JAR 已替换到目标位置: %s");
		put(LangTypes.EN, "log.patch.moveFailedRestored", "Fallback replacement failed; previous JAR restored");
		put(LangTypes.ZH_CN, "log.patch.moveFailedRestored", "降级替换失败，已恢复原 JAR");
		put(LangTypes.EN, "log.patch.moveFailedRestoreFailed", "Fallback replacement failed and restore failed: %s");
		put(LangTypes.ZH_CN, "log.patch.moveFailedRestoreFailed", "降级替换失败且恢复失败: %s");
		put(LangTypes.EN, "log.patch.success", "JAR patch completed successfully: %s");
		put(LangTypes.ZH_CN, "log.patch.success", "JAR 修补成功: %s");

		put(LangTypes.EN, "log.pcl.start", "PclSetupPatcher.patch called: target=%s");
		put(LangTypes.ZH_CN, "log.pcl.start", "调用 PclSetupPatcher.patch: 目标=%s");
		put(LangTypes.EN, "log.pcl.versionDir", "Using version directory: %s");
		put(LangTypes.ZH_CN, "log.pcl.versionDir", "使用版本目录: %s");
		put(LangTypes.EN, "log.pcl.setupPath", "PCL setup file: %s");
		put(LangTypes.ZH_CN, "log.pcl.setupPath", "PCL 配置文件: %s");
		put(LangTypes.EN, "log.pcl.creatingNew", "Setup.ini does not exist; creating new file");
		put(LangTypes.ZH_CN, "log.pcl.creatingNew", "Setup.ini 不存在，将创建新文件");
		put(LangTypes.EN, "log.pcl.reading", "Reading existing Setup.ini (%d bytes)");
		put(LangTypes.ZH_CN, "log.pcl.reading", "读取已有 Setup.ini (%d 字节)");
		put(LangTypes.EN, "log.pcl.decoded", "Setup.ini decoded strictly as UTF-8; BOM=%s");
		put(LangTypes.ZH_CN, "log.pcl.decoded", "Setup.ini 严格 UTF-8 解码通过; BOM=%s");
		put(LangTypes.EN, "log.pcl.alreadyTrue", "VersionAdvanceAssetsV2:True already present and canonical; no rewrite");
		put(LangTypes.ZH_CN, "log.pcl.alreadyTrue", "已存在规范的 VersionAdvanceAssetsV2:True，无需重写");
		put(LangTypes.EN, "log.pcl.prepared", "Prepared updated Setup.ini content (%d bytes)");
		put(LangTypes.ZH_CN, "log.pcl.prepared", "已生成更新后的 Setup.ini 内容 (%d 字节)");
		put(LangTypes.EN, "log.pcl.atomicTemp", "Writing Setup.ini via temporary file: %s");
		put(LangTypes.ZH_CN, "log.pcl.atomicTemp", "通过临时文件写入 Setup.ini: %s");
		put(LangTypes.EN, "log.pcl.atomicPublished", "Setup.ini replaced atomically: %s");
		put(LangTypes.ZH_CN, "log.pcl.atomicPublished", "Setup.ini 已原子替换: %s");
		put(LangTypes.EN, "log.pcl.atomicFallback", "Atomic move unsupported; using plain replacement for Setup.ini");
		put(LangTypes.ZH_CN, "log.pcl.atomicFallback", "不支持原子移动，对 Setup.ini 使用普通替换");
		put(LangTypes.EN, "log.pcl.success", "PCL setup updated successfully: %s (changed=%s)");
		put(LangTypes.ZH_CN, "log.pcl.success", "PCL 配置更新成功: %s (changed=%s)");
		put(LangTypes.EN, "log.pcl.unchanged", "PCL setup already valid: %s");
		put(LangTypes.ZH_CN, "log.pcl.unchanged", "PCL 配置已正确，无需修改: %s");
	}

	private LangEntries() {
	}

	// 初始化辅助
	private static void put(LangTypes lang, String key, String value) {
		LANG.computeIfAbsent(lang,
				(k) -> new HashMap<>()).put(key, value);
	}
}
