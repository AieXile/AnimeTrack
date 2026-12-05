<p align="center">
  <img src="assets/banner.png" alt="AnimeTrack — 遵循 Material Design 3 的安卓追番记录与播放工具，看过的，都记得。" width="100%">
</p>

<p align="center">
  <img src="https://api.visitorbadge.io/api/visitors?path=AieXile%2FAnimeTrack&label=Visitors&countColor=%23263759" alt="Visitors">
</p>
<p align="center">
  <img src="https://img.shields.io/github/stars/AieXile/AnimeTrack?style=flat&logo=github&label=Stars&color=yellow" alt="Stars">
  <img src="https://img.shields.io/github/v/release/AieXile/AnimeTrack?style=flat&logo=github&label=Version&color=blue" alt="Version">
  <img src="https://img.shields.io/badge/platform-Android%208.0%2B-brightgreen?style=flat&logo=android&logoColor=white" alt="Platform">
  <img src="https://img.shields.io/badge/license-Apache--2.0-lightgrey?style=flat&logo=apache&logoColor=lightgrey" alt="License">
</p>
<p align="center">
  <a href="https://qun.qq.com/universal-share/share?ac=1&authKey=ToBlat%2BYBVr8R8J4kRqz5dZrwO08fUn1zJ47jsHDUmn04oxTLfipUhzDJNijY%2F3P&busi_data=eyJncm91cENvZGUiOiI5NTEwNTkxNzgiLCJ0b2tlbiI6IlgwRENkOGxubGFFOVd2cHZyRXNyQWsyU3VNb05DZ3ltNXpmUlg5T1NhQlh4emNoSDU1YnhWOWtUT2tFd1JLYlMiLCJ1aW4iOiIxMjE5NTc2NDA4In0%3D&data=f0HExdxeoQoLo-3m3KP-nlq9fIdMzKA3V5heiCbyagsnJqZRpLtjMq0yZ4W7BFNzDW9f17-YL24xP87SezjzCQ&svctype=4&tempid=h5_group_info"><img src="https://img.shields.io/badge/QQ-加入-blue?style=flat" alt="QQ Group"></a>
  <a href="https://t.me/AnimeTrackovo"><img src="https://img.shields.io/badge/TG-加入-2CA5E0?style=flat" alt="Telegram Group"></a>
</p>

<p align="center">
  <a href="README.en.md">English</a> |
  <a href="README.ja.md">日本語</a>
</p>

AnimeTrack 是一款围绕“看过什么”和“何时观看”设计的安卓开源追番工具，遵循 Material Design 3，提供从搜索、标记、收藏、播放到回顾的完整流程。

- **多源搜索与精细记录** – 通过 Bangumi 或 TMDB 搜索动画，支持跨关键词批量添加，快速标记「想看」「在看」「已看」并自动记录完成时间，也可用自定义收藏夹自由整理。
- **内置播放与进度联动** – 内置播放器现已正式开放，支持本地视频自动扫描归档、WebDAV 番剧库、网页直链与规则解析，亦可一键跳转外部播放器；看完正片自动推进追番进度。
- **时间线、看板与桌面组件** – 所有已看记录按月汇聚成时间线；连载作品在看板中按星期呈现，内置本季每日放送一览，还可将今日放送、在看进度和追番统计直接放到手机桌面。
- **多端数据同步与备份** – 支持自有账号、Bangumi、Bilibili、WebDAV（JSON / 完整 ZIP）以及 Markdown 导入导出，云端备份、换机迁移、跨设备无缝衔接，数据永远随身。

---

<h2 align="center">亮点一览</h2>

<table align="center" width="100%">
  <tr>
    <td><b>双源搜索 & 批量添加</b> – Bangumi + TMDB 自动匹配，跨源多选入库</td>
    <td><b>内置播放器</b> – 本地归档 / WebDAV 番剧库 / 网页解析，看完自动记进度</td>
  </tr>
  <tr>
    <td><b>追番看板 & 每日放送</b> – 本季新番一览 + 桌面小组件每日同步</td>
    <td><b>自定义收藏夹</b> – 替换封面、拖拽排序、双指捏合收起</td>
  </tr>
  <tr>
    <td><b>多端同步 & 备份</b> – 自有账号 / Bangumi / B站 / WebDAV / Markdown</td>
    <td><b>多季系列堆叠</b> – Bangumi 关系链 + 季数识别，滑卡切换各季</td>
  </tr>
  <tr>
    <td><b>三档界面材质</b> – 标准 / 高级模糊 / 液态玻璃 + 莫奈取色与本机字体</td>
    <td><b>手机与平板适配</b> – 大屏双栏 Pane 布局，网格随宽度自适应</td>
  </tr>
