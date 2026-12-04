package tests.build

import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import space.sunqian.fj.build.processing.FjProcessor

@DisplayName("FsProcessor Unit Tests")
class FjProcessorTest {

    private lateinit var processor: FjProcessor

    @BeforeEach
    fun setUp() {
        processor = FjProcessor()
    }

    @Test
    fun `should create FsProcessor instance`() {
        assertNotNull(processor)
        assertTrue(processor is FjProcessor)
    }
}