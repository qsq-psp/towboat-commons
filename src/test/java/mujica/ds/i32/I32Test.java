package mujica.ds.i32;

import mujica.algebra.random.FuzzyContext;
import mujica.reflect.modifier.CodeHistory;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@CodeHistory(date = "2022/7/18", project = "Ultramarine", name = "CounterTest")
@CodeHistory(date = "2023/3/25", project = "Ultramarine", name = "I32Test")
@CodeHistory(date = "2026/11/5")
public class I32Test {

    private final FuzzyContext fc = new FuzzyContext();

    private static final int NUMBER = 640;

    @Test
    public void testGrayContinuity() {
        for (int xIndex = 0; xIndex < NUMBER; xIndex++) {
            int x = fc.nextInt();
            if (x <= 0 || x == Integer.MAX_VALUE) {
                continue;
            }
            int a = I32.binaryToGray(x - 1);
            int b = I32.binaryToGray(x);
            int c = I32.binaryToGray(x + 1);
            assertEquals(1, Integer.bitCount(a ^ b));
            assertEquals(1, Integer.bitCount(b ^ c));
        }
    }

    @Test
    public void testGrayAround() {
        for (int xIndex = 0; xIndex < NUMBER; xIndex++) {
            int x = Integer.MAX_VALUE & fc.nextInt(); // non-negative
            assertEquals(x, I32.grayToBinary(I32.binaryToGray(x)));
        }
    }

    @Test
    public void caseBitInterleave() {
        assertEquals(0xaaaa5555, I32.bitInterleave(0x00ff, 0xff00));
        assertEquals(0xaa55aa55, I32.bitInterleave(0x0f0f, 0xf0f0));
        assertEquals(0xaa000055, I32.bitInterleave(0x000f, 0xf000));
    }

    @Test
    public void testBitInterleave() {
        for (int xIndex = 0; xIndex < NUMBER; xIndex++) {
            int x = fc.nextInt();
            assertEquals(x, I32.bitInterleave(
                    I32.maskPack(0x55555555, x),
                    I32.maskPack(0xaaaaaaaa, x)
            ));
        }
    }

    @Test
    public void casePack1() {
        assertEquals(0xffff, I32.maskPack(0x0f0f0f0f, 0xffffffff));
        assertEquals(0xffff, I32.maskPack(0x0f0f0f0f, 0x0f0f0f0f));
        assertEquals(0x1234, I32.maskPack(0x0f0f0f0f, 0x11223344));
        assertEquals(0x1234, I32.maskPack(0x0f0f0f0f, 0x01020304));
    }

    @Test
    public void caseUnpack1() {
        assertEquals(0x11111111, I32.maskUnpack(0x11111111, 0b11111111));
        assertEquals(0x01010101, I32.maskUnpack(0x11111111, 0b01010101));
        assertEquals(0x00110011, I32.maskUnpack(0x11111111, 0b00110011));
        assertEquals(0x10011001, I32.maskUnpack(0x11111111, 0b10011001));
    }

    @Test
    public void caseUnpack2() {
        assertEquals(0x88888888, I32.maskUnpack(0x88888888, 0b11111111));
        assertEquals(0x08080808, I32.maskUnpack(0x88888888, 0b01010101));
        assertEquals(0x00880088, I32.maskUnpack(0x88888888, 0b00110011));
        assertEquals(0x80088008, I32.maskUnpack(0x88888888, 0b10011001));
    }

    @Test
    public void testPack() {
        for (int index = 0; index < NUMBER; index++) {
            int mask = fc.nextInt();
            int unpacked = fc.nextInt();
            int packed = I32.maskPack(mask, unpacked);
            assertTrue(Integer.bitCount(packed) <= Integer.bitCount(mask));
            assertTrue(Integer.bitCount(packed) <= Integer.bitCount(unpacked));
            if (mask != -1) { // Integer.bitCount(mask) != 32
                assertEquals(0, packed & (-1 << Integer.bitCount(mask)));
            }
        }
    }

