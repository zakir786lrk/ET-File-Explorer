package com.zakir786lrk.etfileexplorer

import com.zakir786lrk.etfileexplorer.core.model.FileCategory
import com.zakir786lrk.etfileexplorer.core.storage.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatSize_handlesUnits() {
        assertEquals("0 B", FormatUtils.formatSize(0L))
        assertEquals("512 B", FormatUtils.formatSize(512L))
        assertEquals("1 KB", FormatUtils.formatSize(1024L))
        assertEquals("1 MB", FormatUtils.formatSize(1024L * 1024L))
    }

    @Test
    fun categoryForExtension_mapsCorrectly() {
        assertEquals(FileCategory.IMAGES, FormatUtils.categoryForExtension("png"))
        assertEquals(FileCategory.VIDEOS, FormatUtils.categoryForExtension("MP4"))
        assertEquals(FileCategory.ARCHIVES, FormatUtils.categoryForExtension("7z"))
        assertEquals(FileCategory.APKS, FormatUtils.categoryForExtension("apk"))
        assertEquals(FileCategory.DOCUMENTS, FormatUtils.categoryForExtension("md"))
    }

    @Test
    fun isValidFileName_rejectsInvalid() {
        assertTrue(FormatUtils.isValidFileName("notes.txt"))
        assertFalse(FormatUtils.isValidFileName(""))
        assertFalse(FormatUtils.isValidFileName(".."))
        assertFalse(FormatUtils.isValidFileName("a/b"))
    }
}
