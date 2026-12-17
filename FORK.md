# Fork of TeaVM with class library compatibility fixes

This repository is a fork of [konsoletyper/teavm](https://github.com/konsoletyper/teavm), maintained by qcziii. It is
distributed under the Apache License 2.0 (see `LICENSE` and `NOTICE`). It is not affiliated with the upstream project.

Do not open pull requests, issues or comments in the upstream repository on behalf of this branch. The upstream project
has its own class library contribution policy (see upstream `.github/CONTRIBUTING.md`); the changes here are kept in
the fork only.

## Branches

- `master` is left in the state it had when the fork was created. It is not updated, and the upstream CI workflow
  (which reacts to pushes to `master`, `release-**` and `check-**`) is not triggered by work in this fork.
- `compat/main` is the integration branch: one pinned upstream commit plus a linear stack of our commits (one commit
  per fix, each with a test). It is updated by rebase onto a newer upstream commit, never by merge.
- `fix/classlib-compat-batch` keeps the original six commits as a trace.

## Base

- Upstream commit: `630bd7c60a09084fe62d6dc27bc9ba491632e481` (konsoletyper/teavm, `master`).
- Project version: `0.18.0-compat.2` on the release commit (upstream `0.18.0-SNAPSHOT`). Release tags have the form `v<upstream version>-compat.N`
  (for example `v0.18.0-compat.1`). Tags are immutable; a corrected release gets a new N.

## Fixes

Each fix has a test that fails before the change and passes after it. Files changed by a fix (the class library files and
the test files listed in the table) carry a modification
notice in the header (Apache License 2.0, section 4(b)). The notices are added by two commits at the end of the stack
(the first for the class library files, the second for the test files).

| Commit | Class | Test | Change |
|---|---|---|---|
| `2ec9e82` | `TAbstractList` | `ArrayListTest` | `ListIterator` throws `NoSuchElementException` when exhausted |
| `e3dc83b` | `TAbstractList` | `ArrayListTest` | `ListIterator.add` keeps the traversal bound in sync |
| `f1aba87` | `TObjects` | `ArraysTest` | `Objects.deepEquals` compares `long[]` by contents |
| `e91bab5` | `TSimpleStreamImpl`, `TSkippingStreamImpl` | `StreamTest` | `Stream.skip(long)` keeps the full distance |
| `d434cac` | `org.threeten.bp.Duration` | `TestDuration` | `Duration.toHoursPart()`, `toMinutesPart()` |
| `d71c2c6` | `TReader` | `BufferedReaderTest` | `Reader.transferTo(Writer)` |

Additions of the T308c step (each in its own commit on top of the stack, with tests):

| Class | Test | Change |
|---|---|---|
| `TScanner`, `TInputMismatchException` | `ScannerTest` | `java.util.Scanner` and `InputMismatchException`, ported from Apache Harmony (see below) |
| `TConsoleInputStream`, `StdinBuffer` | `StandardInputTest` | `System.in` reads synchronously from an in-memory buffer set before the program starts |
| `org.threeten.bp.Duration` | `TestDuration` | `toHoursPart()` and `toMinutesPart()` rewritten from `getSeconds()` (similarity audit of the first version) |

Additions of the compat.2 step (no OpenJDK sources were read for this step. `Stream.ofNullable` and `Duration.toSecondsPart()` were written from the Java 25 API specification; the `TIterateStream` change and the two `Pattern` predicates come from earlier project drafts prepared in an environment without OpenJDK sources, with identifiers renamed. Apache Harmony, being a Java 6 library, has no counterpart of these methods, so nothing was ported and `NOTICE` is unchanged):

| Class | Test | Change |
|---|---|---|
| `TPattern` | `PatternTest` | `Pattern.asPredicate()` and `asMatchPredicate()` |
| `TStream` | `StreamTest` | `Stream.ofNullable(T)` |
| `TIterateStream` | `StreamTest` | `Stream.iterate` computes the successor only when the next element is requested |
| `org.threeten.bp.Duration` | `TestDuration` | `toSecondsPart()` |

## Code ported from Apache Harmony

Apache Harmony (Apache License 2.0) is the one allowed source of ported code. Ported files keep the Apache Software
Foundation header, carry a modification notice (section 4(b)) and have an entry in `NOTICE`.

- Source: `https://github.com/apache/harmony-classlib`, revision `ee663b95e84093405985d9557a925b651a0f69b3`
  (2010-02-12), `modules/luni/src/main/java/java/util/Scanner.java` and `.../InputMismatchException.java`.
- `TScanner` (classlib): trimmed to the constructors for `String`, `InputStream` (UTF-8 or a named charset) and
  `Readable`, `close`, `delimiter`, `useDelimiter`, `useRadix`, `radix`, `locale`, `ioException`, `hasNext*`, `next`,
  `next<Type>` and `nextLine`. Removed: `File` and channel constructors, `BigDecimal`/`BigInteger`, `findInLine`,
  `findWithinHorizon`, `skip`, `match`, `next(Pattern)`, `next(String)`, `useLocale`, and the Harmony message catalog.
  Number patterns are built once per radix instead of on every call; `null` prefixes and suffixes returned by TeaVM's
  `DecimalFormat` are treated as empty. The scanning algorithm is unchanged.
- `TInputMismatchException`: ported as is, renamed.

## Standard input

`System.in` is a synchronous stream over an in-memory buffer. The integration layer fills it before the program
starts with `org.teavm.classlib.impl.console.StdinBuffer.set(byte[])` or `set(String)` (UTF-8); a program that starts
without it sees an empty input (end of stream, no exception). There is no asynchronous API and no `System.setIn`.

Similarity audit against OpenJDK (before every release): the first six fixes were audited once; only the `Duration`
parts fix was judged too similar and has been rewritten (T308c). The rewrite, the code ported from Apache Harmony, the
standard input buffer and all changed test methods were audited again before release `0.18.0-compat.1`; no fragment was
judged too similar. The additions of `0.18.0-compat.2` (including the short methods `Duration.toSecondsPart()`,
`Pattern.asPredicate()` and `asMatchPredicate()`) were audited once more before release `0.18.0-compat.2`; no fragment
was judged too similar.

## Releases

Each tag has a GitHub Release with `teavm-<version>-maven-repo.zip` (the Maven repository layout produced by
`publishAllPublicationsToTeavmRepository`, usable as a `file:` or `https:` repository), `SHA256SUMS`, `LICENSE`, `NOTICE`
and this file. The release is built from the tagged commit in a container without OpenJDK sources. Applications pin the
version and the SHA-256 of the archive, never "latest". The binaries are not published to Maven Central and have no
connection with the upstream release process.

## Rules

- Apache License 2.0 only. No GPL or LGPL code in this repository.
- Code taken from another project keeps its original header and gets a `NOTICE` entry; Apache Harmony is an allowed
  source when its license and headers are preserved.
- Changed files get a modification notice (section 4(b)) and an entry in the table above.
- No pull requests to the upstream repository from this branch.
