<p align="center">
  <img src="assets/banner_en.png" alt="AnimeTrack — An Android anime tracking & playback tool following Material Design 3. Remember what you've watched." width="100%">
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
  <a href="https://qun.qq.com/universal-share/share?ac=1&authKey=ToBlat%2BYBVr8R8J4kRqz5dZrwO08fUn1zJ47jsHDUmn04oxTLfipUhzDJNijY%2F3P&busi_data=eyJncm91cENvZGUiOiI5NTEwNTkxNzgiLCJ0b2tlbiI6IlgwRENkOGxubGFFOVd2cHZyRXNyQWsyU3VNb05DZ3ltNXpmUlg5T1NhQlh4emNoSDU1YnhWOWtUT2tFd1JLYlMiLCJ1aW4iOiIxMjE5NTc2NDA4In0%3D&data=f0HExdxeoQoLo-3m3KP-nlq9fIdMzKA3V5heiCbyagsnJqZRpLtjMq0yZ4W7BFNzDW9f17-YL24xP87SezjzCQ&svctype=4&tempid=h5_group_info"><img src="https://img.shields.io/badge/QQ-Join-blue?style=flat" alt="QQ Group"></a>
  <a href="https://t.me/AnimeTrackovo"><img src="https://img.shields.io/badge/TG-Join-2CA5E0?style=flat" alt="Telegram Group"></a>
</p>

<p align="center">
  <a href="README.md">中文</a> |
  <a href="README.ja.md">日本語</a>
</p>

AnimeTrack is an open-source Android anime tracking app built around "what you've watched" and "when you watched it", following Material Design 3 with a complete workflow from search, marking, collections, and playback to retrospective review.

- **Multi-source search & rich tracking** – Search anime via Bangumi or TMDB, batch-add across keywords and sources, mark titles as "Wish to Watch", "Watching", or "Watched" with automatic completion timestamps, and organize favorites into custom collections.
- **Built-in player & progress sync** – Now officially available since v1.0.0: scan and archive local video folders, browse WebDAV libraries, play direct streams or rule-parsed web sources, or jump to external players—automatically advancing your tracking progress as you finish episodes.
- **Timeline, board & home widgets** – Review completed anime by month on your timeline, track weekly airing schedules and the current season's daily broadcast board, and pin Today's Airing, Watching, and Stats widgets to your home screen.
- **Multi-device sync & backup** – Sync via your AnimeTrack account, Bangumi, Bilibili, WebDAV (JSON / full ZIP), or Markdown import/export for effortless cloud backup and cross-device migration.

---

<h2 align="center">Highlights</h2>

<table align="center" width="100%">
  <tr>
    <td><b>Dual-source & batch add</b> – Bangumi + TMDB matching, multi-select across queries</td>
    <td><b>Built-in player</b> – Local archive / WebDAV / web rules with auto progress updates</td>
  </tr>
  <tr>
    <td><b>Weekly board & daily schedule</b> – Seasonal lineup + home screen widgets</td>
    <td><b>Custom collections</b> – Custom covers, drag-to-reorder, pinch-to-close</td>
  </tr>
  <tr>
    <td><b>Multi-device sync & backup</b> – Account / Bangumi / Bilibili / WebDAV / Markdown</td>
    <td><b>Multi-season stacking</b> – Bangumi relations + season detection with card swiping</td>
  </tr>
  <tr>
    <td><b>Three surface materials</b> – Standard / Advanced Blur / Liquid Glass + Monet & local fonts</td>
    <td><b>Phone & tablet layouts</b> – Adaptive grids and dual-pane tablet support</td>
  </tr>
</table>

---

<h2 align="center">Features</h2>

<details>
<summary><b>Click to expand full feature list</b></summary>

### Tracking & Collections

