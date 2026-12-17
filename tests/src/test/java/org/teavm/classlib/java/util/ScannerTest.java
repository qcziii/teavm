/*
 *  Copyright 2026 qcziii.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.teavm.classlib.java.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.teavm.junit.TeaVMTest;

@TeaVMTest
public class ScannerTest {
    @Test
    public void readsTokensOfDifferentTypes() {
        Scanner scanner = new Scanner("12 -7 9000000000 3.5 true word");
        assertEquals(12, scanner.nextInt());
        assertEquals(-7, scanner.nextInt());
        assertEquals(9000000000L, scanner.nextLong());
        assertEquals(3.5, scanner.nextDouble(), 0);
        assertTrue(scanner.nextBoolean());
        assertEquals("word", scanner.next());
        assertFalse(scanner.hasNext());
    }

    @Test
    public void readsFromInputStream() {
        byte[] data = "10 20\nsecond line\n".getBytes(StandardCharsets.UTF_8);
        Scanner scanner = new Scanner(new ByteArrayInputStream(data));
        assertEquals(10, scanner.nextInt());
        assertEquals(20, scanner.nextInt());
        assertEquals("", scanner.nextLine());
        assertEquals("second line", scanner.nextLine());
        assertFalse(scanner.hasNextLine());
    }

    @Test
    public void decodesInputStreamAsUtf8() {
        byte[] data = "zażółć é".getBytes(StandardCharsets.UTF_8);
        Scanner scanner = new Scanner(new ByteArrayInputStream(data), "UTF-8");
        assertEquals("zażółć", scanner.next());
        assertEquals("é", scanner.next());
    }

    @Test
    public void rejectsUnknownCharset() {
        assertThrows(IllegalArgumentException.class,
                () -> new Scanner(new ByteArrayInputStream(new byte[0]), "no-such-charset"));
    }

    @Test
    public void readsFromReadable() {
        Scanner scanner = new Scanner(new StringReader("1 2 3"));
        assertEquals(1, scanner.nextInt());
        assertEquals(2, scanner.nextInt());
        assertEquals(3, scanner.nextInt());
        assertFalse(scanner.hasNextInt());
    }

    @Test
    public void rejectsNullSource() {
        assertThrows(NullPointerException.class, () -> new Scanner((Readable) null));
        assertThrows(NullPointerException.class, () -> new Scanner((java.io.InputStream) null));
    }

    @Test
    public void emptyInput() {
        Scanner scanner = new Scanner("");
        assertFalse(scanner.hasNext());
        assertFalse(scanner.hasNextInt());
        assertFalse(scanner.hasNextLine());
        assertThrows(NoSuchElementException.class, scanner::next);
        assertThrows(NoSuchElementException.class, scanner::nextInt);
        assertThrows(NoSuchElementException.class, scanner::nextLine);
    }

    @Test
    public void whitespaceOnlyInput() {
        Scanner scanner = new Scanner("  \n\t ");
        assertFalse(scanner.hasNext());
        assertThrows(NoSuchElementException.class, scanner::next);
    }

    @Test
    public void mismatchLeavesTokenInInput() {
        Scanner scanner = new Scanner("abc 12");
        assertFalse(scanner.hasNextInt());
        assertThrows(InputMismatchException.class, scanner::nextInt);
        assertThrows(InputMismatchException.class, scanner::nextLong);
        assertThrows(InputMismatchException.class, scanner::nextDouble);
        assertThrows(InputMismatchException.class, scanner::nextBoolean);
        assertEquals("abc", scanner.next());
        assertEquals(12, scanner.nextInt());
    }

    @Test
    public void mismatchIsNoSuchElement() {
        Scanner scanner = new Scanner("x");
        NoSuchElementException e = assertThrows(NoSuchElementException.class, scanner::nextInt);
        assertTrue(e instanceof InputMismatchException);
    }

    @Test
    public void outOfRangeIntLeavesToken() {
        Scanner scanner = new Scanner("99999999999 5");
        assertFalse(scanner.hasNextInt());
        assertTrue(scanner.hasNextLong());
        assertThrows(InputMismatchException.class, scanner::nextInt);
        assertEquals(99999999999L, scanner.nextLong());
        assertEquals(5, scanner.nextInt());
    }

    @Test
    public void nextLineAfterNextInt() {
        Scanner scanner = new Scanner("42\nhello world\nlast");
        assertEquals(42, scanner.nextInt());
        assertEquals("", scanner.nextLine());
        assertEquals("hello world", scanner.nextLine());
        assertEquals("last", scanner.nextLine());
        assertFalse(scanner.hasNextLine());
        assertThrows(NoSuchElementException.class, scanner::nextLine);
    }

    @Test
    public void nextLineHandlesLineTerminators() {
        Scanner scanner = new Scanner("a\r\nb\rc\n\nd\n");
        assertEquals("a", scanner.nextLine());
        assertEquals("b", scanner.nextLine());
        assertEquals("c", scanner.nextLine());
        assertEquals("", scanner.nextLine());
        assertEquals("d", scanner.nextLine());
        assertFalse(scanner.hasNextLine());
    }

    @Test
    public void nextLineKeepsLeadingSpaces() {
        Scanner scanner = new Scanner("5   tail text  \nnext");
        assertEquals(5, scanner.nextInt());
        assertEquals("   tail text  ", scanner.nextLine());
        assertEquals("next", scanner.next());
    }

    @Test
    public void hasNextDoesNotConsume() {
        Scanner scanner = new Scanner("7 x");
        assertTrue(scanner.hasNext());
        assertTrue(scanner.hasNextInt());
        assertTrue(scanner.hasNextLong());
        assertTrue(scanner.hasNextDouble());
        assertFalse(scanner.hasNextBoolean());
        assertEquals(7, scanner.nextInt());
        assertTrue(scanner.hasNext());
        assertFalse(scanner.hasNextInt());
        assertEquals("x", scanner.next());
    }

    @Test
    public void parsesSignsAndGrouping() {
        Scanner scanner = new Scanner("+8 -9 1,234 -1,000,000");
        assertEquals(8, scanner.nextInt());
        assertEquals(-9, scanner.nextInt());
        assertEquals(1234, scanner.nextInt());
        assertEquals(-1000000, scanner.nextInt());
    }

    @Test
    public void parsesDoubles() {
        Scanner scanner = new Scanner("3.14 -0.5 .25 1e3 2.5E-2 5 NaN Infinity -Infinity 1,234.5");
        assertEquals(3.14, scanner.nextDouble(), 0);
        assertEquals(-0.5, scanner.nextDouble(), 0);
        assertEquals(0.25, scanner.nextDouble(), 0);
        assertEquals(1000.0, scanner.nextDouble(), 0);
        assertEquals(0.025, scanner.nextDouble(), 0);
        assertEquals(5.0, scanner.nextDouble(), 0);
        assertTrue(Double.isNaN(scanner.nextDouble()));
        assertEquals(Double.POSITIVE_INFINITY, scanner.nextDouble(), 0);
        assertEquals(Double.NEGATIVE_INFINITY, scanner.nextDouble(), 0);
        assertEquals(1234.5, scanner.nextDouble(), 0);
    }

    @Test
    public void doubleMismatch() {
        Scanner scanner = new Scanner("1.2.3 text");
        assertFalse(scanner.hasNextDouble());
        assertThrows(InputMismatchException.class, scanner::nextDouble);
        assertEquals("1.2.3", scanner.next());
    }

    @Test
    public void parsesFloatByteShort() {
        Scanner scanner = new Scanner("1.5 100 30000 200 40000");
        assertEquals(1.5f, scanner.nextFloat(), 0);
        assertEquals((byte) 100, scanner.nextByte());
        assertEquals((short) 30000, scanner.nextShort());
        assertFalse(scanner.hasNextByte());
        assertThrows(InputMismatchException.class, scanner::nextByte);
        assertEquals("200", scanner.next());
        assertFalse(scanner.hasNextShort());
        assertEquals("40000", scanner.next());
    }

    @Test
    public void parsesBooleanIgnoringCase() {
        Scanner scanner = new Scanner("true FALSE True maybe");
        assertTrue(scanner.nextBoolean());
        assertFalse(scanner.nextBoolean());
        assertTrue(scanner.nextBoolean());
        assertFalse(scanner.hasNextBoolean());
        assertThrows(InputMismatchException.class, scanner::nextBoolean);
        assertEquals("maybe", scanner.next());
    }

    @Test
    public void radixIsRespected() {
        Scanner scanner = new Scanner("ff 101 -1A 12");
        assertEquals(255, scanner.nextInt(16));
        assertEquals(5, scanner.nextInt(2));
        assertEquals(-26L, scanner.nextLong(16));
        assertEquals(12, scanner.nextInt());
        assertThrows(IllegalArgumentException.class, () -> scanner.nextInt(1));
        assertThrows(IllegalArgumentException.class, () -> scanner.useRadix(37));
    }

    @Test
    public void useRadixAffectsDefaultNext() {
        Scanner scanner = new Scanner("10 z");
        assertSame(scanner, scanner.useRadix(8));
        assertEquals(8, scanner.radix());
        assertEquals(8, scanner.nextInt());
        assertFalse(scanner.hasNextInt());
    }

    @Test
    public void customDelimiter() {
        Scanner scanner = new Scanner("a,b,,c").useDelimiter(",");
        assertEquals("a", scanner.next());
        assertEquals("b", scanner.next());
        assertEquals("", scanner.next());
        assertEquals("c", scanner.next());
        assertFalse(scanner.hasNext());
    }

    @Test
    public void customDelimiterPattern() {
        Scanner scanner = new Scanner("1;2 ;3").useDelimiter("\\s*;\\s*");
        assertEquals(1, scanner.nextInt());
        assertEquals(2, scanner.nextInt());
        assertEquals(3, scanner.nextInt());
        assertEquals("\\s*;\\s*", scanner.delimiter().pattern());
    }

    @Test
    public void defaultDelimiterIsWhitespace() {
        assertEquals("\\p{javaWhitespace}+", new Scanner("").delimiter().pattern());
    }

    @Test
    public void readsInputLargerThanInternalBuffer() {
        StringBuilder text = new StringBuilder();
        long expected = 0;
        for (int i = 1; i <= 3000; ++i) {
            text.append(i).append(i % 7 == 0 ? "\n" : " ");
            expected += i;
        }
        Scanner scanner = new Scanner(text.toString());
        long sum = 0;
        int count = 0;
        while (scanner.hasNextInt()) {
            sum += scanner.nextInt();
            ++count;
        }
        assertEquals(3000, count);
        assertEquals(expected, sum);
    }

    @Test
    public void readsLongLine() {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < 5000; ++i) {
            line.append((char) ('a' + i % 26));
        }
        Scanner scanner = new Scanner(line + "\nnext");
        assertEquals(line.toString(), scanner.nextLine());
        assertEquals("next", scanner.nextLine());
    }

    @Test
    public void closeIsIdempotentAndBlocksFurtherUse() {
        Scanner scanner = new Scanner("1 2");
        scanner.close();
        scanner.close();
        assertThrows(IllegalStateException.class, scanner::hasNext);
        assertThrows(IllegalStateException.class, scanner::next);
        assertThrows(IllegalStateException.class, scanner::nextInt);
        assertThrows(IllegalStateException.class, scanner::nextLine);
        assertThrows(IllegalStateException.class, scanner::hasNextLine);
    }

    @Test
    public void closeClosesSource() {
        boolean[] closed = new boolean[1];
        Reader reader = new StringReader("1") {
            @Override
            public void close() {
                closed[0] = true;
                super.close();
            }
        };
        Scanner scanner = new Scanner(reader);
        assertEquals(1, scanner.nextInt());
        scanner.close();
        assertTrue(closed[0]);
    }

    @Test
    public void readFailureEndsInput() {
        Reader reader = new Reader() {
            private boolean first = true;

            @Override
            public int read(char[] buffer, int offset, int length) throws IOException {
                if (first) {
                    first = false;
                    buffer[offset] = '5';
                    buffer[offset + 1] = ' ';
                    return 2;
                }
                throw new IOException("boom");
            }

            @Override
            public void close() {
            }
        };
        Scanner scanner = new Scanner(reader);
        assertNull(scanner.ioException());
        assertEquals(5, scanner.nextInt());
        assertFalse(scanner.hasNext());
        assertEquals("boom", scanner.ioException().getMessage());
    }

    @Test
    public void iteratesTokens() {
        Scanner scanner = new Scanner("a b c");
        StringBuilder sb = new StringBuilder();
        java.util.Iterator<String> iterator = scanner;
        while (iterator.hasNext()) {
            sb.append(iterator.next());
        }
        assertEquals("abc", sb.toString());
        assertThrows(UnsupportedOperationException.class, scanner::remove);
    }
}