</table>

---

<h2 align="center">主要功能</h2>

<details>
<summary><b>点击展开完整功能列表</b></summary>

### 追番与收藏

- **双数据源搜索与自动关联** – 支持 Bangumi、TMDB 双数据源搜索，自动拉取封面、集数、开播日期等资料。进入未关联 TMDB 的详情页时可按标题精确自动关联，也支持手动添加或按数据源单独重新匹配。
- **批量添加番剧** – 在添加页开启批量模式后，切换关键词或 Bangumi / TMDB 来源仍保留已选作品，一键统一入库并自动跳过已存在条目，未开播作品自动归入「想看」。
- **多状态管理与卡片定制** – 将番剧归类为「想看」「在看」「已看」，记录当前集数、0.5 步进五星评分、备注与完成时间。主页支持列表/网格视图、搜索、首字母拼音排序、置顶与长按快捷操作，卡片左右信息槽位及封面底部圆角均可自定义。
- **多季合集堆叠** – 优先基于 Bangumi 前传、续集关系链并结合标题季号自动归组，以卡片堆叠形式展示同系列多季作品。左右滑动即可切换各季并查看当前进度，避免同名作品与外传误合并。
- **自定义收藏夹** – 在收藏页创建多个收藏夹、更换封面，拖拽调整收藏夹与夹内番剧顺序，单部作品可加入多个收藏夹。点开后可双指捏合收起；移出或删除收藏夹时，作品仍保留在「全部收藏」。
- **时间线回顾** – 按时间顺序与月份回顾自己何时看完了哪部动画，轻松串联起完整的补番轨迹。
- **追番看板与每日放送** – 已追连载按星期分组展示今日更新，一键直达详情；看板内置本季「每日放送」一览，点击可预览封面、简介与话数并直接加入「想看」。
- **桌面小组件** – 提供「今日放送」「在看」「追番统计」三款可自由缩放（2×2 至 4×5）的桌面组件，每日自动同步刷新在追剧集进度，也支持手动刷新与点击直达详情。

### 视频播放与媒体库

- **统一媒体库与继续观看** – 内置播放器自 v1.0.0 正式开放，可按本地、WebDAV、网页筛选与集中浏览各季剧集，支持将网页番剧加入媒体库，并从「继续观看」无缝续播。
- **本地视频自动扫描与归档** – 授权本地视频目录后在后台自动识别番名、季数与集数，结合 NFO、`bangumi.ini` 及 Bangumi / TMDB 资料归档。支持增量重扫、整组确认、手动纠偏关联以及隐藏/恢复本地视频。
- **WebDAV 番剧库** – 播放服务器配置独立于数据备份（密码加密存储），支持测试连接、按服务器原目录浏览或扫描为按番剧排列的媒体库，记住上次目录与滚动位置，支持续播及同目录连播与字幕匹配。
- **网页直链与规则解析** – 支持 MP4、HLS（M3U8）、DASH 等视频直链及兼容网页的剧集与线路解析；支持内置规则按番名搜索，也可导入、管理兼容的 Kazumi HTML / API 规则。
- **完整播放控制** – 竖屏可边看边选集，全屏按视频宽高比选择方向并保持常亮；支持快进快退、亮度和音量手势、长按倍速、画面比例、硬件解码与画中画；支持清晰度与音轨切换、同目录自动匹配字幕及手动载入本地外挂字幕。
- **追番进度自动联动** – 开启「看完后更新追番进度」后，已确认关联且集数明确的正片按有效观看时长自动判定完成，仅按连续看完的集数推进进度，跳过集数不会误标。
- **外部播放器跳转** – 在「设置 → 功能」开启详情页播放按钮后，除内置播放器外也可一键跳转 Animeko、哔哩哔哩（自动匹配并直达对应分集）等外部应用，或通过 `anime-play://` 协议唤起兼容播放器。

### 同步与备份

