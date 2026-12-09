package com.aiexile.animetrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aiexile.animetrack.data.favorites.FavoriteFolder
import com.aiexile.animetrack.data.favorites.FavoriteFolderDao
import com.aiexile.animetrack.data.favorites.FavoriteFolderEntry
import com.aiexile.animetrack.data.log.AppLogManager
import com.aiexile.animetrack.data.media.LocalMediaDao
import com.aiexile.animetrack.data.media.LocalMediaArchiveEntity
import com.aiexile.animetrack.data.media.LocalEpisodeProgressEntity
import com.aiexile.animetrack.data.media.LocalMediaEntity
import com.aiexile.animetrack.data.media.LocalMediaSourceEntity
import com.aiexile.animetrack.model.Anime
import com.aiexile.animetrack.model.PendingDeletion

@Database(
    entities = [
        Anime::class,
        PendingDeletion::class,
        LocalMediaSourceEntity::class,
        LocalMediaEntity::class,
        LocalEpisodeProgressEntity::class,
        LocalMediaArchiveEntity::class,
        FavoriteFolder::class,
        FavoriteFolderEntry::class
    ],
    version = 35,
    exportSchema = true
)
@TypeConverters(AnimeTypeConverters::class)
abstract class AnimeDatabase : RoomDatabase() {
    
    abstract fun animeDao(): AnimeDao
    abstract fun localMediaDao(): LocalMediaDao
    abstract fun favoriteFolderDao(): FavoriteFolderDao
    
