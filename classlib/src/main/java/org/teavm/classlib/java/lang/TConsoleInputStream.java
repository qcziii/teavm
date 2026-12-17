/*
 *  Copyright 2015 Alexey Andreev.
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
/*
 * Modified in 2026 by qcziii (Apache License 2.0, section 4(b)): System.in reads from an in-memory buffer.
 * See FORK.md.
 */
package org.teavm.classlib.java.lang;

import java.io.IOException;
import org.teavm.classlib.impl.console.StdinBuffer;
import org.teavm.classlib.java.io.TInputStream;

class TConsoleInputStream extends TInputStream {
    @Override
    public int read(byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (off < 0 || len < 0 || len > b.length - off) {
            throw new IndexOutOfBoundsException();
        }
        return StdinBuffer.read(b, off, len);
    }

    @Override
    public int read() throws IOException {
        return StdinBuffer.read();
    }

    @Override
    public int available() throws IOException {
        return StdinBuffer.available();
    }
}
