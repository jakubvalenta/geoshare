package page.ooooo.geoshare.data.outputs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.attribute.PosixFilePermissions
import kotlin.io.path.createTempDirectory

class FileToolsTest {
    @Test
    fun writeFile_whenParentDirIsNotWritable_returnsNull() {
        val parentDir = createTempDirectory(
            null,
            PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("r--------")),
        ).toFile()
        val res = File(parentDir, "my_dir").writeFile("new_file.txt") {
            append("new_content")
        }
        assertNull(res)
    }

    @Test
    fun writeFile_whenParentDirIsWritable_writesNewFile() {
        val parentDir = createTempDirectory().toFile()

        // Write old file
        val childDir = File(parentDir, "my_dir")
        childDir.mkdirs()
        val oldFile = File(childDir, "old_file.txt")
        oldFile.writeText("old_content")

        val res = File(parentDir, "my_dir").writeFile("new_file.txt") {
            append("new_content")
        }

        // Assert return value
        assertEquals("new_content", res?.readText())

        // Assert old file was not changed
        assertEquals(
            "old_content",
            File(childDir, "old_file.txt").readText(),
        )
        // Assert new file was written
        assertEquals(
            "new_content",
            File(childDir, "new_file.txt").readText(),
        )
    }
}
