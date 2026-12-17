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
- Project version: `0.18.0-SNAPSHOT`. Release tags have the form `v<upstream version>-compat.N`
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

Similarity audit against OpenJDK (before every release): not yet performed for these fixes.

## Rules

- Apache License 2.0 only. No GPL or LGPL code in this repository.
- Code taken from another project keeps its original header and gets a `NOTICE` entry; Apache Harmony is an allowed
  source when its license and headers are preserved.
- Changed files get a modification notice (section 4(b)) and an entry in the table above.
- No pull requests to the upstream repository from this branch.