    companion object {
        private const val TAG = "Database"

        @Volatile
        private var INSTANCE: AnimeDatabase? = null

        /**
         * 迁移包装：记录每次 schema 迁移的版本区间与耗时。
         * 迁移失败仍抛给 Room（保持原有崩溃行为），但同时落一条 E 级日志 ——
         * 「升级后打不开 / 数据异常」是最难复现的一类反馈，没有版本线索就只能靠猜。
         */
        private class LoggingMigration(private val delegate: Migration) :
            Migration(delegate.startVersion, delegate.endVersion) {

            override fun migrate(db: SupportSQLiteDatabase) {
                val startMs = System.currentTimeMillis()
                try {
                    delegate.migrate(db)
                } catch (e: Exception) {
                    AppLogManager.e(TAG, "数据库迁移失败: ${delegate.startVersion} → ${delegate.endVersion}", e)
                    throw e
                }
                AppLogManager.i(
                    TAG,
                    "数据库迁移完成: ${delegate.startVersion} → ${delegate.endVersion} " +
                        "(${System.currentTimeMillis() - startMs}ms)"
                )
            }
        }

        /**
         * 1→2 迁移：早期开发版（未公开发布），schema 与 v2、v3 相同（基础 10 字段）。
         * 空操作，仅提升版本号以衔接迁移链。
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // v1/v2/v3 schema 相同，无需变更
            }
        }

        /**
         * 2→3 迁移：早期开发版（未公开发布），schema 与 v3 相同（基础 10 字段）。
         * 空操作，仅提升版本号以衔接迁移链。
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // v2/v3 schema 相同，无需变更
            }
        }

        /**
         * 3→4 迁移：v0.2.x → v0.3.0
         * v3 仅有 10 个基础字段，v4 新增 airDate / summary / bangumiId / airWeekday / isFinished 共 5 个字段。
         */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN airDate TEXT")
                db.execSQL("ALTER TABLE anime ADD COLUMN summary TEXT")
                db.execSQL("ALTER TABLE anime ADD COLUMN bangumiId INTEGER")
                db.execSQL("ALTER TABLE anime ADD COLUMN airWeekday INTEGER")
                db.execSQL("ALTER TABLE anime ADD COLUMN isFinished INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "DELETE FROM anime WHERE bangumiId IS NOT NULL AND id NOT IN " +
                    "(SELECT MIN(id) FROM anime WHERE bangumiId IS NOT NULL GROUP BY bangumiId)"
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_anime_bangumiId` ON `anime` (`bangumiId`)")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN currentEpisodes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE anime ADD COLUMN hasNewUpdate INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_title` ON `anime` (`title`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_coverUrl` ON `anime` (`coverUrl`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_isFinished_status` ON `anime` (`isFinished`, `status`)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN syncRemarks TEXT DEFAULT NULL")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN tmdbId INTEGER DEFAULT NULL")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_anime_tmdbId` ON `anime` (`tmdbId`)")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN seriesKey TEXT DEFAULT NULL")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_seriesKey` ON `anime` (`seriesKey`)")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN isSubscribed INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // SQLite 不支持 DROP COLUMN，通过重建表移除 isSubscribed 字段
                db.execSQL(
                    """
                    CREATE TABLE anime_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        totalEpisodes INTEGER NOT NULL,
                        watchedEpisodes INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        rating REAL,
                        notes TEXT NOT NULL,
                        startDate INTEGER,
                        finishDate INTEGER,
                        coverUrl TEXT,
                        airDate TEXT,
                        summary TEXT,
                        bangumiId INTEGER,
                        airWeekday INTEGER,
                        isFinished INTEGER NOT NULL,
                        currentEpisodes INTEGER NOT NULL,
                        hasNewUpdate INTEGER NOT NULL,
                        syncRemarks TEXT,
                        tmdbId INTEGER,
                        seriesKey TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO anime_new (
                        id, title, totalEpisodes, watchedEpisodes, status, rating, notes,
                        startDate, finishDate, coverUrl, airDate, summary, bangumiId, airWeekday,
                        isFinished, currentEpisodes, hasNewUpdate, syncRemarks, tmdbId, seriesKey
                    )
                    SELECT
                        id, title, totalEpisodes, watchedEpisodes, status, rating, notes,
                        startDate, finishDate, coverUrl, airDate, summary, bangumiId, airWeekday,
                        isFinished, currentEpisodes, hasNewUpdate, syncRemarks, tmdbId, seriesKey
                    FROM anime
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE anime")
                db.execSQL("ALTER TABLE anime_new RENAME TO anime")
                // 重建索引
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_anime_bangumiId` ON `anime` (`bangumiId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_anime_tmdbId` ON `anime` (`tmdbId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_title` ON `anime` (`title`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_coverUrl` ON `anime` (`coverUrl`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_isFinished_status` ON `anime` (`isFinished`, `status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_seriesKey` ON `anime` (`seriesKey`)")
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN remoteCoverUrl TEXT DEFAULT NULL")
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN summaryFetched INTEGER")
            }
        }

        /**
         * 14→15 迁移：重建表修复 summaryFetched 列。
         *
         * 之前 v14 首次发布时 MIGRATION_13_14 误用了 `NOT NULL DEFAULT 0`，
         * 导致迁移事务提交后 Room 校验失败（defaultValue='0' vs 期望 'undefined'），
         * 数据库卡在 v14 且 schema 不匹配。
         *
         * 此迁移通过重建表确保 summaryFetched 为可空列（无 DEFAULT），
         * 与实体定义 `Boolean? = null` 一致。
         */
        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE anime_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        totalEpisodes INTEGER NOT NULL,
                        watchedEpisodes INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        rating REAL,
                        notes TEXT NOT NULL,
                        startDate INTEGER,
                        finishDate INTEGER,
                        coverUrl TEXT,
                        airDate TEXT,
                        summary TEXT,
                        bangumiId INTEGER,
                        airWeekday INTEGER,
                        isFinished INTEGER NOT NULL,
                        currentEpisodes INTEGER NOT NULL,
                        hasNewUpdate INTEGER NOT NULL,
                        syncRemarks TEXT,
                        tmdbId INTEGER,
                        seriesKey TEXT,
                        remoteCoverUrl TEXT,
                        summaryFetched INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO anime_new (
                        id, title, totalEpisodes, watchedEpisodes, status, rating, notes,
                        startDate, finishDate, coverUrl, airDate, summary, bangumiId, airWeekday,
                        isFinished, currentEpisodes, hasNewUpdate, syncRemarks, tmdbId, seriesKey,
                        remoteCoverUrl, summaryFetched
                    )
                    SELECT
                        id, title, totalEpisodes, watchedEpisodes, status, rating, notes,
                        startDate, finishDate, coverUrl, airDate, summary, bangumiId, airWeekday,
                        isFinished, currentEpisodes, hasNewUpdate, syncRemarks, tmdbId, seriesKey,
                        remoteCoverUrl, summaryFetched
                    FROM anime
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE anime")
                db.execSQL("ALTER TABLE anime_new RENAME TO anime")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_anime_bangumiId` ON `anime` (`bangumiId`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_anime_tmdbId` ON `anime` (`tmdbId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_title` ON `anime` (`title`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_coverUrl` ON `anime` (`coverUrl`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_isFinished_status` ON `anime` (`isFinished`, `status`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anime_seriesKey` ON `anime` (`seriesKey`)")
            }
        }

        /**
         * 15→16 迁移：新增 airEndDate 列（番剧完结日期，可空）。
         *
         * 字段对应 Bangumi infobox「播放结束」字段，仅番剧完结后才会被填充，
         * 用于精确判定 isFinished 状态（替代旧「开播日期+总集数+1周」估算算法）。
         *
         * 因字段可空，使用 ALTER TABLE ADD COLUMN 不带 NOT NULL / DEFAULT，
         * 与实体定义 `String? = null` 一致，避免 Room schema 校验失败。
         */
        private val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN airEndDate TEXT")
            }
        }

        /**
         * 16→17 迁移：新增 airingStatusOverride 列（用户手动覆盖的连载状态，可空）。
         *
         * 字段语义：null=按 computeIsFinished 自动判定；true=强制连载中；false=强制已完结。
         * 用于详情页编辑界面允许用户手动修正系统自动判定的完结状态，避免 refreshFinishStatus
         * 等自动重算点覆盖用户修改。
         *
         * 因字段可空，使用 ALTER TABLE ADD COLUMN 不带 NOT NULL / DEFAULT，
         * 与实体定义 `Boolean? = null` 一致，避免 Room schema 校验失败。
         */
        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN airingStatusOverride INTEGER")
            }
        }

        /**
         * 17→18 迁移：新增 lastProgressAt 列（最近修改进度/状态的时间戳，可空）。
         *
         * 用于主界面自动排序：区块内部按最近修改优先。
         * 因字段可空，使用 ALTER TABLE ADD COLUMN 不带 NOT NULL / DEFAULT，
         * 与实体定义 `Long? = null` 一致，避免 Room schema 校验失败。
         */
        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN lastProgressAt INTEGER")
            }
        }

        /**
         * 18→19 迁移：新增 isPinned 列（用户手动置顶，非空默认 false）。
         *
         * 置顶的卡片固定排在主界面列表最前，不受筛选/排序影响。
         */
        private val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN isPinned INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * 19→20 迁移：新增 remoteSyncId 列（跨设备稳定的远程同步 ID，UUID 字符串，可空）。
         *
         * bangumiId 为空的番剧上传订阅时用作服务端 animeId，替代仅本设备稳定的
         * 本地自增 id。存量数据不回填，首次上传时懒生成（见 ensureRemoteSyncId）。
         */
        private val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN remoteSyncId TEXT")
            }
        }

        /**
         * 20→21 迁移：新增 seasonNumber 列（Bangumi 关系链推导的显式季数，可空）。
         *
         * 用于多季堆叠排序：优先级 seasonNumber > 标题正则（extractSeasonNumber）> airDate。
         * 99 表示剧场版/外传/总集篇等特殊类型（排所有正季后）。
         * 存量数据不回填，首次关系链同步后由 reassignSeriesKeys 持久化。
         */
        private val MIGRATION_20_21 = object : Migration(20, 21) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN seasonNumber INTEGER")
            }
        }

        /**
         * 21→22 迁移：新增 bangumiMatchHintShown 列（「Bangumi 未关联」提示是否已展示过）。
         *
         * bangumiId 为空/为 0 的番剧首次进入详情页时展示匹配引导遮罩，同一部仅提示一次。
         */
        private val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN bangumiMatchHintShown INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * 22→23 迁移：新增 manualOrder 列（手动排序的全局位置，null 表示未参与手动排序）。
         *
         * 主界面「手动排序」模式下保存拖拽后的顺序用，仅本地有效。
         */
        private val MIGRATION_22_23 = object : Migration(22, 23) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN manualOrder INTEGER")
            }
        }

        /**
         * 23→24 迁移：新增 pending_deletions 表（待删除墓碑）。
         *
         * 番剧本地删除后、服务端订阅行删除确认成功前的行键记录，
         * 用于网络失败/进程被杀后的补偿重试，防止已删番剧经服务器合并复活。
         */
        private val MIGRATION_23_24 = object : Migration(23, 24) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `pending_deletions` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`animeId` TEXT NOT NULL, " +
                        "`ownerKey` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_pending_deletions_ownerKey_animeId` " +
                        "ON `pending_deletions` (`ownerKey`, `animeId`)"
                )
            }
        }

        /**
         * 24→25 迁移：新增 isFavorite 列（是否收藏，非空默认 false）。
         *
         * 收藏仅本地有效：主界面长按卡片可收藏/取消收藏，收藏页按此列过滤展示。
         */
        private val MIGRATION_24_25 = object : Migration(24, 25) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * 25→26 迁移：新增 bilibiliSeasonId 列（B 站番剧 season_id，可空）。
         *
         * 仅本地有效：B 站同步直接写入，标题匹配成功后回写，用于详情页直达播放页。
         */
        private val MIGRATION_25_26 = object : Migration(25, 26) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN bilibiliSeasonId INTEGER")
            }
        }

        /**
         * 26→27 迁移：新增 serverSubscriptionId（服务端权威订阅 ID，可空）。
         * 仅用于跨设备合并/v2 删除，本地功能不依赖；旧数据为 null。
         */
        private val MIGRATION_26_27 = object : Migration(26, 27) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN serverSubscriptionId TEXT DEFAULT NULL")
            }
        }

        /**
         * 27→28 迁移：待删除墓碑增加 keyType / groupKey。
         *
         * 旧表把「本地自增 id / Bangumi ID / remoteSyncId / subscriptionId」混存，
         * 无法可靠区分。迁移规则以「宁可残留不可误删」为原则：
         * - 纯数字行一律按 LEGACY_LOCAL，补偿重试跳过，避免被当成 Bangumi ID 误删别番；
         * - UUID 行按 LEGACY_UUID，重试时依次按 subscriptionId / remoteSyncId 精确尝试；
         * - groupKey 用 'migrated:' || id 保证每行独立，避免旧数据跨番剧整组清理。
         */
        private val MIGRATION_27_28 = object : Migration(27, 28) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE pending_deletions_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        animeId TEXT NOT NULL,
                        keyType TEXT NOT NULL,
                        groupKey TEXT NOT NULL,
                        ownerKey TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO pending_deletions_new (id, animeId, keyType, groupKey, ownerKey, createdAt)
                    SELECT id, animeId,
                        CASE
                            WHEN animeId GLOB '????????-????-????-????-????????????' THEN 'LEGACY_UUID'
                            ELSE 'LEGACY_LOCAL'
                        END,
                        'migrated:' || id,
                        ownerKey, createdAt
                    FROM pending_deletions
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE pending_deletions")
                db.execSQL("ALTER TABLE pending_deletions_new RENAME TO pending_deletions")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_pending_deletions_ownerKey_animeId` " +
                        "ON `pending_deletions` (`ownerKey`, `animeId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pending_deletions_ownerKey_groupKey` " +
                        "ON `pending_deletions` (`ownerKey`, `groupKey`)"
                )
            }
        }

        /**
         * 28→29 迁移：新增本地媒体来源与扫描文件索引。
         * 媒体表独立于 anime，避免本地文件路径进入订阅同步模型。
         */
        private val MIGRATION_28_29 = object : Migration(28, 29) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_source` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `treeUri` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `lastScanAt` INTEGER,
                        `videoCount` INTEGER NOT NULL,
                        `scanState` TEXT NOT NULL,
                        `scanError` TEXT,
                        `permissionState` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_local_source_treeUri` " +
                        "ON `local_source` (`treeUri`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_media` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sourceId` INTEGER NOT NULL,
                        `documentUri` TEXT NOT NULL,
                        `relativePath` TEXT NOT NULL,
                        `fileName` TEXT NOT NULL,
                        `size` INTEGER NOT NULL,
                        `lastModified` INTEGER NOT NULL,
                        `parsedTitle` TEXT,
                        `seasonNumber` INTEGER,
                        `episodeNumber` INTEGER,
                        `episodeEndNumber` INTEGER,
                        `matchState` TEXT NOT NULL,
                        `matchedAnimeId` INTEGER,
                        `confidence` REAL NOT NULL,
                        `isUserOverride` INTEGER NOT NULL,
                        `isMissing` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`sourceId`) REFERENCES `local_source`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_local_media_sourceId_relativePath` " +
                        "ON `local_media` (`sourceId`, `relativePath`)"
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_media_sourceId` ON `local_media` (`sourceId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_media_matchedAnimeId` ON `local_media` (`matchedAnimeId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_media_matchState` ON `local_media` (`matchState`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_media_episodeNumber` ON `local_media` (`episodeNumber`)")
            }
        }

        /**
         * 29→30 迁移：本地播放联动。
         * - local_media 增加 episodeType / parentDocumentId（可空，旧数据保持未知）；
         * - 新增单集完成记录表，用于计算连续观看进度。
         */
        private val MIGRATION_29_30 = object : Migration(29, 30) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_media ADD COLUMN episodeType TEXT")
                db.execSQL("ALTER TABLE local_media ADD COLUMN parentDocumentId TEXT")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_episode_progress` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `animeId` INTEGER NOT NULL,
                        `seasonNumber` INTEGER,
                        `episodeNumber` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_local_episode_progress_animeId_episodeNumber` " +
                        "ON `local_episode_progress` (`animeId`, `episodeNumber`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_local_episode_progress_animeId` " +
                        "ON `local_episode_progress` (`animeId`)"
                )
            }
        }

        /** 30→31 迁移：旧文件保持可见，仅用户操作才会隐藏。 */
        internal val MIGRATION_30_31 = object : Migration(30, 31) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_media ADD COLUMN isHidden INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** 媒体库识别与追番记录分离；旧关联保留，下一次扫描更新解析证据。 */
        internal val MIGRATION_31_32 = object : Migration(31, 32) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `local_media_archive` (
                        `sourceId` INTEGER NOT NULL, `key` TEXT NOT NULL, `title` TEXT NOT NULL,
                        `coverUrl` TEXT, `bangumiId` INTEGER, `tmdbId` INTEGER, `year` INTEGER,
                        `summary` TEXT, `episodeCount` INTEGER, PRIMARY KEY(`sourceId`, `key`),
                        FOREIGN KEY(`sourceId`) REFERENCES `local_source`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                for (column in listOf(
                    "parserVersion INTEGER NOT NULL DEFAULT 0", "groupKey TEXT", "archiveKey TEXT", "titleEvidence TEXT",
                    "baseTitle TEXT", "releaseYear INTEGER", "decimalEpisode TEXT", "originalEpisode TEXT",
                    "bangumiHint INTEGER", "tmdbHint INTEGER", "episodeOffset INTEGER", "sidecarFingerprint TEXT",
                    "movie INTEGER NOT NULL DEFAULT 0", "scrapeState TEXT NOT NULL DEFAULT 'NONE'",
                    "explicitEpisodeNumbers INTEGER NOT NULL DEFAULT 0", "groupOverride INTEGER NOT NULL DEFAULT 0"
                )) db.execSQL("ALTER TABLE local_media ADD COLUMN $column")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_media_sourceId_groupKey` ON `local_media` (`sourceId`, `groupKey`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_local_media_sourceId_archiveKey` ON `local_media` (`sourceId`, `archiveKey`)")
            }
        }

        internal val MIGRATION_32_33 = object : Migration(32, 33) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS favorite_folder (
                        id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, position INTEGER NOT NULL, cover TEXT
                    )
                """.trimIndent())
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS favorite_folder_entry (
                        folderId TEXT NOT NULL, animeId INTEGER NOT NULL, position INTEGER NOT NULL,
                        PRIMARY KEY(folderId, animeId),
                        FOREIGN KEY(folderId) REFERENCES favorite_folder(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(animeId) REFERENCES anime(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS index_favorite_folder_entry_animeId ON favorite_folder_entry(animeId)")
            }
        }

        internal val MIGRATION_33_34 = object : Migration(33, 34) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN aniChId INTEGER")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_anime_aniChId ON anime(aniChId)")
            }
        }

