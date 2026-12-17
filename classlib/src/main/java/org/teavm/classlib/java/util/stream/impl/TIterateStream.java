/*
 *  Copyright 2017 Alexey Andreev.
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
 * Modified in 2026 by qcziii (Apache License 2.0, section 4(b)): the successor is computed on demand.
 * See FORK.md.
 */
package org.teavm.classlib.java.util.stream.impl;

import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public class TIterateStream<T> extends TSimpleStreamImpl<T> {
    private T value;
    private Predicate<? super T> pr;
    private UnaryOperator<T> f;
    private boolean pendingAdvance;
    private boolean finished;

    public TIterateStream(T value, UnaryOperator<T> f) {
        this(value, t -> true, f);
    }

    public TIterateStream(T value, Predicate<? super T> pr, UnaryOperator<T> f) {
        this.value = value;
        this.pr = pr;
        this.f = f;
    }

    @Override
    public boolean next(Predicate<? super T> consumer) {
        while (!finished) {
            if (pendingAdvance) {
                value = f.apply(value);
                pendingAdvance = false;
            }
            if (!pr.test(value)) {
                finished = true;
                break;
            }
            pendingAdvance = true;
            if (!consumer.test(value)) {
                return true;
            }
        }
        return false;
    }
}
