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
package org.teavm.classlib.java.lang;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.InputMismatchException;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.teavm.classlib.impl.console.StdinBuffer;
import org.teavm.junit.SkipJVM;
import org.teavm.junit.TeaVMTest;

/**
 * System.in over the in-memory buffer. On the JVM System.in is the real standard input, so these tests run on the
 * TeaVM backends only.
 */
@TeaVMTest
@SkipJVM
public class StandardInputTest {
    @AfterEach
    public void clearBuffer() {
        StdinBuffer.set(new byte[0]);
    }

    @Test
    public void readsBytesAndReportsEndOfStream() throws IOException {
        StdinBuffer.set("abÿ");
        assertEquals('a', System.in.read());
        assertEquals('b', System.in.read());
        assertEquals(0xC3, System.in.read());
        assertEquals(0xBF, System.in.read());
        assertEquals(-1, System.in.read());
        assertEquals(-1, System.in.read());
    }

    @Test
    public void emptyBufferIsEndOfStream() throws IOException {
        assertEquals(-1, System.in.read());
        assertEquals(-1, System.in.read(new byte[4]));
        assertEquals(0, System.in.available());
    }

    @Test
    public void readsBlocks() throws IOException {
        StdinBuffer.set(new byte[] { 1, 2, 3, 4, 5 });
        assertEquals(5, System.in.available());
        byte[] buffer = new byte[3];
        assertEquals(3, System.in.read(buffer));
        assertArrayEquals(new byte[] { 1, 2, 3 }, buffer);
        assertEquals(2, System.in.available());
        assertEquals(2, System.in.read(buffer, 1, 2));
        assertArrayEquals(new byte[] { 1, 4, 5 }, buffer);
        assertEquals(-1, System.in.read(buffer, 0, 3));
        assertEquals(0, System.in.read(buffer, 0, 0));
    }

    @Test
    public void rejectsInvalidRange() {
        StdinBuffer.set("abc");
        assertThrows(IndexOutOfBoundsException.class, () -> System.in.read(new byte[2], 1, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> System.in.read(new byte[2], -1, 1));
    }

    @Test
    public void readsAllBytes() throws IOException {
        StdinBuffer.set("hello");
        assertEquals("hello", new String(System.in.readAllBytes(), StandardCharsets.UTF_8));
        assertEquals(0, System.in.readAllBytes().length);
    }

    @Test
    public void setReplacesContentAndRewinds() throws IOException {
        StdinBuffer.set("xy");
        assertEquals('x', System.in.read());
        StdinBuffer.set("z");
        assertEquals('z', System.in.read());
        assertEquals(-1, System.in.read());
    }

    @Test
    public void bufferIsCopied() throws IOException {
        byte[] data = { 'q' };
        StdinBuffer.set(data);
        data[0] = 'w';
        assertEquals('q', System.in.read());
    }

    @Test
    public void readsLinesThroughReader() throws IOException {
        StdinBuffer.set("first\nzażółć\n\nlast");
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        assertEquals("first", reader.readLine());
        assertEquals("zażółć", reader.readLine());
        assertEquals("", reader.readLine());
        assertEquals("last", reader.readLine());
        assertEquals(null, reader.readLine());
    }

    @Test
    public void scannerReadsStandardInput() {
        StdinBuffer.set("3\n10 20 30\nname with spaces\n2.5 end");
        Scanner scanner = new Scanner(System.in);
        int count = scanner.nextInt();
        assertEquals(3, count);
        int sum = 0;
        for (int i = 0; i < count; ++i) {
            sum += scanner.nextInt();
        }
        assertEquals(60, sum);
        assertEquals("", scanner.nextLine());
        assertEquals("name with spaces", scanner.nextLine());
        assertEquals(2.5, scanner.nextDouble(), 0);
        assertTrue(scanner.hasNext());
        assertFalse(scanner.hasNextInt());
        assertEquals("end", scanner.next());
        assertFalse(scanner.hasNext());
    }

    @Test
    public void scannerOnEmptyStandardInput() {
        Scanner scanner = new Scanner(System.in);
        assertFalse(scanner.hasNext());
        assertFalse(scanner.hasNextLine());
        assertThrows(java.util.NoSuchElementException.class, scanner::nextInt);
    }

    @Test
    public void scannerMismatchOnStandardInput() {
        StdinBuffer.set("abc 5");
        Scanner scanner = new Scanner(System.in);
        assertThrows(InputMismatchException.class, scanner::nextInt);
        assertEquals("abc", scanner.next());
        assertEquals(5, scanner.nextInt());
    }
}