- **Dual-source search & auto-matching** – Search via Bangumi and TMDB to fetch covers, episode counts, and air dates automatically. Opening an unlinked detail page auto-matches TMDB by exact title; manual creation and per-source rematching are also supported.
- **Batch add anime** – Toggle batch mode on the Add screen to keep your selection across different keywords and Bangumi / TMDB sources, saving everything at once while skipping duplicates and sorting unreleased titles into "Wish to Watch".
- **Status tracking & card customization** – Organize anime into "Wish to Watch", "Watching", and "Watched" with episode progress, 0.5-step 5-star ratings, notes, and completion dates. Supports list/grid views, search, alphabetical sorting, pinning, long-press quick actions, customizable card metadata slots, and optional bottom cover corners.
- **Multi-season card stacking** – Groups multi-season franchises primarily via Bangumi prequel/sequel relations and season numbering rules, displaying them as swipeable stacked cards while avoiding false merges of spin-offs or same-name titles.
- **Custom collections** – Create multiple favorite folders with custom covers, drag-and-drop reordering for folders and items, and multi-folder membership. Pinch inward to close a folder; removing or deleting a folder keeps titles in "All Favorites".
- **Timeline review** – Browse completed anime chronologically by month to revisit your watch history.
- **Tracking board & seasonal daily broadcast** – View your ongoing series grouped by weekday with one-tap access to details, plus a built-in seasonal "Daily Broadcast" view to preview synopses and add new shows to "Wish to Watch".
- **Home screen widgets** – Three resizable widgets (2×2 to 4×5) for "Today's Airing", "Watching", and "Watch Stats", with daily automatic updates, manual refresh, and deep links to details.

### Video Playback & Media Library

- **Unified media library & continue watching** – Filter and browse seasons and episodes across Local, WebDAV, and Web sources, add web anime to your library, and resume directly from "Continue Watching".
- **Local video scanning & archiving** – Grant access to local folders to scan and identify titles, seasons, and episode numbers in the background using NFO, `bangumi.ini`, and Bangumi / TMDB metadata. Supports incremental rescans, batch confirmation, manual match correction, and hiding/restoring files.
- **WebDAV anime library** – Separate playback server configuration from data backup (credentials stored encrypted). Test connections, browse raw directories or scan into a structured library, remember last folder/scroll position, and enjoy resume playback with same-directory subtitle & next-episode matching.
- **Direct web links & rule parsing** – Play MP4, HLS (M3U8), and DASH streams or parse episodes and sources from compatible pages; search by title using built-in rules or import and manage compatible Kazumi HTML / API rules.
- **Full playback controls** – Portrait episode picker, aspect-ratio-aware fullscreen orientation with keep-screen-on, seek/brightness/volume gestures, long-press speed boost, aspect ratio modes, hardware decoding, picture-in-picture, quality/audio track switching, same-folder subtitle matching, and manual external subtitle loading.
- **Automatic progress sync** – When "Update tracking progress after finishing" is enabled, confirmed main episodes automatically count as watched based on effective playback time and advance consecutive completed episodes without falsely marking skipped ones.
- **External player launch** – Enable the detail-page play button in **Settings → Features** to launch external apps like Animeko or Bilibili (direct episode matching), or any compatible player supporting the `anime-play://` protocol.

### Sync & Backup

- **AnimeTrack account sync** – Sign in with username or email to sync tracking records in real time across devices, with avatar upload, device session management, password, and email settings.
- **Bangumi sync** – Two-way sync of Bangumi collection statuses and episode progress so local and cloud records stay aligned.
- **Bilibili sync** – Sign in to your Bilibili account and selectively import your anime list with covers, episode counts, and watch statuses.
- **WebDAV backup & restore** – Manual or scheduled backups to Jianguoyun, Nextcloud, or self-hosted WebDAV servers in JSON (including collections and custom covers) or full ZIP (including anime covers) format, with overwrite or merge restore modes.
- **Markdown import / export** – Batch import statuses, episode counts, completion dates, and notes from Markdown files or pasted text (recognizing both Chinese and English keywords), or export your library as a readable timeline Markdown file.
- **Metadata repair & duplicate cleanup** – Batch-rematch entries missing covers or synopses, and scan/clean duplicate same-title entries not linked to Bangumi (preserving cards with user data and transferring sync identities).

