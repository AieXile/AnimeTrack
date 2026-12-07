<p align="center">
  <img src="assets/banner_ja.png" alt="AnimeTrack — Material Design 3 に準拠した Android 向けアニメ記録・再生ツール。見たものは、すべて記憶に。" width="100%">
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
  <a href="https://qun.qq.com/universal-share/share?ac=1&authKey=ToBlat%2BYBVr8R8J4kRqz5dZrwO08fUn1zJ47jsHDUmn04oxTLfipUhzDJNijY%2F3P&busi_data=eyJncm91cENvZGUiOiI5NTEwNTkxNzgiLCJ0b2tlbiI6IlgwRENkOGxubGFFOVd2cHZyRXNyQWsyU3VNb05DZ3ltNXpmUlg5T1NhQlh4emNoSDU1YnhWOWtUT2tFd1JLYlMiLCJ1aW4iOiIxMjE5NTc2NDA4In0%3D&data=f0HExdxeoQoLo-3m3KP-nlq9fIdMzKA3V5heiCbyagsnJqZRpLtjMq0yZ4W7BFNzDW9f17-YL24xP87SezjzCQ&svctype=4&tempid=h5_group_info"><img src="https://img.shields.io/badge/QQ-参加-blue?style=flat" alt="QQ Group"></a>
  <a href="https://t.me/AnimeTrackovo"><img src="https://img.shields.io/badge/TG-参加-2CA5E0?style=flat" alt="Telegram Group"></a>
</p>

<p align="center">
  <a href="README.md">中文</a> |
  <a href="README.en.md">English</a>
</p>

AnimeTrack は「何を見たか」「いつ見たか」を軸に設計された Material Design 3 準拠のオープンソース Android アニメ追跡アプリです。検索・記録・コレクション・再生から振り返りまでを一貫してサポートします。

- **マルチソース検索＆細やかな記録** – Bangumi・TMDB からアニメを検索し、キーワードやソースをまたいだ一括追加にも対応。「見たい」「視聴中」「視聴済み」を素早く管理でき、カスタムコレクションで自由に整理できます。
- **内蔵プレーヤー＆視聴進捗連携** – v1.0.0 より内蔵プレーヤーが正式公開。ローカル動画の自動スキャン整理、WebDAV ライブラリ、Web 直リンク・ルール解析に対応し、外部プレーヤー起動も可能。視聴完了に応じて話数を自動更新します。
- **タイムライン・放送ボード・ウィジェット** – 視聴済み作品は月ごとのタイムラインで振り返り可能。放送中作品は曜日別ボードや今期の毎日放送一覧で確認でき、今日の放送・視聴中・統計をホーム画面ウィジェットに配置できます。
- **マルチデバイス同期＆バックアップ** – 独自アカウント、Bangumi、Bilibili、WebDAV（JSON / フル ZIP）、Markdown インポート・エクスポートに対応し、クラウドバックアップや機種変更もスムーズです。

---

<h2 align="center">主なハイライト</h2>

<table align="center" width="100%">
  <tr>
    <td><b>デュアル検索＆一括追加</b> – Bangumi + TMDB 自動照合、複数選択でまとめて登録</td>
    <td><b>内蔵プレーヤー</b> – ローカル整理 / WebDAV / Web 解析、視聴後に進捗を自動更新</td>
  </tr>
  <tr>
    <td><b>放送ボード＆毎日放送</b> – 今期アニメ一覧＋ホーム画面ウィジェット自動同期</td>
    <td><b>カスタムコレクション</b> – カバー変更、ドラッグ並び替え、ピンチで閉じる</td>
  </tr>
  <tr>
    <td><b>マルチ同期＆バックアップ</b> – アカウント / Bangumi / Bilibili / WebDAV / Markdown</td>
    <td><b>シリーズ多期スタック</b> – Bangumi 関連リンク＋話数認識でスワイプ切替</td>
  </tr>
  <tr>
    <td><b>3 段階マテリアル</b> – 標準 / 高度ブラー / リキッドグラス＋モネ配色＆端末フォント</td>
    <td><b>スマホ＆タブレット対応</b> – 画面幅に応じたグリッドと大画面 2 ペイン表示</td>
  </tr>
</table>

---

<h2 align="center">主な機能</h2>

<details>
<summary><b>クリックして全機能一覧を展開</b></summary>

### 追番・コレクション

