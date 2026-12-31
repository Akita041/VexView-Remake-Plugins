# VexView-Remake · Spigot 插件

VexView-Remake 的服务端插件，需配合 **VexView-Remake 客户端模组（Fabric / NeoForge）** 使用，为 1.21.1 服务端提供 GUI、HUD、标签、计分板、特效、物品等客户端渲染能力。

## 功能概览

- **GUI**：自定义界面贴图、图片、GIF、文本、按钮、物品槽、输入框、复选框、滚动列表等，支持 YAML 配置与 Java API 两种方式。
- **RGB 渐变文字**：支持多色渐变，可用于 GUI 文本、按钮和计分板。
- **HUD**：图片 / 文本 / 按钮 HUD，支持定时显示、相对坐标布局（`0~1`）与按 ID 移除。
- **标签（Tag）**：玩家标签与世界标签，支持文本、图片、GIF、McImage、拆分图片、实体绘制等类型，支持 `x/y/z` 定位。
- **计分板**：自定义计分板贴图与多页文本，可按世界配置并定时刷新。
- **自定义游戏菜单**：替换玩家按下 ESC 时的界面，支持服务器名称、公告与官网链接。
- **特效**：闪电等客户端特效。
- **物品**：`VexItemStack` 支持物品预览、背景图与提示高度定制。
- **登录与公告**：AuthMe 登录、注册界面和进服公告。
- **背包扩展**：`classic` / `page` 两种风格，可注册自定义扩展。
- **聊天与公告**：自定义聊天频道、公告消息、FlowView 滚动提示。
- **PlaceholderAPI**：软依赖，安装后自动挂钩并解析占位符。
- **数据存储**：支持可选的 MySQL 存储，用于跨服数据同步。
- **完整事件系统**：`lk.vexview.event` 下提供按钮点击、复选框、GUI 打开/关闭、文本输入、点击槽位、按键、聊天频道等事件。

## RGB 渐变文字支持

用 `<gradient>` 标签为一段文字设置渐变。颜色按从左到右的顺序排列，每个色标使用 `#RRGGBB` 格式。下例中，“欢迎来到服务器”从橙色经粉色过渡到蓝色。

```yaml
text:
  - '<gradient:#FF8800:#FF5599:#00AAFF>欢迎来到服务器</gradient>'
```

将示例写入 `text/<名称>.yml` 的 `text` 字段。按钮文字、计分板和 FlowView 滚动提示也支持相同的标签。

## 环境要求

| 组件 | 要求 |
| --- | --- |
| 服务端 | Spigot / Paper / Arclight **1.21.1**（Bukkit API，`api-version: 1.21`） |
| Java | **JDK 21**（Gradle 通过 toolchain 自动匹配） |
| 客户端 | VexView-Remake 模组（Fabric / NeoForge），版本需与服务端匹配 |
| 可选 | PlaceholderAPI、MySQL、AuthMe |

## 构建

Windows：

```bash
gradlew.bat build
```

Linux / macOS：

```bash
./gradlew build
```

产物：`build/libs/VexView-Remake-x.x.x.jar`

## 安装

1. 将 `build/libs/VexView-Remake-x.x.x.jar` 放入服务端 `plugins/` 目录；
2. 重启服务端，首次启动会在 `plugins/VexView-Remake/` 下生成默认配置与示例资源；
3. 在客户端安装对应版本的 VexView-Remake 模组（Fabric / NeoForge）并加入服务器；
4. 按需编辑配置后执行 `/vexreload` 重载。

## 命令

玩家执行以下命令需要 `vexview.admin` 权限或 OP；控制台不受限制。

| 命令 | 说明 |
| --- | --- |
| `/opengui <player> <guifile>` | 为指定玩家打开 `gui/<guifile>.yml` 定义的 GUI |
| `/flowview <player/@all> <time> <text> [keepOpen]` | 发送 FlowView 滚动提示；`text` 中 `_/` 表示空格、`&` 表示颜色代码，`keepOpen` 为 `true/false` |
| `/sendhud <type> <filename> <player/@all> <id> <time> [x] [y]` | 发送 HUD；`type` 为 `image` / `text` / `button`，`time` 单位为 tick，可选相对坐标 `x`、`y` 取值 `0~1` |
| `/removehud <player/@all> <id>` | 按 ID 移除玩家的 HUD |
| `/vexreload` | 重载全部配置与资源索引 |
| `/vexitem <preview\|backimage\|tipheight> <值>` | 修改主手物品：`preview true` 开启预览、`backimage [local]xxx.png` 设置背景图、`tipheight <高度>` 设置提示高度（仅玩家） |
| `/vextag add <world\|player> <tagfile> <目标> <x> <y> <z>` | 为世界或玩家添加 `tag/<tagfile>.yml` 定义的标签（仅玩家） |
| `/vextag remove <world\|player> <tagfile> <目标>` | 移除对应标签（仅玩家） |
| `/vextag list <world\|player> <目标>` | 列出世界或玩家当前的标签（仅玩家） |

