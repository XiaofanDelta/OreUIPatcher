# OreUIPatcher 待办

面向开发维护的待办清单。面向使用者的说明见 [README.md](README.md)。

## 功能与发布

- [ ] **内嵌补丁资源加载**
  - `PatchSource` 目前只实现外部材质文件夹加载。
  - 计划支持从工具 JAR 内嵌的 `resources/patch/` 读取，作为零参数或内置模式的可选资源来源。
  - 需要先决定内置材质来源与授权：优先原创材质，或引导用户从自己合法拥有的版本中提取；不要把有版权风险的资源直接打进工具。
- [ ] **打包可运行成品**
  - 配置 IntelliJ IDEA Artifact 或提供不依赖第三方工具的构建脚本。
  - 生成可直接 `java -jar OreUIPatcher.jar` 的 JAR，主类 `delta.xiaofan.oreuipatcher.OreUIPatcher`。
  - 用 JDK 8 在干净目录实测完整交互流程、`--version` 和中英文界面。
- [ ] **真实 PCL 验收**
  - 当前仅验证了 `PCL/Setup.ini` 的格式与写入；尚未在真实 PCL 中用“原本没有 PCL 目录、只生成了 29 字节最小配置”的版本做启动验收。
  - 确认 PCL 接受最小配置并能正常补全其它字段、不覆盖 `VersionAdvanceAssetsV2:True`。

## 测试与验证

- [ ] 把核心回归测试保留为仓库内可重复运行的测试（保持 JDK 8、零第三方依赖），目前验证脚本都是临时的。
  - 覆盖：Alpha JAR/JSON 校验、实际资源补丁、备份校验、签名清理、PCL 配置保留、中英文消息、取消/EOF、部分失败提示、并发锁。
- [ ] 在真正不支持 `ATOMIC_MOVE` 的文件系统/平台上验证降级替换与失败回滚分支；当前 NTFS 环境总是直接原子移动成功，降级分支未实际触发。
- [ ] 在允许创建符号链接的环境验证 `PatchSource` 的符号链接用例；Windows 权限受限时该运行时用例会跳过（实现已使用 `NOFOLLOW_LINKS`）。
- [ ] 评估 Linux/macOS 兼容性：JDK 8 跨平台，但文件锁、原子移动、路径大小写与终端编码只在 Windows 上重点验证过。

## 命令行与交互改进

- [ ] 增加 `--help`。
- [ ] 增加可选命令行模式：`--lang`、`--jar`、`--patch`、`--dry-run` 等；目前未识别参数会被静默忽略。
- [ ] 统一 `prompt.example` 等中文提示的标点与英文措辞。
- [ ] 可选：Swing 图形界面（作为双击体验入口，核心逻辑仍与 UI 解耦）。

## 代码清理

以下不影响当前主流程，但属于已知冗余或可维护性问题：

- [ ] `LangEntries` 中的 `prompt.lang` 当前没有使用处。
- [ ] `Parsers.parseLang`、`LangManager.setLanguage(String)`、`LangManager.getLanguage()` 暂无生产调用；要么接入手动语言选择/`--lang`，要么删除。
- [ ] `Parsers.parseArgs` 两个匹配分支可改为 `else if`，候选可去重，并考虑对未知参数给出提示。
- [ ] `OreUIPatcher.versionInformation` 是 `public static` 可变字段，只靠 `main` 初始化；直接调用 `Interactive.runInteractive()` 时为 `null`。可改为方法或更稳妥的初始化方式。
- [ ] `AlphaChecker` 的目录输入会先由 `AlphaVersionChecker.isValid` 找一次 JAR，随后 `findJar` 再扫描一次；可让校验器直接返回选中的 JAR，减少重复扫描。
- [ ] `PclSetupPatcher.patch` 返回的 `boolean` 目前被 `Interactive` 忽略；可考虑提示“PCL 配置原本已正确”或“本次已更新”。
- [ ] 代码主动抛出的异常已本地化；JDK/操作系统直接抛出的底层文件系统异常仍保留系统消息。如需要完全一致的界面体验，可在 `JarPatcher`、`PclSetupPatcher`、`PatchSource` 的文件操作边界包装成带本地化上下文的异常。
- [ ] 仓库尚未声明开源许可证，如计划公开分发需补充 `LICENSE`。