- **デュアルソース検索＆自動照合** – Bangumi と TMDB の両方から検索し、カバー・話数・放送開始日を自動取得。TMDB 未連携の詳細ページを開いた際のタイトル完全一致による自動紐付けや、手動追加・ソース別の再照合にも対応します。
- **アニメの一括追加** – 追加画面で一括モードを有効にすると、キーワードや Bangumi / TMDB を切り替えても選択状態を保持したまま一括保存可能。登録済み作品を自動でスキップし、未放送作品は「見たい」へ振り分けます。
- **ステータス管理＆カードカスタマイズ** – 「見たい」「視聴中」「視聴済み」の管理に加え、視聴話数・0.5 刻みの 5 段階評価・メモ・完了日を記録。リスト／グリッド切替、検索、五十音／ピンイン順ソート、ピン留め、長押し操作、カード情報スロットやカバー下部角丸のカスタマイズに対応します。
- **シリーズ多期カードスタック** – Bangumi の前作・続編関係とタイトルのシーズン表記をもとに同シリーズを自動グループ化。カードを左右にスワイプして各シーズンと進捗を切り替えられ、同名別作品や外伝の誤統合も防ぎます。
- **カスタムコレクション** – 複数のコレクションを作成し、カバー変更やフォルダ・作品順のドラッグ並び替え、1 作品の複数登録に対応。開いたフォルダは二本指ピンチインで閉じられ、削除しても作品は「すべてのお気に入り」に残ります。
- **タイムライン振り返り** – いつどの作品を見終えたかを月別・時系列で振り返ることができます。
- **追番ボード＆毎日放送** – 追跡中の連載作品を曜日別に一覧表示。ボード内の「毎日放送」から今期アニメ全体を確認でき、あらすじをプレビューしてそのまま「見たい」へ追加できます。
- **ホーム画面ウィジェット** – 「今日の放送」「視聴中」「視聴統計」の 3 種類を用意（2×2〜4×5 リサイズ対応）。毎日の自動同期に加え、手動更新やタップでの詳細遷移に対応します。

### 動画再生・メディアライブラリ

- **統合メディアライブラリ＆続きを見る** – v1.0.0 より正式開放。ローカル・WebDAV・Web の各ソースで絞り込んでシーズンや話数を一覧でき、Web 作品をライブラリに追加して「続きを見る」からすぐ再開できます。
- **ローカル動画の自動スキャン＆整理** – フォルダを許可するとバックグラウンドで作品名・シーズン・話数を識別し、NFO や `bangumi.ini`、Bangumi / TMDB 情報とあわせて自動分類。差分再スキャン、グループ単位の確定、手動紐付け修正、非表示／復元にも対応します。
- **WebDAV アニメライブラリ** – データバックアップとは独立して再生サーバーとルートフォルダを設定可能（パスワードは暗号化保存）。接続テスト、元ディレクトリ閲覧、ライブラリ化、前回フォルダとスクロール位置の記憶、レジューム再生および同ディレクトリ字幕・連続再生に対応します。
- **Web 直リンク＆ルール解析** – MP4・HLS（M3U8）・DASH の再生や対応ページからの話数・回線解析をサポート。内蔵ルールによる作品名検索に加え、互換性のある Kazumi HTML / API ルールのインポートと管理も行えます。
- **充実した再生コントロール** – 縦画面での選話、動画比率に応じた全画面向き制御（画面常時点灯）、シーク・輝度・音量ジェスチャー、長押し倍速、画面比率切替、ハードウェアデコード、ピクチャー・イン・ピクチャー、画質・音声トラック切替、同ディレクトリ字幕自動一致およびローカル外部字幕読み込みに対応します。
- **視聴進捗の自動連携** – 「視聴完了後に進捗を更新」をオンにすると、紐付け確定済み・話数明確な本編を有効視聴時間に基づき完了判定し、連続して見終えた話数分だけ進捗を進めます（スキップした話数は誤マークしません）。
- **外部プレーヤー連携** – 「設定 → 機能」で詳細ページの再生ボタンを有効にすると、内蔵プレーヤーのほか Animeko や Bilibili（該当エピソードへ直接ジャンプ）、`anime-play://` 対応プレーヤーへワンタップ起動できます。

### 同期・バックアップ

