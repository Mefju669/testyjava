import org.apache.commons.io.RandomAccessFiles;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class RandomAccessFilesTest {

    @TempDir
    Path tempDir;

    @Test
    void testContentEquals_SameFile() throws IOException {
        File file = tempDir.resolve("test.txt").toFile();
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.writeUTF("Hello World");

            // Plik porównany sam ze sobą (short-circuit test)
            assertTrue(RandomAccessFiles.contentEquals(raf, raf));
        }
    }

    @Test
    void testContentEquals_IdenticalContent() throws IOException {
        File file1 = tempDir.resolve("file1.txt").toFile();
        File file2 = tempDir.resolve("file2.txt").toFile();

        try (RandomAccessFile raf1 = new RandomAccessFile(file1, "rw");
             RandomAccessFile raf2 = new RandomAccessFile(file2, "rw")) {

            raf1.write(new byte[]{1, 2, 3, 4, 5});
            raf2.write(new byte[]{1, 2, 3, 4, 5});

            assertTrue(RandomAccessFiles.contentEquals(raf1, raf2));
        }
    }

    @Test
    void testContentEquals_DifferentLength() throws IOException {
        File file1 = tempDir.resolve("file1.txt").toFile();
        File file2 = tempDir.resolve("file2.txt").toFile();

        try (RandomAccessFile raf1 = new RandomAccessFile(file1, "rw");
             RandomAccessFile raf2 = new RandomAccessFile(file2, "rw")) {

            raf1.write(new byte[]{1, 2, 3});
            raf2.write(new byte[]{1, 2, 3, 4});

            assertFalse(RandomAccessFiles.contentEquals(raf1, raf2));
        }
    }

    @Test
    void testContentEquals_EmptyFiles() throws IOException {
        File file1 = tempDir.resolve("empty1.txt").toFile();
        File file2 = tempDir.resolve("empty2.txt").toFile();

        try (RandomAccessFile raf1 = new RandomAccessFile(file1, "rw");
             RandomAccessFile raf2 = new RandomAccessFile(file2, "rw")) {

            assertTrue(RandomAccessFiles.contentEquals(raf1, raf2));
        }
    }

    @Test
    void testRead_AtSpecificPosition() throws IOException {
        File file = tempDir.resolve("readTest.txt").toFile();
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.write(new byte[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9});

            // Czytamy 3 bajty zaczynając od pozycji 4 (powinno być: 4, 5, 6)
            byte[] result = RandomAccessFiles.read(raf, 4, 3);

            assertArrayEquals(new byte[]{4, 5, 6}, result);
        }
    }

    @Test
    void testReset() throws IOException {
        File file = tempDir.resolve("resetTest.txt").toFile();
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.writeUTF("Some data");

            // Po zapisie wskaźnik jest na końcu pliku
            assertNotEquals(0, raf.getFilePointer());

            RandomAccessFiles.reset(raf);

            // Po resetowaniu wskaźnik musi być na 0
            assertEquals(0, raf.getFilePointer());
        }
    }

    @Test
    void testRead_BeyondFileSize() {
        File file = tempDir.resolve("short.txt").toFile();
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.write(new byte[]{1, 2, 3});

            // Sprawdzamy, czy próba odczytu zbyt dużej ilości danych rzuca EOFException
            assertThrows(java.io.EOFException.class, () -> {
                RandomAccessFiles.read(raf, 0, 10);
            });
        } catch (IOException e) {
            fail("Błąd I/O: " + e.getMessage());
        }
    }

    @Test
    void testContentEquals_NullCases() throws IOException {
        File file1 = tempDir.resolve("file1.txt").toFile();
        try (RandomAccessFile raf1 = new RandomAccessFile(file1, "rw")) {
            // Jeśli raf1 istnieje, a raf2 to null -> długości będą różne (o ile raf1 nie jest pusty)
            // Jeśli raf1 jest pusty (0 bajtów), a drugi to null -> metoda zwróci TRUE

            raf1.write(1); // dodajemy dane, żeby długość była > 0
            assertFalse(RandomAccessFiles.contentEquals(raf1, null));

            // Dwa nulle są traktowane jako równe
            assertTrue(RandomAccessFiles.contentEquals(null, null));
        }
    }

    @Test
    void testRead_PositionZero() throws IOException {
        File file = tempDir.resolve("posZero.txt").toFile();
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            raf.write(new byte[]{10, 20, 30});

            byte[] result = RandomAccessFiles.read(raf, 0, 1);
            assertEquals(10, result[0]);
        }
    }

    @Test
    void testReset_ReturnsSameInstance() throws IOException {
        File file = tempDir.resolve("instance.txt").toFile();
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            RandomAccessFile result = RandomAccessFiles.reset(raf);

            // Sprawdzamy, czy metoda zwraca ten sam obiekt (fluent API)
            assertSame(raf, result);
        }
    }
}