package com.aiexile.animetrack.baselineprofile

import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.TraceMetric
import androidx.benchmark.traceprocessor.ExperimentalTraceProcessorApi
import androidx.benchmark.traceprocessor.TraceProcessor

/** 只统计目标主进程。按 surface_frame_token 去重，避免一个帧的多个图层重复计数。 */
@OptIn(ExperimentalMetricApi::class, ExperimentalTraceProcessorApi::class)
internal class HomeTraceMetric : TraceMetric() {
    override fun getMeasurements(
        captureInfo: CaptureInfo,
        traceSession: TraceProcessor.Session
    ): List<Measurement> {
        check(captureInfo.targetPackageName == BaselineUiJourney.PACKAGE_NAME)
        val frames = traceSession.query(
            """
            SELECT COUNT(DISTINCT surface_frame_token) AS total,
                   COUNT(DISTINCT CASE WHEN jank_type LIKE '%App Deadline Missed%'
                         THEN surface_frame_token END) AS missed
            FROM actual_frame_timeline_slice JOIN process USING (upid)
            WHERE process.name = '${BaselineUiJourney.PACKAGE_NAME}' AND dur > 0
            """.trimIndent()
        ).single()
        val total = frames.long("total")
        check(total > 0) { "FrameTimeline 未采到应用帧" }
        val gc = traceSession.query(
            """
            SELECT COUNT(*) AS collections FROM slice
            JOIN thread_track ON slice.track_id = thread_track.id
            JOIN thread USING (utid) JOIN process USING (upid)
            WHERE process.name = '${BaselineUiJourney.PACKAGE_NAME}'
              AND slice.name GLOB '*GC*' AND slice.name GLOB '*concurrent*'
            """.trimIndent()
        ).single()
        val ui = traceSession.query(
            """
            SELECT COALESCE(MAX(CASE WHEN slice.name = 'AndroidOwner:measureAndLayout'
                       THEN slice.dur END), 0) AS layout_ns,
                   COALESCE(MAX(CASE WHEN slice.name = 'AndroidOwner:draw'
                       THEN slice.dur END), 0) AS draw_ns
            FROM slice JOIN thread_track ON slice.track_id = thread_track.id
            JOIN thread USING (utid) JOIN process USING (upid)
            WHERE process.name = '${BaselineUiJourney.PACKAGE_NAME}' AND thread.tid = process.pid
              AND slice.dur > 0 AND slice.name IN ('AndroidOwner:measureAndLayout', 'AndroidOwner:draw')
            """.trimIndent()
        ).single()
        return buildList {
            if (ui.long("layout_ns") > 0) add(Measurement("maxMeasureLayoutMs", ui.long("layout_ns") / 1e6))
            if (ui.long("draw_ns") > 0) add(Measurement("maxComposeDrawMs", ui.long("draw_ns") / 1e6))
            add(Measurement("appDeadlineMissPercent", 100.0 * frames.long("missed") / total))
            add(Measurement("concurrentGcCount", gc.long("collections").toDouble()))
        }
    }
}
