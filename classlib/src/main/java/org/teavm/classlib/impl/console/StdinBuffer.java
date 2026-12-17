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
package org.teavm.classlib.impl.console;

import java.nio.charset.StandardCharsets;

/**
 * Standard input of the program: an in-memory buffer that the integration layer fills before the program starts and
 * that {@code System.in} reads synchronously. When the buffer is exhausted (or was never set), {@code System.in}
 * reports end of stream.
 */
public final class StdinBuffer {
    private static byte[] data = new byte[0];
    private static int position;

    private StdinBuffer() {
    }

    /** Replaces the whole content and rewinds to its start. The array is copied. */
    public static void set(byte[] bytes) {
        data = bytes.clone();
        position = 0;
    }

    /** Replaces the whole content with the UTF-8 encoding of the text and rewinds to its start. */
    public static void set(String text) {
        set(text.getBytes(StandardCharsets.UTF_8));
    }

    public static int available() {
        return data.length - position;
    }

    public static int read() {
        return position < data.length ? data[position++] & 0xFF : -1;
    }

    public static int read(byte[] target, int offset, int length) {
        if (length == 0) {
            return 0;
        }
        int count = Math.min(length, data.length - position);
        if (count <= 0) {
            return -1;
        }
        System.arraycopy(data, position, target, offset, count);
        position += count;
        return count;
    }
}
