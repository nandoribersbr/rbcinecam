package br.com.rb8.rbcinecam
import org.junit.Test
import org.junit.Assert.*
class FilmProfileTest {
    @Test fun formatsAreDistinctAndValid() {
        assertEquals(7, FilmProfile.entries.size)
        assertEquals(7, FilmProfile.entries.map { it.label }.distinct().size)
        assertTrue(FilmProfile.entries.all { it.aspect > 1f && it.aspect < 3f })
        assertEquals(2.20f, FilmProfile.LARGE70.aspect, 0.001f)
        assertEquals(1.43f, FilmProfile.IMAX.aspect, 0.001f)
    }
    @Test fun strengthZeroIsNeutral() {
        val p = FilmProfile.SUPER8
        assertEquals(1f,p.red(0f),0.001f)
        assertEquals(0f,p.contrast(0f),0.001f)
        assertEquals(p.red(1f),p.red(2f),0.001f)
    }
    @Test fun grainTracksFormatAndCanBeDisabled() {
        assertTrue(FilmProfile.EIGHT.grainAmount(1f) > FilmProfile.THIRTYFIVE.grainAmount(1f))
        assertTrue(FilmProfile.THIRTYFIVE.grainAmount(1f) > FilmProfile.LARGE70.grainAmount(1f))
        assertEquals(0f,FilmProfile.EIGHT.grainAmount(0f),0.001f)
        assertEquals(FilmProfile.EIGHT.grainAmount(1f),FilmProfile.EIGHT.grainAmount(2f),0.001f)
    }
    @Test fun frameSeedChangesAndRepeatsDeterministically() {
        assertEquals(filmFrameSeed(123456L),filmFrameSeed(123456L))
        assertNotEquals(filmFrameSeed(0L),filmFrameSeed(41667L))
        assertTrue(filmFrameSeed(Long.MAX_VALUE) in 0f..4095f)
    }
}