- **AnimeTrack 账号同步** – 支持用户名或邮箱登录自有后端，追番记录云端双向实时同步，跨设备保持一致；账号页支持头像上传、登录设备管理、密码与邮箱管理。
- **Bangumi 同步** – 双向同步 Bangumi 收藏状态与观看进度，可将本地记录推送至 Bangumi，也可拉取云端标记合并到本地，避免重复维护。
- **Bilibili 同步** – 登录 B 站账号一键拉取追番列表，支持选择性导入封面、集数、状态等信息并合并到本地。
- **WebDAV 备份与恢复** – 支持手动或定时备份至坚果云、Nextcloud 等自建网盘，提供 JSON（含收藏夹与自定义封面）和完整 ZIP（含番剧封面）两种备份格式，恢复时支持覆盖与合并两种模式。
- **Markdown 导入 / 导出** – 支持从 **Markdown 文件或粘贴文本** 批量导入状态、集数、完成日期与备注（兼容中英双语关键词），也可按时间线导出可读的 Markdown 清单，方便备份或迁移。
- **数据补全与重复清理** – 数据管理页支持为缺少封面或简介的番剧重新匹配资料，并支持扫描清理未绑定 Bangumi 的同标题重复番剧（默认保留含用户数据的卡片并移交同步身份）。

### 外观、个性化与实用工具

- **三档界面材质** – 提供「标准 / 高级模糊 / 液态玻璃」三档界面风格，统一作用于顶栏、悬浮胶囊与悬浮按钮，顶栏支持独立圆角与玻璃材质开关。
- **莫奈取色与主题配色** – 支持跟随系统壁纸动态配色的「莫奈取色」（Android 12+），内置晨雾蓝、湖水青、苔青绿、落日橘、雾霭紫、蔷薇粉、黑白简洁七套配色预设，以及「增强（纯黑 OLED）/ 标准 / 柔和 / 高对比」四档深色模式。
- **本机字体管理** – 列出并预览本机已安装字体，支持导入 `.ttf` / `.otf` / `.ttc` 自定义字体文件，所选字体同步应用于分享卡片。
- **可定制导航栏与引导** – 提供传统沉底与悬浮胶囊两种导航栏样式，支持导航栏左右滑动切页、自定义显示栏目、图标文字与欢迎语动效；首次启动引导支持边选边预览。
- **手机与平板适配** – 基于 Jetpack Compose 与 Material Design 3 构建，主页网格随屏幕宽度自适应，平板大屏支持双栏 Pane 同时浏览列表与番剧详情或设置。
- **封面编辑与分享卡片** – 详情页支持搜索在线封面、相册替换、保存本地，也可生成包含封面、标题、评分与进度的番剧分享卡片一键分享。
- **数据统计、代理与公告** – 按日 / 月 / 年统计应用使用时长与添加、完结数量；内置 Bangumi 镜像数据源（含封面转发）与全局 HTTP 代理；支持设置项搜索直达、历史公告随时重看、公告投票以及版本更新检查。

</details>

---

<h2 align="center">应用截图</h2>

<h3 align="center">主要界面</h3>
<table align="center" width="100%">
  <tr>
    <td width="50%" align="center">
      <a href="assets/readme/home.jpg"><img src="assets/readme/home.jpg" width="280" alt="追番主页"></a>
      <br><b>追番主页</b>
    </td>
    <td width="50%" align="center">
      <a href="assets/readme/favorites.jpg"><img src="assets/readme/favorites.jpg" width="280" alt="收藏夹"></a>
      <br><b>收藏夹</b>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <a href="assets/readme/weekly-board.jpg"><img src="assets/readme/weekly-board.jpg" width="280" alt="每周放送"></a>
      <br><b>每周放送</b>
    </td>
    <td width="50%" align="center">
      <a href="assets/readme/player.jpg"><img src="assets/readme/player.jpg" width="280" alt="内置播放器与选集"></a>
      <br><b>内置播放器</b>
    </td>
  </tr>
</table>

<h3 align="center">更多细节</h3>
<table align="center" width="100%">
  <tr>
    <td width="33%" align="center">
      <a href="assets/readme/settings.jpg"><img src="assets/readme/settings.jpg" width="235" alt="设置与个性化"></a>
      <br><b>设置与个性化</b>
    </td>
    <td width="33%" align="center">
      <a href="assets/readme/data-management.jpg"><img src="assets/readme/data-management.jpg" width="235" alt="数据管理"></a>
      <br><b>数据管理</b>
    </td>
    <td width="33%" align="center">
      <a href="assets/readme/account.jpg"><img src="assets/readme/account.jpg" width="235" alt="AnimeTrack 账号"></a>
      <br><b>AnimeTrack 账号</b>
    </td>
  </tr>
</table>

<h3 align="center">平板大屏适配</h3>
<table align="center" width="100%">
  <tr>
    <td width="50%" align="center">
      <a href="update/screenshots/tablet_home.png"><img src="update/screenshots/tablet_home.png" width="380" alt="平板番剧库"></a>
      <br><b>平板番剧库</b>
    </td>
    <td width="50%" align="center">
      <a href="update/screenshots/tablet_detail_pane.png"><img src="update/screenshots/tablet_detail_pane.png" width="380" alt="平板详情双栏"></a>
      <br><b>平板详情双栏</b>
    </td>
  </tr>
