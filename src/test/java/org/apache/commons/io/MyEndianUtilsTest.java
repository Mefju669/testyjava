import org.apache.commons.io.EndianUtils;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class EndianUtilsTest {

    @Test
    void testSwapInteger() {
        // Sprawdza odwrócenie bajtów w liczbie int (4 bajty)
        // 0x01020304 -> 0x04030201
        assertEquals(0x04030201, EndianUtils.swapInteger(0x01020304));
    }

    @Test
    void testReadSwappedShort() {
        // Little-Endian: 0x01, 0x02 reprezentuje 0x0201 (513 decymalnie)
        byte[] data = { 0x01, 0x02 };
        assertEquals(513, EndianUtils.readSwappedShort(data, 0));
    }

    @Test
    void testWriteSwappedInteger() {
        byte[] data = new byte[4];
        EndianUtils.writeSwappedInteger(data, 0, 0x01020304);
        // Oczekujemy zapisu w kolejności: 04, 03, 02, 01
        assertArrayEquals(new byte[]{ 0x04, 0x03, 0x02, 0x01 }, data);
    }

    @Test
    void testReadSwappedUnsignedShort() {
        // Sprawdza wartości powyżej 32767 (gdzie signed short byłby ujemny)
        byte[] data = { (byte) 0xFF, (byte) 0xFF };
        assertEquals(65535, EndianUtils.readSwappedUnsignedShort(data, 0));
    }

    @Test
    void testReadSwappedLongFromStream() throws IOException {
        // 8 bajtów reprezentujących long w formacie Little-Endian
        byte[] bytes = { 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 };
        ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
        assertEquals(1L, EndianUtils.readSwappedLong(bais));
    }

    @Test
    void testWriteSwappedDouble() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        double value = 1.234;
        EndianUtils.writeSwappedDouble(baos, value);

        byte[] result = baos.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(result);
        assertEquals(value, EndianUtils.readSwappedDouble(bais), 0.0001);
    }

    @Test
    void testSwapFloat() {
        float original = 3.14f;
        float swapped = EndianUtils.swapFloat(original);
        // Ponowne odwrócenie powinno przywrócić oryginał
        assertEquals(original, EndianUtils.swapFloat(swapped));
    }

    @Test
    void testReadSwappedUnsignedInteger() {
        // Maksymalna wartość unsigned int (0xFFFFFFFF) powinna być zwrócona jako dodatni long
        byte[] data = { (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF };
        assertEquals(4294967295L, EndianUtils.readSwappedUnsignedInteger(data, 0));
    }

    @Test
    void testValidateByteArrayOffsetThrowsException() {
        byte[] data = new byte[2];
        // Próba odczytu 4-bajtowego integera z 2-bajtowej tablicy powinna rzucić wyjątek
        assertThrows(IllegalArgumentException.class, () -> {
            EndianUtils.readSwappedInteger(data, 0);
        });
    }

    @Test
    void testSwapLong() {
        long original = 0x0102030405060708L;
        long expected = 0x0807060504030201L;
        assertEquals(expected, EndianUtils.swapLong(original));
    }
}