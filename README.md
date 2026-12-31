# VexView-Remake · MOD-客户端模组

VexView-Remake 的客户端模组，同时支持 **Fabric** 与 **NeoForge** 两个加载器。需配合 **VexView-Remake 服务端插件（Spigot / Paper / Arclight 1.21.1）** 使用，负责接收服务端指令并渲染 GUI、HUD、标签、计分板、特效、物品等客户端内容。插件通过 Minecraft 插件通道与客户端模组通信，当前协议版本为 **v3（3.0）**，支持握手协商与分帧传输。

## 功能概览

- **GUI**：渲染服务端下发的自定义界面，支持图片 / Base64 图片 / GIF、文本、文本域、输入框、复选框、按钮、可点击按钮、物品槽、滚动列表、实体绘制、玩家绘制、拆分图片、悬停文本等组件，以及动态更新。
- **RGB 渐变文字**：支持多色渐变，可用于 GUI 文本、按钮和计分板。
- **HUD**：图片 / 文本 / 按钮 HUD 渲染，支持定时显示与按 ID 移除；可通过 HUD 操作键呼出光标点击 HUD 按钮。可单独隐藏原版 HUD 元素（生命值、经验条、饥饿值、氧气值、Boss 血条、快捷栏、护甲值）。
- **标签（Tag）**：玩家标签与世界标签渲染。
- **计分板**：自定义计分板显示，支持按键切换显示 / 隐藏。
- **自定义游戏菜单**：服务端下发的 ESC 菜单内容。
- **聊天与提示**：自定义聊天频道、公告消息、FlowView 滚动提示、Guide 引导界面。
- **特效与药水**：闪电特效与客户端药水效果渲染。
- **登录与公告**：AuthMe 登录、注册界面和进服公告。
- **背包扩展**：服务端下发的背包扩展界面渲染。
- **按键转发**：在联机游戏中转发可打印按键的按下和释放事件。
- **资源加载**：支持本地 `vexview/` 目录资源与远程资源，异步加载、带缓存与尺寸限制。
- **多语言**：内置简体中文（`zh_cn`）与英文（`en_us`）按键与界面文本。

## RGB 渐变文字支持

用 `<gradient>` 标签为一段文字设置渐变。颜色按从左到右的顺序排列，每个色标使用 `#RRGGBB` 格式。下例中，“欢迎来到服务器”从橙色经粉色过渡到蓝色。

```text
<gradient:#FF8800:#FF5599:#00AAFF>欢迎来到服务器</gradient>
```

客户端按字符渲染渐变，支持在同一行使用多个独立的渐变片段，也可以搭配原版格式码（如 `§l` 加粗）。渐变标签不能嵌套。

## 构建

Windows：

```bash
gradlew.bat build
```

Linux / macOS：

```bash
./gradlew build
```

产物位于各平台模块的 `build/libs/`：

- Fabric：`fabric/build/libs/VexView-Remake-fabric-x.x.x.jar`
- NeoForge：`neoforge/build/libs/VexView-Remake-neoforge-x.x.x.jar`

## 本地开发运行

```bash
gradlew.bat :fabric:runClient
gradlew.bat :neoforge:runClient
```


## 安装

1. 客户端安装对应加载器：Fabric Loader + Fabric API，或 NeoForge（版本满足上表要求）；
2. 将对应平台的 jar 放入客户端 `mods/` 目录（只需安装与当前加载器匹配的那个）；
3. 服务端放入 VexView-Remake 插件并完成配置；
4. 启动客户端加入服务器，模组会自动接收并处理服务端下发的数据。

## 按键

按键均可在游戏「选项 → 控制」的 **VexView-Remake** 分类中修改。

| 按键 | 绑定键名 | 默认值 | 说明 |
| --- | --- | --- | --- |
| 切换记分板 | `key.vexview.scoreboard` | `N` | 显示 / 隐藏自定义计分板 |
| 操作 HUD 按钮 | `key.vexview.cursor` | 未绑定 | 呼出 HUD 光标以点击 HUD 按钮 |

## 本地资源

- `[local]` 前缀引用游戏目录下 `vexview/` 目录的相对路径，例如 `[local]gui.png` 对应 `<游戏目录>/vexview/gui.png`；首次运行会在游戏目录创建 `vexview/` 目录。
- 也支持 `http://` / `https://` 远程资源，异步下载并缓存。出于安全考虑：
  - 远程资源默认仅允许白名单域名，可通过 JVM 参数 `-Dvexview.resource.domains=example.com,cdn.example.com` 配置（默认不配置任何域名，即不加载远程资源）；
  - 默认仅允许 HTTPS，如需 HTTP 请加 `-Dvexview.resource.allowHttp=true`；
  - 限制：单文件最大 8 MiB、图片最大 4096×4096、GIF 最多 64 帧、最多 2 次重定向，并会拒绝回环 / 内网 / 链路本地等地址。

## 协议说明

- 插件通道：`vexview:normal`、`vexview:base64`、`vexview:base64hud`、`vexview:chat`。
- 协议 v3 实现了信封编解码、帧分片与重组、Gzip 压缩、解压大小限制与握手能力协商，相关实现位于 `common` 模块的 `lk.vexview.core.protocol.v3`。
- NeoForge 侧以可选（`optional`）、版本 `3.0.0` 的方式注册 payload 处理器，以兼容由服务端插件注册通道的场景；Fabric 侧同时注册 C2S 与 S2C。
- 客户端会向服务端上报模组版本与 GUI 缩放后的窗口尺寸，服务端可据此完成模组检测与界面布局。

## 兼容性说明

用法参考官方 VexView。

论坛地址：<https://www.vexview.top/>

## 开源协议

本项目采用 [MIT License](LICENSE)。
