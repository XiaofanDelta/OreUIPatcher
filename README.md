# OreUIPatcher

OreUIPatcher 是一个面向旧版 Minecraft **Alpha** 的命令行补丁工具：它会校验目标版本，从你指定的外部文件夹加载材质/OreUI 资源，替换或追加到版本 JAR 中，并为使用 PCL 启动器的版本写入兼容配置。

- 纯 Java、零第三方依赖
- 交互式无参数向导，支持直接把文件夹或 JAR 拖进终端
- 首次修改前自动备份，成功后仍会复验产物
- 中文 / English 界面自动切换

> 当前版本：`v1.0.0`。可运行的 `OreUIPatcher.jar` 可从 GitHub Releases 下载；项目根目录的 `pack.ps1` 也可生成包含启动器与说明的发布 zip。也可以按下方说明从源码运行或自行构建。

## 功能概览

- 校验输入是否为合法的 Minecraft Alpha JAR 或版本目录。
- 从外部材质文件夹递归加载允许的资源文件。
- 用补丁资源替换 JAR 中已有条目，或把新条目追加到 JAR 末尾。
- 移除 JAR 中的旧签名文件（`.SF`、`.RSA`、`.DSA`），避免修改资源后仍被当作已签名 JAR。
- 首次修改前生成 `<jar 文件名>.bak`，已存在的有效备份不会被覆盖。
- 自动创建或更新版本目录下的 `PCL/Setup.ini`，确保 `VersionAdvanceAssetsV2:True`，其它配置行原样保留。
- 并发运行时会按目标 JAR 加锁，避免两个补丁进程互相覆盖结果。

## 环境要求

- **JRE 8 运行 / JDK 8 构建**（使用 JDK 8 编译，建议使用 JDK 8 运行；更高版本未作为目标环境）
- 当前主要在 **Windows** 上开发和测试
- 目标版本需要具备完整的 Minecraft Alpha 版本目录结构

## 运行与构建

### 直接运行成品 JAR

从 GitHub Releases 下载 `OreUIPatcher.jar`，或在本地用 IDEA 构建后使用：

```text
dist\OreUIPatcher\OreUIPatcher.jar
```

运行：

```powershell
java -Dfile.encoding=UTF-8 -jar OreUIPatcher.jar
```

可附加命令行参数，例如：

```powershell
java -jar OreUIPatcher.jar --help
java -jar OreUIPatcher.jar --version
java -jar OreUIPatcher.jar -lang zh_cn
java -Dfile.encoding=UTF-8 -jar OreUIPatcher.jar -lang zh_cn -debug-log
```

成品 JAR 只包含编译后的类、`META-INF/MANIFEST.MF`、`LICENSE` 和 `README.md`，不包含源码、测试脚本、Minecraft 游戏文件或材质资源。

如果下载的是完整的发布 zip（`OreUIPatcher-v<版本>.zip`），解压后保持文件在同一目录：

- 双击 `OreUIPatcher.bat`（Windows 便捷启动器）。
- 或在 PowerShell 中运行 `.\OreUIPatcher.ps1`。

两个启动器都会自动调用同目录下的 `OreUIPatcher.jar` 并把参数原样传入，例如 `.\OreUIPatcher.bat -lang zh_cn`。

### 从源码运行

项目根目录已配置 IntelliJ IDEA 模块，可以直接打开并用 JDK 8 运行主类：

```text
delta.xiaofan.oreuipatcher.OreUIPatcher
```

也可以在项目根目录用 PowerShell 编译并启动：

```powershell
# 请确保 javac/java 来自 JDK 8
New-Item -ItemType Directory -Force out\production\OreUIPatcher | Out-Null
$sources = (Get-ChildItem -Recurse -File src -Filter *.java).FullName
javac -encoding UTF-8 -d out\production\OreUIPatcher $sources
java -Dfile.encoding=UTF-8 -cp out\production\OreUIPatcher delta.xiaofan.oreuipatcher.OreUIPatcher
```

如果中文显示乱码，请确认终端使用 UTF-8（例如先执行 `chcp 65001`），或继续使用英文界面。

### 自行打包可运行 JAR

保持零第三方依赖，项目根目录提供 [build.ps1](build.ps1)，在 PowerShell 中执行：

```powershell
.\build.ps1
```

脚本会依次尝试 `JDK_8`、`JDK8_HOME`、`JDK8`、`JAVA_HOME` 和 PATH 中的 `javac`，自动选择可用的 JDK 8；也可以显式指定：

```powershell
.\build.ps1 -Jdk 'C:\path\to\jdk8'
```

