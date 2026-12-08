package com.aiexile.animetrack.ui.settings

import androidx.annotation.StringRes
import com.aiexile.animetrack.R
import com.aiexile.animetrack.ui.navigation.Routes
import com.aiexile.animetrack.util.charPinyin

/**
 * 可搜索的设置项：指向某个设置子页面内的具体选项。
 *
 * @param route 所属子页面路由
 * @param key 子页面内定位 key（用于滚动 + 高亮定位；null 表示仅页面级跳转）
 * @param titleRes 标题资源
 * @param descRes 描述资源
 * @param keywords 额外搜索关键词（同义词、英文等）
 */
data class SearchableSetting(
    val route: String,
    val key: String?,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descRes: Int? = null,
    val keywords: List<String> = emptyList()
)

/**
 * 模糊匹配：原文包含（忽略大小写）、拼音全拼、拼音首字母任一命中即匹配。
 * 如「zt」/「zhuti」/「主题」均可命中「主题配色」。
 */
fun fuzzyMatch(query: String, text: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return true
    val lowerText = text.lowercase()
    if (lowerText.contains(q)) return true

    // 文本转拼音：全拼串 + 首字母串
    val full = StringBuilder()
    val initials = StringBuilder()
    lowerText.forEach { c ->
        val py = charPinyin(c)
        if (py != null) {
            full.append(py)
            initials.append(py.first())
        } else {
            full.append(c)
            initials.append(c)
        }
    }
    return full.contains(q) || initials.contains(q)
}

/**
 * 设置搜索索引：覆盖设置主页入口与各子页面内的具体设置项。
 * 新增设置项时在此登记即可被搜索到。
 */
