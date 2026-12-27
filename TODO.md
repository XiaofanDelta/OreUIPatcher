# OreUIPatcher 待办

面向开发维护的待办清单。面向使用者的说明见 [README.md](README.md)。

## 功能与发布

- [ ] **发布 v1.0.0 GitHub Release**
  - 用 IDEA Artifact 或 `.\build.ps1` 重新构建，确保 JAR 内的 `README.md`、`LICENSE` 与最终发布文档一致。
  - 上传 `dist/OreUIPatcher/OreUIPatcher.jar` 与许可证文件，可附 SHA-256 校验值。
  - Release 说明需注明运行需要 JRE 8；OreUI 材质资源由 OreUI 项目另行分发，不随本工具打包。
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

- [ ] 增加可选命令行模式：`--jar`、`--patch`、`--dry-run` 等。
- [ ] v2.0：Swing 图形界面（作为双击体验入口，核心逻辑仍与 UI 解耦）。