        internal val MIGRATION_34_35 = object : Migration(34, 35) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE anime ADD COLUMN aniChResume_episode TEXT")
                db.execSQL("ALTER TABLE anime ADD COLUMN aniChResume_positionSeconds INTEGER")
                db.execSQL("ALTER TABLE anime ADD COLUMN aniChResume_updatedAt INTEGER")
            }
        }

        /** 迁移链（统一包装为带日志的 [LoggingMigration]） */
        private val MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4,
            MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7,
            MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10,
            MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13,
            MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16,
            MIGRATION_16_17, MIGRATION_17_18, MIGRATION_18_19,
            MIGRATION_19_20, MIGRATION_20_21, MIGRATION_21_22,
            MIGRATION_22_23, MIGRATION_23_24, MIGRATION_24_25, MIGRATION_25_26,
            MIGRATION_26_27, MIGRATION_27_28, MIGRATION_28_29, MIGRATION_29_30, MIGRATION_30_31, MIGRATION_31_32,
            MIGRATION_32_33, MIGRATION_33_34, MIGRATION_34_35
        ).map { LoggingMigration(it) }.toTypedArray()

        /**
         * 打开回调：记录 schema 版本与番剧条数。
         * 降级安装会触发 [RoomDatabase.Builder.fallbackToDestructiveMigrationOnDowngrade] 清库，
         * 该行为无法被钩子拦截，但「打开后 0 部」这一行日志足以确认「数据没了」的原因。
         */
        private val OPEN_CALLBACK = object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                val count = runCatching {
                    db.query("SELECT COUNT(*) FROM anime").use { cursor ->
                        if (cursor.moveToFirst()) cursor.getInt(0) else -1
                    }
                }.getOrDefault(-1)
                AppLogManager.i(TAG, "数据库已打开: schema v${db.version}, 番剧 $count 部")
            }
        }

        fun getDatabase(context: Context): AnimeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AnimeDatabase::class.java,
                    "anime_database"
                )
                    .addMigrations(*MIGRATIONS)
                    .addCallback(OPEN_CALLBACK)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