### Appearance, Personalization & Tools

- **Three surface materials** – Choose between Standard, Advanced Blur, and Liquid Glass across the top bar, floating capsule, and floating action buttons, with independent top-bar corner and glass toggles.
- **Monet dynamic colors & themes** – Wallpaper-based Monet dynamic theming (Android 12+), seven curated color presets, and four dark mode styles (AMOLED Pure Black / Standard / Soft / High Contrast).
- **Local & custom fonts** – Browse and preview installed system fonts or import `.ttf` / `.otf` / `.ttc` font files, automatically applied to share cards as well.
- **Customizable navigation & onboarding** – Switch between classic docked and floating capsule navigation bars with swipe-to-switch gestures, customizable tabs, icons, and greeting animations, plus a live-preview onboarding wizard.
- **Phone & tablet layouts** – Built with Jetpack Compose and Material Design 3, featuring width-adaptive home grids and dual-pane detail and settings layouts on tablets.
- **Cover editor & share cards** – Search covers online, replace from gallery, save locally, or generate stylish share cards with cover, title, rating, and progress.
- **Statistics, proxy & announcements** – Daily/monthly/yearly usage and completion stats, built-in Bangumi mirror (with cover proxying) and global HTTP proxy, searchable settings, announcement history & polls, and in-app update checks.

</details>

---

<h2 align="center">Screenshots</h2>

<h3 align="center">Main Screens</h3>
<table align="center" width="100%">
  <tr>
    <td width="50%" align="center">
      <a href="assets/readme/home.jpg"><img src="assets/readme/home.jpg" width="280" alt="Home"></a>
      <br><b>Home</b>
    </td>
    <td width="50%" align="center">
      <a href="assets/readme/favorites.jpg"><img src="assets/readme/favorites.jpg" width="280" alt="Collections"></a>
      <br><b>Collections</b>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <a href="assets/readme/weekly-board.jpg"><img src="assets/readme/weekly-board.jpg" width="280" alt="Weekly Board"></a>
      <br><b>Weekly Board</b>
    </td>
    <td width="50%" align="center">
      <a href="assets/readme/player.jpg"><img src="assets/readme/player.jpg" width="280" alt="Built-in Player"></a>
      <br><b>Built-in Player</b>
    </td>
  </tr>
</table>

<h3 align="center">More Details</h3>
<table align="center" width="100%">
  <tr>
    <td width="33%" align="center">
      <a href="assets/readme/settings.jpg"><img src="assets/readme/settings.jpg" width="235" alt="Settings & Personalization"></a>
      <br><b>Settings</b>
    </td>
    <td width="33%" align="center">
      <a href="assets/readme/data-management.jpg"><img src="assets/readme/data-management.jpg" width="235" alt="Data Management"></a>
      <br><b>Data Management</b>
    </td>
    <td width="33%" align="center">
      <a href="assets/readme/account.jpg"><img src="assets/readme/account.jpg" width="235" alt="AnimeTrack Account"></a>
      <br><b>Account</b>
    </td>
  </tr>
</table>

<h3 align="center">Tablet Layout</h3>
<table align="center" width="100%">
  <tr>
    <td width="50%" align="center">
      <a href="update/screenshots/tablet_home.png"><img src="update/screenshots/tablet_home.png" width="380" alt="Tablet Library"></a>
      <br><b>Tablet Library</b>
    </td>
    <td width="50%" align="center">
      <a href="update/screenshots/tablet_detail_pane.png"><img src="update/screenshots/tablet_detail_pane.png" width="380" alt="Tablet Dual-Pane Detail"></a>
      <br><b>Tablet Dual-Pane</b>
    </td>
  </tr>
