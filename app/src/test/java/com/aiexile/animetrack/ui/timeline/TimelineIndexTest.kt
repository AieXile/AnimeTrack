package com.aiexile.animetrack.ui.timeline

import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineIndexTest {
    @Test fun noWatchingRowsStartAtFirstMonth() {
        assertEquals(0, firstTimelineMonthSlot(0))
    }

    @Test fun headerAndTrailingSpaceAreOutsideMonthList() {
        assertEquals(3, firstTimelineMonthSlot(1))
        assertEquals(252, firstTimelineMonthSlot(250))
        assertEquals(10_002, firstTimelineMonthSlot(10_000))
    }
}