</table>

---

<h2 align="center">未来规划</h2>

- [x] **Bangumi 账号同步** – 登录后双向同步云端收藏与观看进度，避免数据丢失。
- [x] **观看记录导出为 MD** – 将本地记录按时间线导出为可读的 Markdown 文件，方便备份或分享。
- [x] **平板适配** – 平板端双栏 Pane 布局适配，列表网格自适应，FAB 布局重构。
- [x] **三档界面材质与液态玻璃** – 支持标准、高级模糊与液态玻璃视觉效果。
- [x] **主界面多季卡片堆叠** – 基于 Bangumi 关系链与季数规则归组，滑卡切换各季。
- [x] **自定义收藏夹与桌面组件** – 多收藏夹自由分组排序，桌面直达今日放送、在看进度与追番统计。
- [x] **本地播放与自动记录** – 内置播放器正式上线，支持本地、WebDAV 与网页规则播放，看完自动推进追番进度。
- [ ] **时间线报表** – 基于观看历史自动生成周报、月报或年报，以图表呈现追番趋势。
- [ ] **网页与 App 多端同步** – 提供 Web 端访问能力，实现网页与 App 数据实时同步，跨设备无缝衔接。

---

<h2 align="center">快速开始</h2>

### 环境要求

**Android 8.0（API 26）** 及以上设备

> 高级模糊、液态玻璃与莫奈动态取色需要 **Android 12（API 31）** 及以上系统版本支持

### 安装

前往 [Releases 页面](https://github.com/AieXile/AnimeTrack/releases/latest) 展开 **Assets**，按设备架构下载对应 APK 直接安装（已安装 GitHub 正式版的用户可直接覆盖升级）：

| 安装包 | 适用设备 |
| --- | --- |
| `-v8a.apk` | 大多数新款 Android 手机和平板（推荐） |
| `-v7a.apk` | 32 位 ARM 设备 |
| `-universal.apk` | 通用包，不确定设备架构时选择 |

> 使用过程中如遇问题欢迎提交 [Issue](https://github.com/AieXile/AnimeTrack/issues)。

---

<h2 align="center">开放协议：anime-play://</h2>

AnimeTrack 发起了 [番剧播放跳转开放协议](docs/ANIME_PLAY_LINK_PROTOCOL.md) —— 一套任何追番/播放类应用均可自由实现的开放规范：

```text
anime-play://subject/{bangumiSubjectId}?ep={集数}&ep_id={Bangumi集数ID}&title={标题}&src={发送方标识}&callback={进度回传地址}
```

- **一键跳转播放** – 管理类应用（发送方）通过上述 URI 即可唤起任意播放类应用（接收方）并直达指定集数，免去手动搜索、翻找集数的繁琐；
- **进度回传联动** – 播放方看完一集后通过 `callback` 地址回传进度，管理端进度自动更新，两端数据双向打通；
- **零门槛接入** – 纯本地 URL Scheme，不依赖任何服务端；以 Bangumi 条目 ID 为全局主键，各方无需维护私有映射表；未知参数一律忽略，渐进兼容。

AnimeTrack 已作为发送方实现该协议（详情页一键唤起外部播放器）。如果你正在开发番剧播放器或其他追番管理应用，**欢迎积极适配**——无论是作为发送方还是接收方，参照[完整协议文档](docs/ANIME_PLAY_LINK_PROTOCOL.md)中的适配指南即可快速接入，实现了也欢迎补充到协议文档的生态列表中。

---

<h2 align="center">参与贡献</h2>

欢迎通过 [Issue](https://github.com/AieXile/AnimeTrack/issues) 报告问题或提出建议，也欢迎 Fork 项目并提交 PR。

源码基于 Kotlin、Jetpack Compose、Material 3 与 Media3 构建（需要 JDK 21 与 Android SDK Platform 37.1），可通过 `./gradlew :app:assembleDebug`（Windows 使用 `.\gradlew.bat :app:assembleDebug`）自行编译。

如果你喜欢这个项目，请给我们一个 Star 支持一下！

---

<h2 align="center">许可证</h2>

本项目基于 [Apache License 2.0](LICENSE) 开源。文件名解析使用的 kotlin-anitomy 源码遵循 [MPL 2.0](app/src/main/assets/kotlin-anitomy-NOTICE.txt)，部分网页规则的来源与授权说明见 [KazumiRules-NOTICE](app/src/main/assets/websource/KazumiRules-NOTICE.txt)。