如果 PowerShell 执行策略阻止脚本，可使用：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1 -Jdk 'C:\path\to\jdk8'
```

脚本会：

- 用 JDK 8 的 `javac -encoding UTF-8 -Xlint:all` 将全部源码编译到 `out\package\classes`（`out/` 已被忽略）。
- 把 `LICENSE` 与 `README.md` 复制到 JAR 根部。
- 用 JDK 8 的 `jar cfe` 生成 `dist\OreUIPatcher\OreUIPatcher.jar`，主类为 `delta.xiaofan.oreuipatcher.OreUIPatcher`。
- 输出产物路径、大小和 SHA-256。

也可以在 IntelliJ IDEA 中创建 JAR Artifact：主类选 `delta.xiaofan.oreuipatcher.OreUIPatcher`，输出布局只包含 `OreUIPatcher` 的编译输出（可附带 `LICENSE` 与 `README.md`），输出目录设为 `dist\OreUIPatcher`，然后执行“构建构件/工件”。

构建完成后可用以下命令确认清单和产物（`$jdk` 换成实际的 JDK 8 目录）：

```powershell
$jdk = 'C:\path\to\jdk8'
$artifact = 'dist\OreUIPatcher\OreUIPatcher.jar'
& (Join-Path $jdk 'bin\jar.exe') tf $artifact
& (Join-Path $jdk 'bin\java.exe') -jar $artifact --version
& (Join-Path $jdk 'bin\java.exe') -jar $artifact --help
```

JAR 内 `META-INF/MANIFEST.MF` 应包含 `Main-Class: delta.xiaofan.oreuipatcher.OreUIPatcher`。

### 打包发布 zip

项目根目录提供 [pack.ps1](pack.ps1)。它会先自动运行 `build.ps1`，再读取 `delta.xiaofan.oreuipatcher.OreUIPatcher` 中的 `VERSION` 常量，把新构建的 `OreUIPatcher.jar` 与 `pack/` 下的说明、启动器一起打包为 `dist\OreUIPatcher-<version>.zip`：

```powershell
.\pack.ps1
# 或显式指定 JDK 8
.\pack.ps1 -Jdk 'C:\path\to\jdk8'
```

当前 `VERSION = "v1.0.0"`，因此产物为：

```text
dist\OreUIPatcher-v1.0.0.zip
├─ OreUIPatcher.jar
├─ HowToUse.txt
├─ 如何操作.txt
├─ OreUIPatcher.bat
└─ OreUIPatcher.ps1
```

- `OreUIPatcher.bat` / `OreUIPatcher.ps1` 是便捷启动器：自动寻找同目录的 `OreUIPatcher.jar`，以 `-Dfile.encoding=UTF-8` 启动 Java，并转发所有参数；缺少 Java 或 JAR 时会给出提示。
- `pack/` 下的启动器与说明文件由 Git 正常跟踪，不被打包脚本修改。
- 脚本会输出 zip 的路径、大小、SHA-256 与包含的文件列表。

## 使用方法

不带参数启动会进入交互式向导：

1. 询问是否需要查看路径示例（`Y/N`）。
2. 输入或拖入 **Minecraft 版本 JAR** 或 **版本文件夹**。拖入路径外层带引号也可以识别；输入 `Q` 退出。
3. 程序校验目标，并显示最终要修改的 JAR 路径。
4. 输入或拖入存放补丁资源的外部文件夹（例如从已修改版本中提取的 `new` 资源目录）。输入 `Q` 退出。
5. 程序显示材质文件夹路径以及实际加载到的文件数量。
6. 确认开始打补丁（`Y/N`）。确认前不会修改任何文件。

示例（路径仅为示意）：

```text
OreUI Patcher - v1.0.0
Would you like to see some path examples? (Y/N): n
Enter or drag a Minecraft JAR file or version folder path (Q to quit): "C:\Games\.minecraft\versions\a1.1.2_01"
Target JAR: C:\Games\.minecraft\versions\a1.1.2_01\a1.1.2_01.jar
Enter or drag the resource folder to inject (Q to quit): "C:\Textures\alpha-new"
Resource folder: C:\Textures\alpha-new (60 files)
Start patching? The original JAR is kept as a .bak backup (Y/N): y
PCL configuration updated: VersionAdvanceAssetsV2:True.
Done.
```

成功后磁盘上会发生：

- 目标 JAR 被修补后的 JAR 替换（优先原子替换）。
- 首次实际修改前生成同目录 `<jar 文件名>.bak`，内容为修改前的原 JAR。
- 版本目录下创建或更新 `PCL/Setup.ini`。
- 不产生其它持久文件；临时文件会清理。

### 命令行参数

| 参数 | 作用 |
| :------------------------------------------------| :-------------------------------------|
| `-help`、`--help`、`-h` | 输出版本信息和本地化帮助（含全部允许的参数清单）并退出 |
| `-version`、`--version`、`-ver`、`-v` | 输出版本信息并退出（标题跟随当前语言） |
| `--skip-lang`、`--no-auto-lang`、`--default-lang` | 跳过系统语言检测，保持默认英文界面 |
| `-lang`、`--lang`（可带值） | 指定界面语言；不带值时开局通过 `prompt.lang` 让用户选择 |
| `-debug-log`、`--debug-log` | 启用逐步调试日志，输出到标准错误 `stderr` |

`-lang` 支持以下写法：

```text
-lang zh_cn
-lang=zh_cn
--lang "简体中文"
--lang=English
```

可接受的值与 `parseLang` 一致（忽略大小写）：

- 英文：`en`、`en_us`、`en-us`、`English`
- 中文：`zh`、`zh_cn`、`zh-cn`、`cn`、`Chinese`、`中`、`中文`、`简体中文`、`汉语`

- 带值时直接使用指定语言，不再自动检测系统语言。
- **不带值**（或 `-lang=` 值为空、下一个参数是另一个以 `-` 开头的选项）时，程序在开局显示 `prompt.lang`，输入上面的语言值或名称后切换到所选语言，再继续后续流程。
- 同一个参数多次出现时以最后一次为准。
- 非法的 `-lang` 值会向标准错误输出本地化提示并以退出码 `1` 结束，不会开始交互或修改文件。

以上为全部允许的参数（`-version` 还支持 `-ver`；`-skip-lang` 还支持 `-no-auto-lang`、`-default-lang`；选项名开头可带 `-` 或 `--`）。

- 同时传入 `-help` / `--help` / `-h` 时优先显示帮助并返回退出码 `0`，不再检查其它参数或进入交互。
- 未识别的参数会作为错误处理：程序向标准错误输出本地化的 `Unknown arguments: ...` / `未知参数: ...` 提示，随后打印一次本地化的全部允许参数清单，并以退出码 `1` 结束，不会开始交互或修改文件。
- 非法 `-lang` 值同样在错误信息后打印一次允许的参数清单并以退出码 `1` 结束。
- 显式指定的 `-lang` 会影响错误提示及参数清单的语言；`--skip-lang` 时保持默认英文。

### 界面语言

语言选择优先级：显式 `-lang <值>` / `--lang=<值>` > 不带值 `-lang` 的开局询问 > 系统自动检测（`--skip-lang` 时跳过检测并保持默认英文）。

系统自动检测规则：显示语言代码为 `zh` 时使用简体中文，否则使用英文。开局询问 `prompt.lang` 时的提示文本语言遵循当前语言（已同步的系统语言；带 `--skip-lang` 时为英文），选定后标题和整个向导切换为所选语言。代码主动抛出的校验、补丁、配置写入等错误消息也跟随界面语言；底层 JDK/操作系统直接产生的异常仍保留其原始消息。

### 调试日志

传入 `-debug-log`（或 `--debug-log`）后，每个操作步骤都会向 `stderr` 输出调试日志，默认关闭。标准输出上的正常交互提示和结果不受影响。

日志格式：

```text
[DEBUG][当前语言代码] 本地化日志文本
```

例如显式指定中文后，语言代码为 `zh_cn`，日志文本为中文；语言切换前的启动日志使用当时的语言。日志覆盖：

- 命令行参数解析结果、帮助请求、未知参数检测、系统语言同步、显式语言应用、开局语言询问。
- 交互向导的示例、目标输入、材质文件夹输入、确认、取消、打补丁与失败阶段。
- 路径检查、Alpha JAR 常量池与全归档 CRC 校验、版本 JSON 解析与元数据匹配。
- 材质文件夹扫描、逐个资源加载/跳过、大小限制、重复路径。
- JAR 锁获取/释放、临时 JAR 创建/写入/刷盘/复验、备份查找/创建/校验、原子替换（或降级与回滚）、逐条目替换/追加/跳过签名。
- `PCL/Setup.ini` 新建/读取/严格解码/内容生成/原子写入/无需修改。

日志可能包含本机绝对路径、文件名和解析结果，分享日志前请自行确认是否包含不希望公开的信息。

## 输入要求

### 目标：Minecraft Alpha 版本

输入可以是 JAR 文件，也可以是版本目录，但必须满足：

- 输入为 JAR 时：
  - 文件扩展名为 `.jar`（忽略大小写）；
  - 是完整可读的 Alpha JAR；
  - 它的**上级目录**本身是合法的 Alpha 版本目录。
- 输入为目录时：
  - 目录名即版本名，例如 `a1.1.2_01`；
  - 目录内存在 `<版本名>.json`，必须是合法 UTF-8 JSON，根为对象，`type` 为 `"old_alpha"`、`id` 与目录名一致；
  - 目录内有 `<版本名>.jar`，否则必须有且仅有一个 `.jar`。

Alpha JAR 的判定包括：

- 能作为 ZIP/JAR 完整打开，所有条目的大小与 CRC32 校验通过；
- `net/minecraft/client/Minecraft.class` 存在，其 Java 类常量池中包含形如 `Minecraft Alpha v1.1.2_01` 的版本标题常量。

普通文件夹、现代版/Beta 版本、独立放在普通目录里的 JAR、JSON 不合法或 JAR 损坏都会被拒绝，不会修改任何文件。

### 补丁资源文件夹

资源文件夹中的相对路径就是写入 JAR 的条目路径，例如：

```text
<资源文件夹>\
├─ terrain.png
├─ gui\container.png
├─ gui\crafting.png
├─ title\mojang.png
└─ title\splashes.txt
```

对应的 JAR 条目为 `terrain.png`、`gui/container.png`、`title/splashes.txt` 等。已有条目会原位替换，不存在的条目会追加到 JAR 末尾。

为避免误选目录或注入无关文件，只会加载以下扩展名的资源（忽略大小写）：

- 图片：`png`、`jpg`、`jpeg`、`gif`、`bmp`、`tga`、`webp`
- 文本/配置：`txt`、`json`、`mcmeta`、`lang`、`properties`
- 字体：`fnt`、`ttf`、`otf`、`woff`、`woff2`
- 音频：`ogg`、`wav`

以下内容会被忽略：

- 隐藏文件或隐藏目录中的文件（以 `.` 开头）
- `Thumbs.db`、`desktop.ini`
- 备份/临时文件，如 `*.bak`、`*.tmp`、`*~`、`~$*`
- 资源文件夹**顶层**的 `*.txt`、`*.json`、`*.mcmeta`（视为启动器/版本元数据；子文件夹里的同名类型仍会加载）
- 符号链接
- 其它扩展名的文件

资源限制：单个文件最大 **16 MB**，全部加载内容总大小最大 **64 MB**。超过限制、读取失败或没有可加载文件时会提示错误并重新询问文件夹。

> 本工具只从外部资源文件夹加载材质，不内置 OreUI 或 Minecraft 资源。OreUI 相关资源由 OreUI 项目单独维护和分发（例如其 `alpha` 分支或 GitHub Release）；是否可用及使用许可请以资源发布方的说明为准。

## 执行细节与安全机制

### 目标与备份

- 补丁表为空，或只包含会被忽略的签名条目时，视为没有可注入内容：不修改 JAR、不生成备份、不更新 PCL，并给出提示。
- 不允许修改 `net/minecraft/client/Minecraft.class` 和 `META-INF/MANIFEST.MF`；JAR 内路径不能是绝对路径、包含 `..`、盘符、空路径段等。
- 补丁 JAR 先写入同目录临时 `.tmp` 文件，关闭输出流、刷盘并通过完整 Alpha 校验后才会提交。
- 首次提交前把原 JAR 复制成同目录 `<jar 文件名>.bak`：备份本身也会刷盘并通过完整 Alpha 校验，再原子改名，避免留下半截备份。
- 如果 `.bak` 已经存在，工具会校验它仍是完整可读的 Alpha JAR；校验失败会停止并报错，不会覆盖它。`*.bak` 表示的是本工具**第一次**修改该 JAR 之前的状态。
- 替换目标 JAR 时优先使用原子移动。文件系统不支持原子移动时会先保留当前 JAR 的回滚副本，普通替换失败时尝试恢复原内容；恢复也失败时异常信息会给出备份路径。
- 同一 JAR 的修补会使用系统临时目录 `oreuipatcher-locks` 下的锁文件串行化，避免并发运行互相覆盖。锁文件不在版本目录内。

### 签名与产物校验

- 移除所有 `META-INF` 下的 `.SF`、`.RSA`、`.DSA` 签名文件（忽略大小写）。
- 保留 `META-INF/MANIFEST.MF`。
- 修补后的临时 JAR 会再次检查：仍能完整读取所有条目、CRC 正确，且客户端主类仍包含 Alpha 版本标题。

### PCL 配置

- 只对通过校验的合法 Alpha 版本目录操作，创建或更新该目录下的 `PCL/Setup.ini`。
- 文件不存在时创建，内容为 `VersionAdvanceAssetsV2:True` 加 CRLF 换行。
- 文件已存在时只把 `VersionAdvanceAssetsV2` 配置行改为 `VersionAdvanceAssetsV2:True`，保留其它配置行、原有换行风格和 UTF-8 BOM。
- 严格按 UTF-8 读取；遇到非法 UTF-8 字节或 NUL 字符会拒绝修改，避免把 GBK/UTF-16 等编码的旧配置静默转码损坏。
- 新内容先写同目录临时文件、刷盘，再原子替换 `Setup.ini`。
- 已经是规范的 `VersionAdvanceAssetsV2:True` 时不会重写文件。
- `VersionAdvanceAssetsV2:True` 用于减少 PCL 对修改后版本的自动补全/校验干扰。即使不使用 PCL，该配置文件也会被更新。

### 失败时的状态

- 目标校验失败、用户取消、确认前退出：不修改任何文件。
- JAR 写入/校验/备份失败：目标 JAR 不会被替换，临时文件清理。
- JAR 成功修改且 PCL 配置更新成功后，界面会输出本次是新建/更新了 `PCL/Setup.ini`，还是其中已包含规范的 `VersionAdvanceAssetsV2:True` 无需修改，最后输出完成提示。
- JAR 已成功修改，但随后更新 `PCL/Setup.ini` 失败：界面会明确提示 **JAR 已打补丁成功**、给出 `.bak` 路径以及配置更新失败原因，不会误报为整体未修改。本工具不自动回滚已经提交的 JAR。

## 项目结构

```text
.
├─ README.md
├─ TODO.md
├─ LICENSE
├─ build.ps1
├─ pack.ps1
├─ pack/
│  ├─ HowToUse.txt                    英文使用说明
│  ├─ 如何操作.txt                     中文使用说明
│  ├─ OreUIPatcher.bat                Windows 启动器
│  └─ OreUIPatcher.ps1                PowerShell 启动器
├─ OreUIPatcher.iml
└─ src/
   └─ delta/xiaofan/oreuipatcher/
      ├─ OreUIPatcher.java             主入口、版本信息、语言初始化
      ├─ lang/                         中英文文案与语言状态
      ├─ patcher/
      │  ├─ Interactive.java           交互式向导
      │  ├─ PatchSource.java           外部资源文件夹加载、过滤与限长
      │  ├─ JarPatcher.java            JAR 校验、备份、加锁、重写与替换
      │  └─ PclSetupPatcher.java       PCL/Setup.ini 更新
      └─ utils/
         ├─ Parsers.java               是/否、语言代码与命令行解析
         ├─ ParsedArgs.java            命令行解析结果（版本/跳过语言/lang/调试日志）
         ├─ DebugLogger.java           调试日志开关、语言前缀与 stderr 输出
         └─ check/
            ├─ AlphaChecker.java       路径检查主入口
            ├─ AlphaCheckResult.java   校验结果（JAR 路径 + 版本目录路径）
            ├─ AlphaJarChecker.java    Alpha JAR 内容与完整性校验
            └─ AlphaVersionChecker.java 版本 JSON 与目录校验
