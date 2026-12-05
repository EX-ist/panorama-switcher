# Panorama Switcher

在标题界面「辅助功能」按钮右侧加一个小按钮，点开后用 [YetAnotherConfigLib (YACL)](https://modrinth.com/mod/yacl) 界面从历代 Minecraft 版本的全景图中选择标题界面背景，也可以使用自己打包的 .zip 全景图。鼠标悬停在某个选项上会显示该全景图第 2 面（`_1` 文件）的缩略图。选择会立即生效并保存，默认使用当前版本（1.21.11）的全景图。

> 本版本只完成构建验证；按项目约定，运行时测试由用户自行进行。

## 功能

- 标题界面「辅助功能」按钮右侧的 20×20 小按钮，按钮文字为「⇆」，带 Tooltip。
- 用 YACL 重写的选择界面：三个分类页签（原版 / 特殊 / 自定义），每个预设是一行带按钮的选项；当前项禁用并显示「已选」，点击其他项立即切换。
- 悬停任一预设行时，YACL 的描述面板会显示缩略图：内置预设从对应全景图的 `<id>_1.png` 在运行时生成 256×256 缓存，当前版本读取自己的 `v1_21_11_1.png`，自定义 zip 从压缩包中提取排序后的第 2 张图并缓存。
- 原版分类 15 个预设：1.21.11、1.21.9、1.21.6、1.21.5、1.21.4、1.21、1.20、1.19、1.18、1.17、1.16、1.15、1.14、1.13、1.8，默认选 1.21.11。
- 特殊分类 10 个预设：24w14potato、25w14craftmine、26w14a、Minecraft Dungeons II、BE 万圣节 2022、BE Preview、BE 万圣节 2021、BE 1.8.0、BE 圣诞节 2017、BE 1.2.0。
- 自定义分类读取游戏目录（版本文件夹，与 `mods`、`config` 同级）下的 `panorama` 文件夹；每个 `.zip` 是一个自定义全景图，显示名为压缩包名去掉 `.zip`。
- 自定义分类顶部有「上传压缩包」按钮，可通过系统文件选择器导入 zip；导入成功后自动选中并回到自定义页签。
- 选择保存在 `config/panorama-switcher.json`，重启和资源重载后依然生效。
- 完整本地化：英文（en_us）与简体中文（zh_cn）；YACL 自身的按钮和提示由 YACL 自带的语言文件本地化。

## 依赖

| 模组 | 是否必需 | 版本 |
| --- | --- | --- |
| Fabric API | 必需 | 0.139.4+1.21.11 或更高 |
| YetAnotherConfigLib (YACL) | **必需** | 3.8.1+1.21.11-fabric 或更高 |
| Mod Menu | 可选 | 17.0.1 或更高 |

不装 YACL 时游戏会在加载阶段提示缺少依赖；不装 Mod Menu 时，标题界面的「⇆」按钮仍可正常打开选择界面，只是模组列表里没有配置按钮。

## 环境

- Minecraft 1.21.11
- Fabric Loader 0.20.1+
- Java 21

## 构建

```powershell
.\gradlew.bat build
```

产物位于 `build/libs/panorama-switcher-1.1.5+1.21.11.jar`。版本号为 1.1.5+1.21.11。

## 打开方式

1. 标题界面「辅助功能」右侧的「⇆」按钮。
2. 安装 Mod Menu 后，在模组列表中找到 Panorama switcher，点击配置按钮。
3. 选择界面默认停留在当前选中预设所在的分类。

## 玩家自定义全景图（.zip）

把 `.zip` 放进 `panorama` 文件夹，重新打开选择界面的「自定义」页签即可看到；也可以点「上传压缩包」，模组会把它复制进 `panorama` 并立即尝试切换。

压缩包要求：

- 正好 **6 张**图片，支持 `.png`、`.jpg`、`.jpeg`；子目录里的图片也可以。
- 六张按完整路径排序后，按原版 `CubeMapTexture` 的面顺序（`_1`、`_3`、`_5`、`_4`、`_0`、`_2`）放进立方体六行，与游戏自带全景图编号一致。
- 六张必须是同尺寸的正方形（例如都是 1024×1024），且每张都能正常解码。
- 压缩包名称就是界面显示名（去掉 `.zip`）；重复上传同名文件会自动加 ` (2)` 后缀。
- 只扫描 `panorama` 第一层，不递归；`__MACOSX` 目录会被忽略。

选中后配置记录 `zip:<压缩包文件名>`。上传的 zip 如果校验失败会被删除，并写入游戏日志；界面不会切换。删除或改名 zip 后，对应项会从列表中消失。

## 悬停缩略图

- 内置预设：从 `textures/panorama/<id>_1.png`（即该全景图第 2 面）在运行时生成 256×256 缩略图，缓存到 `config/panorama-switcher/thumbnails/builtin_<id>_1.png`。不再单独打包 `textures/thumbnails`。
- 当前版本 1.21.11：读取 `textures/panorama/v1_21_11_1.png`。
- 自定义 zip：`PanoramaThumbnails.customPath` 从 zip 中按排序取第 2 张图，缓存到 `config/panorama-switcher/thumbnails/<压缩包名>_<hash>.png`；zip 更新（修改时间变新）后重新提取。
- 缩略图只在 YACL 描述面板中按需加载；内置图首次悬停时解码并缓存，之后直接复用。替换 `textures/panorama/*_1.png` 后，删除 `config/panorama-switcher/thumbnails` 再进游戏即可刷新。

## 内置全景图的素材

每个内置预设对应 6 张立方体贴图，文件位于：

```
src/main/resources/assets/panorama-switcher/textures/panorama/<预设 id>_0.png ... <预设 id>_5.png
```

文件编号与游戏自带 `panorama_0.png` … `panorama_5.png` 一一对应，模组内部按原版 `CubeMapTexture` 的面顺序堆叠。多数为 1024×1024，1.8 为 256×256，BE 1.2.0 与 BE Christmas 2017 为 1080×1080。

一套六张必须是同尺寸正方形，否则原版 `CubeMapTexture` 会拒绝加载；模组在切换前会读取 PNG 头校验，校验不通过时不会切换、不会写配置。

`v1_21_11`（当前版本）使用自己的六张图片；其余 14 个原版版本也各有一套图片。26.x 的图片保留在本分支资源中，但没有列入预设。

> 内置图片来自 Minecraft Wiki 的标题界面全景图（`JE_<版本>_panorama_<n>.png`），由项目作者下载后按预设 id 重命名；1.16 与特殊分类的图片同样由作者提供。已知缺口：wiki 上没有 `JE_1.21`，1.21 预设使用 `BE_1.21.0_Panorama_*`（基岩版）；`JE_1.18_panorama_5.png`（底面）缺失，该面暂用生成的黄昏草地占位图顶替（1024×1024，与其余五面同尺寸）。特殊分类的源文件名形如 `BE_Halloween_2022_panorama_<n>.png`，Minecraft Dungeons II 对应 `Panorama_alternate_<n>.png`。注意下载到的图必须是真正的 PNG；`BE_Halloween_2022` 的原始文件是扩展名为 .png 的 JPEG，已重新编码。自行替换时请先确认文件头是 `89 50 4E 47`。

## 分类

- 分类由 `PanoramaCategory` 枚举定义（`VANILLA`、`SPECIAL`、`CUSTOM`），每个预设记录都带分类。
- 选择界面按分类生成三个 YACL `ConfigCategory`，页签显示 `panorama-switcher.category.*`。

## 添加新预设

1. 在 `PanoramaPresets.ALL` 中加一行：原版用 `create("v1_xx")`，特殊用 `special("xx")`；当前版本请复用 `CURRENT`（当前指向 `v1_21_11` 的纹理）。
2. 放入对应的 6 张 `<id>_*.png` 到 `textures/panorama/`；悬停缩略图会自动取其中的 `<id>_1.png`，不需要额外生成。
3. 在 `en_us.json` / `zh_cn.json` 添加 `panorama-switcher.preset.<id>`。
4. 如果新增自定义分类之外的新页签，还需要在 `PanoramaCategory` 和 `PanoramaSelectScreen.buildCategory` 中同步。

## 本地化键

| 键 | 用途 |
| --- | --- |
| `panorama-switcher.button.tooltip` | 标题界面小按钮 Tooltip |
| `panorama-switcher.screen.title` | 选择界面标题 |
| `panorama-switcher.screen.switch` | 未选中项的按钮文字 |
| `panorama-switcher.screen.current` | 当前项的按钮文字（已选） |
| `panorama-switcher.screen.preview` | 悬停描述文字 |
| `panorama-switcher.screen.upload` | 上传压缩包按钮 |
| `panorama-switcher.screen.upload_title` | 文件选择对话框标题 |
| `panorama-switcher.screen.upload_hint` | 上传按钮的描述 |
| `panorama-switcher.screen.custom_empty` | 自定义分类为空时的提示 |
| `panorama-switcher.category.vanilla` / `.special` / `.custom` | 三个页签名称 |
| `panorama-switcher.preset.<id>` | 各预设名称 |

## 实现要点

- `TitleScreenMixin` 在 `TitleScreen.init` 末尾找「辅助功能」图标按钮，在它右侧 4px 处加入「⇆」按钮；找不到时退回「选项」按钮左侧。
- `PanoramaSelectScreen` 继承 YACL 的 `YACLScreen`：`create(parent)` 用 `YetAnotherConfigLib.createBuilder()` 构建三个 `ConfigCategory`，每个预设一个 `ButtonOption`；悬停描述由 `OptionDescription.image(...)` 提供。
- 选择后调用 `PanoramaManager.select`，保存配置并用 `TextureManager.registerAndLoad` 替换原版全景图纹理槽；`CubeMap` 每帧按槽位取纹理，因此立即生效。
- `CubeMapTextureMixin` 在纹理（重新）加载时返回所选预设的六张图，因此资源重载、切换语言、修改视频设置后选择依然生效；若预设纹理恰好就是原版槽位则跳过替换，避免自我递归。
- 自定义全景图由 `ZipCubeMapTexture` 实现：重写 `loadContents`，按排序读六张图并用 `NativeImage.copyRect` 纵向拼成 6 倍高立方体贴图，再注册到原版槽位。
- `PanoramaModMenu` 实现 Mod Menu 的 `ModMenuApi`，`getModConfigScreenFactory()` 返回 `PanoramaSelectScreen::create`；`fabric.mod.json` 的 `modmenu` entrypoint 指向它。
- 依赖声明：`fabric.mod.json` 的 `depends` 包含 `yet_another_config_lib_v3 >=3.8.1`，`recommends` 包含 `modmenu >=17.0.1`。