## 权限

| 权限节点 | 默认 | 说明 |
| --- | --- | --- |
| `vexview.admin` | OP | 使用管理员命令 |
| `vexview.use` | 所有玩家 | 允许使用 VexView-Remake GUI |

## 配置文件

插件数据目录为 `plugins/VexView-Remake/`：

```text
plugins/VexView-Remake/
├─ vexview.yml          # 全局开关（如 clearhud：切换服务器时清理 HUD）
├─ dataconfig.yml       # MySQL 跨服存储配置与提示消息
├─ verification.yml     # 客户端模组检测：mod_delay（秒）、no_mod_kick、踢出提示文本
├─ scoreboard.yml       # 计分板开关、世界映射、刷新频率与贴图尺寸
├─ announcement.yml     # 进服公告，wait-authme 可等待登录成功后显示
├─ login.yml            # AuthMe 登录与注册界面，支持 split 和 dock 布局
├─ gamemenu.yml         # 自定义 ESC 菜单：开关、名称、公告、官网链接
├─ gui/                 # GUI 定义（gui、x、y、width、high 及引用的组件列表）
├─ image/               # 图片组件定义（url、位置、显示尺寸、hovertext）
├─ gifimage/            # GIF 图片组件定义
├─ text/                # 文本定义（x、y、scale、多行 text）
├─ button/              # 按钮定义（id、name、贴图 url/url2、命令、跳转、网页链接等）
├─ slot/                # 物品槽定义（位置与物品信息）
├─ tag/                 # 标签定义
├─ scoreboard/          # 计分板多页文本定义
└─ inventory/           # 背包扩展样式与刷新间隔
```

资源路径支持 URL 与 `[local]` 前缀（引用客户端内置资源）。示例配置见 `src/main/resources/` 下的同名文件。

## 开发者 API

面向其他插件的编程接口位于 `lk.vexview.api.VexViewAPI`（`openGui`、`sendHUD`、`removeHUD`、`addPlayerTag`、`addWorldTag`、`removePlayerTag`、`removeWorldTag`、`sendFlowView`、`spawnVexEffect`、`addPlayerVexPotion`、`registerScoreBoardGroup`、`addChatChannel`、`sendAnnounceMessage`、`registerInventoryExtra` 等）。`openGui` / `sendHUD` 等渲染操作会自动切回主线程执行，可安全地从异步线程调用。

```java
import lk.vexview.api.VexViewAPI;
import lk.vexview.gui.VexGui;
import lk.vexview.hud.VexTextShow;

import java.util.List;

// 打开配置 GUI
VexViewAPI.openGui(player, "normal");

// 发送文本 HUD（id、x、y、文本行、持续时间 tick）
VexViewAPI.sendHUD(player, new VexTextShow("myhud", 10, 10, List.of("Hello"), 100));

// 按 ID 移除 HUD
VexViewAPI.removeHUD(player, "myhud");

// 使用构建器创建自定义 GUI（url、x、y、width、height）
VexGui gui = new VexGui("[local]gui.png", -1, -1, 240, 158);
VexViewAPI.openGui(player, gui);
```

- 组件构建器位于 `lk.vexview.builders` 与 `lk.vexview.core.perfuilder`。
- 事件监听位于 `lk.vexview.event`，可使用 Bukkit 事件系统注册。
- 底层数据包发送与诊断信息可通过 `lk.vexview.network.PacketSender`（含 `getDiagnostics()`）查看。

## 协议说明

- 插件通道：`vexview:normal`、`vexview:base64`、`vexview:base64hud`、`vexview:chat`。
- 协议 v3 实现了信封编解码、帧分片与重组、Gzip 压缩、速率限制、解压大小限制与握手能力协商，相关实现位于 `lk.vexview.core.protocol.v3`。

## 兼容性说明

用法参考官方 VexView。

论坛地址：<https://www.vexview.top/>

## 开源协议

本项目采用 [MIT License](LICENSE)。