```

后续开发计划与待办见 [TODO.md](TODO.md)。

## 当前限制

- 只支持从外部材质文件夹加载资源；不内置 OreUI 或 Minecraft 材质，相关资源由 OreUI 项目单独维护和分发。
- 只针对 Minecraft Alpha；Beta、正式版和独立 JAR 不支持。
- 没有安装程序或图形界面（Swing 图形界面计划在 v2.0 提供）。
- 主要在 Windows + JDK 8 环境验证；其它平台可能受文件系统、文件锁或原子移动支持影响。
- 修改后的 Minecraft JAR 仅适合本地个人使用。

## 使用须知

- 请仅对你合法拥有的游戏副本使用本工具，并自行保留备份。
- 请勿分发修改后的 Minecraft JAR，也不要分发你无权再分发的原版/新版游戏材质、字体、音频等资源。
- 本工具不内置原版 Minecraft 的 `.class` 文件、游戏资源或 OreUI 材质；补丁资源由你从合法来源获取，并按各自许可使用。
- 使用非官方启动器、修改游戏文件前请自行确认符合相关许可与规定。

## 许可证

本项目采用 [GNU Affero General Public License v3.0](LICENSE)（AGPL-3.0）许可，完整条款见项目根目录的 `LICENSE` 文件。

该许可仅适用于 OreUIPatcher 工具本身的源码与发布物；Minecraft 游戏本体、客户端类文件及游戏资源不包含在本项目中，也不受本项目的许可证授权。