- **AnimeTrack アカウント同期** – ユーザー名またはメールアドレスでログインし、クラウドと双方向リアルタイム同期。アイコン設定、ログイン端末管理、パスワード・メール管理にも対応します。
- **Bangumi 同期** – Bangumi のコレクション状態と視聴話数を双方向同期し、ローカルとクラウドの記録を一貫して保てます。
- **Bilibili 同期** – Bilibili アカウントでログインし、カバー・話数・視聴ステータスを選んでローカルへ取り込めます。
- **WebDAV バックアップ＆復元** – 堅果雲・Nextcloud などの WebDAV サーバーへ手動・定期バックアップ。JSON（コレクション・カスタムカバー含む）とフル ZIP（作品カバー含む）の 2 形式に対応し、復元時は上書き・マージを選べます。
- **Markdown インポート / エクスポート** – Markdown ファイルや貼り付けテキストからステータス・話数・完了日・メモを一括インポートでき、ローカル記録をタイムライン形式の Markdown として書き出せます。
- **データ補完＆重複整理** – カバーやあらすじが欠けている作品の再照合、および Bangumi 未連携の同タイトル重複エントリのスキャン整理（ユーザーデータ付きカードを優先保持し同期 ID を引き継ぎ）に対応します。

### 外観・カスタマイズ・ツール

- **3 段階の界面マテリアル** – 「標準 / 高度ブラー / リキッドグラス」の 3 スタイルをトップバー・フローティングカプセル・FAB へ統一適用。トップバーの角丸やグラス追従も個別に切り替えられます。
- **モネ動的配色＆テーマ** – 壁紙に合わせたモネ配色（Android 12 以上）のほか、7 種類のカラープリセットと 4 段階のダークモード（OLED 純黒 / 標準 / ソフト / ハイコントラスト）を搭載。
- **端末フォント管理** – 端末内フォントの一覧・プレビュー・適用に加え、`.ttf` / `.otf` / `.ttc` ファイルのインポートに対応（シェアカードにも反映）。
- **カスタマイズ可能なナビゲーション＆オンボーディング** – クラシック下部バーとフローティングカプセルの 2 種を提供し、左右スワイプでのページ切替、表示タブ・アイコン・ウェルカム演出の調整が可能。初回ガイドもリアルタイムプレビュー付きです。
- **スマホ＆タブレット最適化** – Jetpack Compose と Material Design 3 で構築し、画面幅に応じたグリッド変化とタブレット向け 2 ペイン詳細・設定レイアウトに対応します。
- **カバー編集＆シェアカード** – オンライン検索・ギャラリー置換・端末保存のカバー 3 機能に加え、表紙・タイトル・評価・進捗をまとめたシェアカードをワンタップ生成できます。
- **統計・プロキシ・お知らせ** – 日／月／年ごとの利用時間と登録・完了数を集計。Bangumi ミラー（カバー転送含む）とグローバル HTTP プロキシ、設定内検索、お知らせ履歴の再閲覧・投票、アプリ内アップデート確認を備えています。

</details>

---

<h2 align="center">スクリーンショット</h2>

<h3 align="center">メイン画面</h3>
<table align="center" width="100%">
  <tr>
    <td width="50%" align="center">
      <a href="assets/readme/home.jpg"><img src="assets/readme/home.jpg" width="280" alt="ホーム画面"></a>
      <br><b>ホーム画面</b>
    </td>
    <td width="50%" align="center">
      <a href="assets/readme/favorites.jpg"><img src="assets/readme/favorites.jpg" width="280" alt="コレクション"></a>
      <br><b>コレクション</b>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <a href="assets/readme/weekly-board.jpg"><img src="assets/readme/weekly-board.jpg" width="280" alt="週間放送ボード"></a>
      <br><b>週間放送ボード</b>
    </td>
    <td width="50%" align="center">
      <a href="assets/readme/player.jpg"><img src="assets/readme/player.jpg" width="280" alt="内蔵プレーヤー"></a>
      <br><b>内蔵プレーヤー</b>
    </td>
  </tr>
</table>

<h3 align="center">その他の画面</h3>
<table align="center" width="100%">
  <tr>
    <td width="33%" align="center">
      <a href="assets/readme/settings.jpg"><img src="assets/readme/settings.jpg" width="235" alt="設定とカスタマイズ"></a>
      <br><b>設定</b>
    </td>
    <td width="33%" align="center">
      <a href="assets/readme/data-management.jpg"><img src="assets/readme/data-management.jpg" width="235" alt="データ管理"></a>
      <br><b>データ管理</b>
    </td>
    <td width="33%" align="center">
      <a href="assets/readme/account.jpg"><img src="assets/readme/account.jpg" width="235" alt="AnimeTrack アカウント"></a>
      <br><b>アカウント</b>
    </td>
  </tr>
</table>

<h3 align="center">タブレット対応</h3>
<table align="center" width="100%">
  <tr>
    <td width="50%" align="center">
      <a href="update/screenshots/tablet_home.png"><img src="update/screenshots/tablet_home.png" width="380" alt="タブレット一覧"></a>
      <br><b>タブレット一覧</b>
    </td>
    <td width="50%" align="center">
      <a href="update/screenshots/tablet_detail_pane.png"><img src="update/screenshots/tablet_detail_pane.png" width="380" alt="タブレット2ペイン詳細"></a>
      <br><b>タブレット 2 ペイン詳細</b>
    </td>
  </tr>