val settingsSearchIndex: List<SearchableSetting> = listOf(
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = null,
        titleRes = R.string.settings_playback, descRes = R.string.settings_playback_subtitle,
        keywords = listOf("视频播放", "播放器", "本地媒体库", "WebDAV", "网页播放", "video", "playback")
    ),
    SearchableSetting(
        route = Routes.MEDIA_LIBRARY, key = null,
        titleRes = R.string.media_library_title, descRes = R.string.media_library_subtitle,
        keywords = listOf("媒体库", "番剧库", "聚合", "media library")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "default_speed",
        titleRes = R.string.player_settings_default_speed,
        keywords = listOf("倍速", "playback speed")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "long_press_speed",
        titleRes = R.string.player_settings_long_press_speed,
        descRes = R.string.player_settings_long_press_speed_hint,
        keywords = listOf("倍速", "playback speed")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "scale",
        titleRes = R.string.player_settings_default_video_scale,
        keywords = listOf("画面比例", "aspect ratio")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "landscape",
        titleRes = R.string.player_auto_landscape,
        descRes = R.string.player_settings_auto_landscape_hint,
        keywords = listOf("横屏", "rotation")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "hardware",
        titleRes = R.string.player_settings_hardware_acceleration,
        descRes = R.string.player_settings_hardware_acceleration_hint,
        keywords = listOf("硬件解码", "hardware decoding")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "remember_position",
        titleRes = R.string.player_settings_remember_position,
        descRes = R.string.player_settings_remember_position_hint,
        keywords = listOf("续播", "resume")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "auto_next",
        titleRes = R.string.player_settings_auto_play_next,
        descRes = R.string.player_settings_auto_play_next_hint,
        keywords = listOf("连播", "play next")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "update_progress",
        titleRes = R.string.player_settings_update_progress,
        descRes = R.string.player_settings_update_progress_hint,
        keywords = listOf("进度", "watch progress")
    ),
    // ---- 登录 ----
    SearchableSetting(
        route = Routes.LOGIN, key = null,
        titleRes = R.string.settings_login, descRes = R.string.settings_login_subtitle,
        keywords = listOf("账号", "账户", "同步", "授权", "Bilibili", "B站", "哔哩哔哩", "Bangumi", "AnimeTrack", "login", "account", "sync")
    ),
    SearchableSetting(
        // 自动同步开关已移至 Bilibili 登录成功后的个人界面，搜索直达该页
        route = Routes.BILIBILI_LOGIN, key = null,
        titleRes = R.string.bilibili_login_auto_sync, descRes = R.string.bilibili_login_auto_sync_desc,
        keywords = listOf("自动同步", "bilibili同步", "B站同步", "autosync")
    ),
    SearchableSetting(
        route = Routes.LOGIN, key = "hide_avatar",
        titleRes = R.string.login_screen_hide_avatar, descRes = R.string.login_screen_hide_avatar_desc,
        keywords = listOf("头像", "avatar")
    ),

    // ---- 外观与主题 ----
    SearchableSetting(
        route = Routes.APPEARANCE, key = "mode",
        titleRes = R.string.appearance_mode_title,
        keywords = listOf("深色", "暗色", "夜间", "浅色", "跟随系统", "自动", "dark", "light", "auto")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "dark_style",
        titleRes = R.string.appearance_dark_style_title, descRes = R.string.appearance_dark_style_subtitle,
        keywords = listOf("深色风格", "暗色风格", "纯黑", "深灰", "柔和", "增强", "dark style", "amoled")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "color",
        titleRes = R.string.appearance_color_title, descRes = R.string.appearance_color_subtitle,
        keywords = listOf(
            "配色", "颜色", "主题色", "色彩", "color",
            "莫奈", "莫奈取色", "取色", "壁纸", "动态取色", "monet", "material you", "dynamic"
        )
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "icon_pack",
        titleRes = R.string.appearance_icon_style_title, descRes = R.string.appearance_icon_style_subtitle,
        keywords = listOf("图标", "图标风格", "图标样式", "lucide", "icon", "icons")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "advanced_blur",
        titleRes = R.string.nav_custom_advanced_blur, descRes = R.string.nav_custom_advanced_blur_desc,
        keywords = listOf("毛玻璃", "模糊", "玻璃效果", "界面风格", "chrome", "blur")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "liquid_glass",
        titleRes = R.string.nav_custom_liquid_glass, descRes = R.string.nav_custom_liquid_glass_desc,
        keywords = listOf("液态玻璃", "玻璃", "玻璃效果", "界面风格", "chrome", "glass")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "liquid_glass_backdrop_blur",
        titleRes = R.string.nav_custom_liquid_glass_backdrop_blur,
        descRes = R.string.nav_custom_liquid_glass_backdrop_blur_desc,
        keywords = listOf("背景模糊", "导航栏模糊", "磨砂", "模糊", "界面风格", "backdrop", "blur")
    ),

    // ---- 字体 ----
    SearchableSetting(
        route = Routes.APPEARANCE, key = "font",
        titleRes = R.string.font_title, descRes = R.string.font_select_font,
        keywords = listOf("系统字体", "MiSans", "自定义字体", "本机字体", "font")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "device_font",
        titleRes = R.string.font_device_title, descRes = R.string.font_device_subtitle,
        keywords = listOf(
            "本机字体", "系统已安装字体", "设备字体", "导入字体", "ttf", "字体文件",
            "device font", "system font", "import font"
        )
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "language",
        titleRes = R.string.font_language_title, descRes = R.string.font_language_subtitle,
        keywords = listOf("切换语言", "简体中文", "English", "language")
    ),

    // ---- 导航与顶栏 ----
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "nav_style",
        titleRes = R.string.nav_custom_style_title,
        keywords = listOf("底部导航", "悬浮胶囊", "经典", "导航样式")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "topbar",
        titleRes = R.string.nav_custom_topbar_title, descRes = R.string.nav_custom_topbar_subtitle,
        keywords = listOf("顶栏", "顶部栏")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "hide_topbar",
        titleRes = R.string.nav_custom_hide_topbar_on_scroll, descRes = R.string.nav_custom_hide_topbar_on_scroll_desc,
        keywords = listOf("下滑隐藏", "收起顶栏")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "topbar_rounded",
        titleRes = R.string.nav_custom_topbar_rounded, descRes = R.string.nav_custom_topbar_rounded_desc,
        keywords = listOf("顶栏圆角", "圆角", "顶部栏")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "topbar_glass",
        titleRes = R.string.nav_custom_topbar_glass, descRes = R.string.nav_custom_topbar_glass_desc,
        keywords = listOf("顶栏玻璃", "毛玻璃", "液态玻璃", "材质")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "topbar_adaptive_tint",
        titleRes = R.string.nav_custom_topbar_adaptive_tint,
        descRes = R.string.nav_custom_topbar_adaptive_tint_desc,
        keywords = listOf("顶栏亮度", "自适应亮度", "着色", "adaptive tint", "brightness")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "statusbar",
        titleRes = R.string.nav_custom_statusbar_mode,
        keywords = listOf("状态栏", "全屏", "留白遮罩", "实心")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "label_mode",
        titleRes = R.string.nav_custom_label_mode_title, descRes = R.string.nav_custom_label_mode_subtitle,
        keywords = listOf("图标与文字", "仅图标", "仅文字")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "fab",
        titleRes = R.string.nav_custom_fab_title,
        keywords = listOf("添加番剧", "悬浮按钮", "右下角", "fab")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "content",
        titleRes = R.string.nav_custom_content_title, descRes = R.string.nav_custom_content_subtitle,
        keywords = listOf("收藏", "时间线", "追番看板", "导航入口")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "greeting",
        titleRes = R.string.nav_custom_greeting_title, descRes = R.string.nav_custom_greeting_subtitle,
        keywords = listOf("欢迎语", "首页标题", "打字机", "乱码解码")
    ),
    SearchableSetting(
        route = Routes.NAVIGATION_CUSTOMIZE, key = "typing_effect",
        titleRes = R.string.nav_custom_greeting_effect, descRes = R.string.nav_custom_greeting_effect_desc,
        keywords = listOf("入场效果", "打字机", "逐字显示", "乱码解码", "动画")
    ),

    // ---- 功能 ----
    SearchableSetting(
        route = Routes.FEATURES, key = "search_button",
        titleRes = R.string.features_search_button, descRes = R.string.features_search_button_desc,
        keywords = listOf("主界面", "右上角")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "update_reminder",
        titleRes = R.string.features_today_update_reminder, descRes = R.string.features_today_update_reminder_desc,
        keywords = listOf("今日更新", "横幅", "提醒")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "feedback_reply_reminder",
        titleRes = R.string.features_feedback_reply_reminder, descRes = R.string.features_feedback_reply_reminder_desc,
        keywords = listOf("反馈", "新回复", "提醒")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "calendar_button",
        titleRes = R.string.features_calendar_preview_button, descRes = R.string.features_calendar_preview_button_desc,
        keywords = listOf("日历", "预览")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "daily_broadcast_button",
        titleRes = R.string.features_daily_broadcast_button, descRes = R.string.features_daily_broadcast_button_desc,
        keywords = listOf("每日放送", "本季", "新番", "日历", "bangumi")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "series_stack",
        titleRes = R.string.features_series_stack, descRes = R.string.features_series_stack_desc,
        keywords = listOf("系列", "折叠", "同系列")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "card_cover_fully_rounded",
        titleRes = R.string.features_card_cover_fully_rounded,
        descRes = R.string.features_card_cover_fully_rounded_desc,
        keywords = listOf("封面", "圆角", "卡片", "底部", "显示", "cover", "corner", "rounded")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "status_badge_transition",
        titleRes = R.string.features_status_badge_transition,
        descRes = R.string.features_status_badge_transition_desc,
        keywords = listOf("状态角标", "角标", "转场", "动画", "飞出", "封面", "badge", "transition")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "card_info_left",
        titleRes = R.string.features_card_info_left, descRes = R.string.features_card_info_left_desc,
        keywords = listOf("卡片", "显示内容", "放送时间", "播出时间", "评分", "进度")
    ),
    SearchableSetting(
        route = Routes.APPEARANCE, key = "card_info_right",
        titleRes = R.string.features_card_info_right, descRes = R.string.features_card_info_right_desc,
        keywords = listOf("卡片", "显示内容", "放送时间", "播出时间", "评分", "进度")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "auto_complete",
        titleRes = R.string.features_auto_complete, descRes = R.string.features_auto_complete_desc,
        keywords = listOf("自动补全", "补全")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "celebration",
        titleRes = R.string.features_completed_celebration, descRes = R.string.features_completed_celebration_desc,
        keywords = listOf("庆祝", "看完", "动画")
    ),
    SearchableSetting(
        route = Routes.FEATURES, key = "rating",
        titleRes = R.string.features_rating_standard_source, descRes = R.string.features_rating_standard_source_desc,
        keywords = listOf("评分标准", "评分来源", "手动评分", "tmdb", "rating")
    ),
    SearchableSetting(
        route = Routes.SETTINGS_HELP, key = "crash_report",
        titleRes = R.string.features_crash_report, descRes = R.string.features_crash_report_desc,
        keywords = listOf("崩溃", "崩溃追踪", "上报", "诊断", "帮助改进", "稳定性", "crash")
    ),

    // ---- 外部播放 ----
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "external_player_entry",
        titleRes = R.string.features_external_player_visible,
        descRes = R.string.features_external_player_visible_desc,
        keywords = listOf("外部播放", "播放按钮", "详情页", "本地播放", "WebDAV", "网页播放", "external", "player")
    ),
    SearchableSetting(
        route = Routes.PLAYER_SETTINGS, key = "external_play_mode",
        titleRes = R.string.features_external_play_mode,
        descRes = R.string.features_external_play_mode_desc,
        keywords = listOf("播放应用", "内置播放器", "默认播放器", "自动", "Animeko", "哔哩哔哩", "B站", "bilibili", "player")
    ),

    // ---- 网络与数据源 ----
    SearchableSetting(
        route = Routes.BANGUMI_PROXY, key = "mirror",
        titleRes = R.string.bangumi_mirror_enable, descRes = R.string.bangumi_mirror_desc,
        keywords = listOf("镜像", "資料源", "Bangumi", "mirror")
    ),
    SearchableSetting(
        route = Routes.BANGUMI_PROXY, key = "reverse_proxy",
        titleRes = R.string.bangumi_proxy_reverse_group, descRes = R.string.bangumi_proxy_enable_reverse,
        keywords = listOf("反向代理", "镜像", "bangumi", "proxy")
    ),
    SearchableSetting(
        route = Routes.BANGUMI_PROXY, key = "http_proxy",
        titleRes = R.string.bangumi_proxy_http_group, descRes = R.string.bangumi_proxy_enable_http,
        keywords = listOf("http代理", "网络", "端口")
    ),

    // ---- 数据管理 ----
    SearchableSetting(
        route = Routes.DATA_MANAGE, key = "import",
        titleRes = R.string.data_manage_import_markdown, descRes = R.string.data_manage_import_markdown_subtitle,
        keywords = listOf("导入", "markdown", "md")
    ),
    SearchableSetting(
        route = Routes.DATA_MANAGE, key = "export",
        titleRes = R.string.data_manage_export_data, descRes = R.string.data_manage_export_data_subtitle,
        keywords = listOf("导出", "备份")
    ),
    SearchableSetting(
        route = Routes.DATA_MANAGE, key = "backfill",
        titleRes = R.string.data_manage_backfill_info, descRes = R.string.data_manage_backfill_info_subtitle,
        keywords = listOf("补全", "補全", "metadata")
    ),
    SearchableSetting(
        route = Routes.DATA_MANAGE, key = "duplicate_cleanup",
        titleRes = R.string.duplicate_cleanup_title, descRes = R.string.duplicate_cleanup_entry_subtitle,
        keywords = listOf("查重", "清理", "duplicates")
    ),
    SearchableSetting(
        route = Routes.WEBDAV_SYNC, key = null,
        titleRes = R.string.webdav_sync_title, descRes = R.string.data_manage_webdav_sync_subtitle,
        keywords = listOf("webdav", "云同步", "云端备份", "恢复", "服务器", "地址", "用户名", "密码", "备份策略")
    ),

    // ---- 更新通知 ----
    SearchableSetting(
        route = Routes.UPDATE_NOTIFICATION, key = "toggle",
        titleRes = R.string.update_notif_anime_update, descRes = R.string.update_notif_anime_update_desc,
        keywords = listOf("通知", "推送", "提醒", "notification", "push")
    ),
    SearchableSetting(
        route = Routes.UPDATE_NOTIFICATION, key = "time",
        titleRes = R.string.update_notif_time, descRes = R.string.update_notif_time_desc,
        keywords = listOf("通知时间", "推送时间", "提醒时间")
    ),

    // ---- 桌面组件 ----
    SearchableSetting(
        route = Routes.WIDGET_GUIDE, key = null,
        titleRes = R.string.settings_widgets, descRes = R.string.settings_widgets_subtitle,
        keywords = listOf("桌面组件", "小组件", "widget", "放送", "统计", "桌面", "刷新")
    ),

    // ---- TMDB API Key ----
    SearchableSetting(
        route = Routes.BANGUMI_PROXY, key = "tmdb",
        titleRes = R.string.settings_tmdb_api_key, descRes = R.string.settings_tmdb_api_key_desc,
        keywords = listOf("刮削", "元数据", "tmdb", "api", "key")
    ),

    // ---- 意见反馈 ----
    SearchableSetting(
        route = Routes.FEEDBACK, key = null,
        titleRes = R.string.settings_feedback, descRes = R.string.settings_feedback_subtitle,
        keywords = listOf("反馈", "建议", "问题", "意见", "聊天", "feedback", "report")
    ),

    SearchableSetting(
        route = Routes.DEVELOPER_NOTES, key = null,
        titleRes = R.string.developer_notes_title, descRes = R.string.developer_notes_subtitle,
        keywords = listOf("开发者", "開發者", "开发笔记", "短文", "developer notes")
    ),
    // ---- 关于 ----
    SearchableSetting(
        route = Routes.ABOUT, key = null,
        titleRes = R.string.settings_about,
        keywords = listOf("版本", "更新日志", "开源", "github", "许可证", "about", "version")
    ),

    // ---- 隐私政策 ----
    SearchableSetting(
        route = Routes.PRIVACY_POLICY, key = null,
        titleRes = R.string.settings_privacy_policy,
        keywords = listOf("隐私", "政策", "数据收集", "个人信息", "privacy", "policy")
    )
)
