package dev.seabat.cop.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RunStatusTest {
    @Test
    fun `Success は data を持ち message は空になる`() {
        val status = RunStatus.Success(1)

        assertEquals(1, status.data)
        assertNull(status.message)
    }

    @Test
    fun `Error は message を持ち data は空になる`() {
        val status = RunStatus.Error<Int>("失敗")

        assertNull(status.data)
        assertEquals("失敗", status.message)
    }
}