    @Test
    public void testUnpack() {
        for (int index = 0; index < NUMBER; index++) {
            int mask = fc.nextInt();
            int packed = fc.nextInt();
            int unpacked = I32.maskUnpack(mask, packed);
            assertTrue(Integer.bitCount(unpacked) <= Integer.bitCount(mask));
            assertTrue(Integer.bitCount(unpacked) <= Integer.bitCount(packed));
            assertEquals(unpacked, mask & unpacked);
        }
    }

    @Test
    public void testPackAround() {
        for (int index = 0; index < NUMBER; index++) {
            int mask = fc.nextInt();
            int value0 = fc.nextInt();
            int value1 = I32.maskUnpack(mask, I32.maskPack(mask, value0));
            assertEquals(mask & value0, value1);
        }
    }

    @Test
    public void testUnpackAround() {
        for (int index = 0; index < NUMBER; index++) {
            int mask = fc.nextInt();
            if (mask == -1) { // Integer.bitCount(mask) == 32
                continue;
            }
            int value0 = fc.nextInt();
            int value1 = I32.maskPack(mask, I32.maskUnpack(mask, value0));
            value0 &= (1 << Integer.bitCount(mask)) - 1;
            assertEquals(value0, value1);
        }
    }

    @Test
    public void caseNext() {
        assertEquals(0, I32.nextSameBitCount(0));
        assertEquals(Integer.MIN_VALUE, I32.nextSameBitCount(Integer.MIN_VALUE));
        // --- Changed ---
        assertEquals(0b10, I32.nextSameBitCount(0b01));
        assertEquals(0b100, I32.nextSameBitCount(0b010));
        assertEquals(0b101, I32.nextSameBitCount(0b011));
        assertEquals(0b110, I32.nextSameBitCount(0b101));
        assertEquals(0b1001, I32.nextSameBitCount(0b0110));
    }

    @Test
    public void casePrevious() {
        assertEquals(0, I32.previousSameBitCount(0));
        assertEquals(1, I32.previousSameBitCount(1));
        assertEquals(0xffff, I32.previousSameBitCount(0xffff));
        // --- Changed ---
        assertEquals(0b010, I32.previousSameBitCount(0b100));
        assertEquals(0b101, I32.previousSameBitCount(0b110));
        assertEquals(0b0100, I32.previousSameBitCount(0b1000));
        assertEquals(0b1010, I32.previousSameBitCount(0b1100));
        assertEquals(0b1001, I32.previousSameBitCount(0b1010));
    }

    @Test
    public void testNextMonotonic() {
        for (int index = 0; index < NUMBER; index++) {
            int x = 0x3fffffff & fc.nextInt();
            int y = I32.nextSameBitCount(x);
            assertTrue(x <= y);
        }
    }

    @Test
    public void testPreviousMonotonic() {
        for (int index = 0; index < NUMBER; index++) {
            int x = 0x7fffffff & fc.nextInt();
            int y = I32.previousSameBitCount(x);
            assertTrue(x >= y);
        }
    }

    @Test
    public void testPreviousNextBitCount() {
        int value = 0;
        try {
            for (int index = 0; index < NUMBER; index++) {
                value = fc.nextInt();
                int next = I32.nextSameBitCount(value);
                int previous = I32.previousSameBitCount(value);
                assertEquals(Integer.bitCount(value), Integer.bitCount(next));
                assertEquals(Integer.bitCount(value), Integer.bitCount(previous));
            }
        } catch (AssertionError e) {
            System.out.println(value);
            throw e;
        }
    }

    @Test
    public void testPreviousNextAround() {
        int value = 0;
        try {
            for (int index = 0; index < NUMBER; index++) {
                value = fc.nextInt();
                int next = I32.nextSameBitCount(value);
                if (value == next) {
                    continue;
                }
                assertEquals(value, I32.previousSameBitCount(next));
            }
        } catch (AssertionError e) {
            System.out.println(value);
            throw e;
        }
    }
}