</table>

---

<h2 align="center">Roadmap</h2>

- [x] **Bangumi account sync** – Two-way sync of cloud collections and watch progress.
- [x] **Markdown export** – Export local watch history to readable Markdown timelines.
- [x] **Tablet adaptation** – Dual-pane layouts, adaptive grids, and refactored FAB placement.
- [x] **Three surface materials & Liquid Glass** – Standard, Advanced Blur, and Liquid Glass visual styles.
- [x] **Multi-season stacked cards** – Group related seasons via Bangumi relations and swipe between them.
- [x] **Custom collections & home widgets** – Custom favorite folders plus Today's Airing, Watching, and Stats widgets.
- [x] **Local playback & auto tracking** – Built-in player for local, WebDAV, and web sources with automatic progress updates.
- [ ] **Timeline reports** – Automatic weekly, monthly, and yearly visual reports of your watching trends.
- [ ] **Web & App multi-platform sync** – Web client with real-time synchronization alongside the Android app.

---

<h2 align="center">Quick Start</h2>

### Requirements

**Android 8.0 (API 26)** or higher

> Advanced Blur, Liquid Glass, and Monet dynamic colors require **Android 12 (API 31)** or higher

### Installation

Visit the [Releases page](https://github.com/AieXile/AnimeTrack/releases/latest), expand **Assets**, and install the APK matching your device architecture (existing official GitHub installs can upgrade in place):

| APK | Target Device |
| --- | --- |
| `-v8a.apk` | Most modern Android phones and tablets (Recommended) |
| `-v7a.apk` | 32-bit ARM devices |
| `-universal.apk` | Universal package if unsure about architecture |

> Encountered an issue? Feel free to open an [Issue](https://github.com/AieXile/AnimeTrack/issues).

---

<h2 align="center">Open Protocol: anime-play://</h2>

AnimeTrack initiated the [Anime Playback Jump Open Protocol](docs/ANIME_PLAY_LINK_PROTOCOL.md) — an open specification that any anime tracker or player app can freely adopt:

```text
anime-play://subject/{bangumiSubjectId}?ep={episode}&ep_id={bangumiEpId}&title={title}&src={senderId}&callback={progressCallbackUrl}
```

- **One-tap playback jump** – Tracking apps (senders) can launch any compatible player app (receiver) directly to the target episode via this URI without manual searching;
- **Progress callback sync** – After finishing an episode, the player reports progress back via `callback` so the tracker updates automatically;
- **Zero-barrier integration** – Pure local URL scheme with no backend dependency, using Bangumi subject IDs as universal keys and ignoring unknown parameters for graceful evolution.

AnimeTrack already implements the sender side (one-tap external launch from the detail page). If you are building an anime player or tracker, **you are warmly invited to adopt it**—see the [full protocol spec](docs/ANIME_PLAY_LINK_PROTOCOL.md) for integration guides and feel free to add your app to the ecosystem list.

---

<h2 align="center">Contributing</h2>

Issues, suggestions, forks, and Pull Requests are always welcome via [Issues](https://github.com/AieXile/AnimeTrack/issues).

Built with Kotlin, Jetpack Compose, Material 3, and Media3 (requires JDK 21 and Android SDK Platform 37.2): build locally with `./gradlew :app:assembleDebug` (`.\gradlew.bat :app:assembleDebug` on Windows).

If you like this project, please consider giving it a Star!

---

<h2 align="center">License</h2>

This project is open-sourced under the [Apache License 2.0](LICENSE). Filename parsing uses kotlin-anitomy source code licensed under [MPL 2.0](app/src/main/assets/kotlin-anitomy-NOTICE.txt); attribution for bundled web rules can be found in [KazumiRules-NOTICE](app/src/main/assets/websource/KazumiRules-NOTICE.txt).