</table>

---

<h2 align="center">今後のロードマップ</h2>

- [x] **Bangumi アカウント同期** – ログイン後にクラウド記録と双方向同期。
- [x] **視聴記録の Markdown エクスポート** – ローカル記録をタイムライン形式の Markdown で書き出し。
- [x] **タブレット最適化** – 2 ペインレイアウト、可変グリッド、FAB 配置の再構築。
- [x] **3 段階マテリアル＆リキッドグラス** – 標準・高度ブラー・リキッドグラス表現に対応。
- [x] **シリーズ多期カードスタック** – Bangumi 関係リンクとシーズン認識によるスタック表示。
- [x] **カスタムコレクション＆ウィジェット** – 自由なフォルダ整理とホーム画面ウィジェット対応。
- [x] **ローカル再生＆自動進捗記録** – 内蔵プレーヤーでローカル・WebDAV・Web を再生し、視聴完了を自動反映。
- [ ] **タイムラインレポート** – 視聴履歴から週間・月間・年間の傾向グラフを自動生成。
- [ ] **Web ＆ アプリのマルチデバイス同期** – Web 版の提供とアプリ間のリアルタイム同期。

---

<h2 align="center">クイックスタート</h2>

### 動作環境

**Android 8.0（API 26）** 以降の端末

> 高度ブラー・リキッドグラス・モネ動的配色には **Android 12（API 31）** 以降が必要です

### インストール

[Releases ページ](https://github.com/AieXile/AnimeTrack/releases/latest) の **Assets** から端末に合った APK をダウンロードしてインストールしてください（GitHub 正式版からはそのまま上書き更新できます）：

| APK | 対象端末 |
| --- | --- |
| `-v8a.apk` | 大多数の新しい Android スマホ・タブレット（推奨） |
| `-v7a.apk` | 32 ビット ARM 端末 |
| `-universal.apk` | 端末構成が不明な場合の汎用版 |

> 不具合やご要望は [Issue](https://github.com/AieXile/AnimeTrack/issues) よりお気軽にお知らせください。

---

<h2 align="center">オープンプロトコル：anime-play://</h2>

AnimeTrack は [アニメ再生ジャンプ・オープンプロトコル](docs/ANIME_PLAY_LINK_PROTOCOL.md) を提唱しています。アニメ管理アプリ・再生アプリの誰もが自由に実装できるオープン仕様です：

```text
anime-play://subject/{bangumiSubjectId}?ep={話数}&ep_id={BangumiエピソードID}&title={タイトル}&src={送信元ID}&callback={進捗コールバックURL}
```

- **ワンタップ再生ジャンプ** – 管理アプリ（送信側）から上記 URI で対応プレーヤー（受信側）の指定話数を直接開け、手動検索の手間を省けます；
- **視聴進捗のコールバック連携** – 再生側が視聴完了後に `callback` へ進捗を返すことで、管理側の記録も自動更新されます；
- **導入ハードルゼロ** – サーバー不要のローカル URL スキーム。Bangumi Subject ID を共通キーとし、未知パラメータは無視する後方互換設計です。

AnimeTrack は送信側を実装済みです（詳細ページから外部プレーヤーを起動）。アニメプレーヤーや追跡アプリを開発されている方は、ぜひ[仕様ドキュメント](docs/ANIME_PLAY_LINK_PROTOCOL.md)をご参照のうえ対応をご検討ください。

---

<h2 align="center">コントリビュート</h2>

バグ報告・機能提案は [Issue](https://github.com/AieXile/AnimeTrack/issues) へ、Fork や Pull Request も大歓迎です。

本クライアントは Kotlin・Jetpack Compose・Material 3・Media3 で構築されており（JDK 21 および Android SDK Platform 37.2 が必要）、`./gradlew :app:assembleDebug`（Windows は `.\gradlew.bat :app:assembleDebug`）でビルドできます。

気に入っていただけたら、ぜひ Star で応援してください！

---

<h2 align="center">ライセンス</h2>

本プロジェクトは [Apache License 2.0](LICENSE) のもとで公開されています。ファイル名解析に使用している kotlin-anitomy のソースコードは [MPL 2.0](app/src/main/assets/kotlin-anitomy-NOTICE.txt) に準拠し、一部 Web ルールの出典・ライセンス表記は [KazumiRules-NOTICE](app/src/main/assets/websource/KazumiRules-NOTICE.txt) をご確認ください。
