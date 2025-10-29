# Implementation: Simplifying a unit test using the ddmin algorithm

This repository contains a self-contained Maven project that demonstrates how to
minimise failing JUnit tests using the classic `ddmin` algorithm. It follows the
CS 6720 assignment requirements and showcases the workflow on two independent
regressions:

* **Trailing colon handling** – the historical defect in `routines.UrlValidator`
  that incorrectly accepted authorities ending in a colon. The regression test
  `UrlValidatorTest#testValidator276` captures the simplified scenario produced by
  the reducer.
* **Calculator subtraction** – the earlier bug in
  `com.example.calculator.Calculator` where subtraction returned a value that was
  off by one. The reducer distilled the failure into
  `CalculatorTest#testSubtractionMaintainsIdentity`.

Both tests started life as intentionally noisy methods with many statements that
were irrelevant for triggering the defect. The reducer in `com.example.ddmin`
trims them down to the smallest subset of statements that still reproduces the
behaviour before the bugs were fixed. The minimal versions remain in the project
as high-signal regression tests.

## Project layout

```
src/main/java
  ├── com/example/calculator/Calculator.java   # Calculator operations
  ├── com/example/ddmin                        # ddmin implementation
  └── routines/UrlValidator.java               # URL validator regression fix

src/test/java/com/example/tests
  ├── CalculatorTest.java                      # Reduced regression test for subtraction
  └── UrlValidatorTest.java                    # Reduced regression test for URL handling

samples/original-tests                         # Copies of the pre-reduction tests
simplified-tests                               # Auto-generated reduced tests
```

The reducer only performs deletions, as required by the assignment, and relies on
the `javaparser` library to work at the statement level. It invokes Maven to run a
single test method after every candidate mutation and keeps the variant only if the
failure is preserved. Once the defect has been repaired, those reduced tests
continue to execute as lean regression checks.

## Running ddmin

1. Copy one of the sample tests back into the active test directory. For example,
   reset the URL validator test to its verbose form:

   ```bash
   cp samples/original-tests/UrlValidatorTest_original.java \
      src/test/java/com/example/tests/UrlValidatorTest.java
   ```

2. Execute the reducer via the Maven Exec plugin. The command below minimises
   `testValidator276` and writes the reduced version to the `simplified-tests`
   directory (which is also where the repository stores the already minimised
   result). If you want to observe the algorithm on a failing test, temporarily
   reintroduce the historical defect (for example by changing the return value in
   `UrlValidator` as discussed in the assignment prompt):

   ```bash
   mvn -q exec:java \
     -Dexec.args="src/test/java/com/example/tests/UrlValidatorTest.java \
                  com.example.tests.UrlValidatorTest testValidator276 \
                  -- mvn -Dtest=UrlValidatorTest#testValidator276 test"
   ```

3. Repeat the same flow for the calculator regression test (again, reintroducing
   the old subtraction bug if you would like to see the reducer working against a
   failure):

   ```bash
   cp samples/original-tests/CalculatorTest_original.java \
      src/test/java/com/example/tests/CalculatorTest.java

   mvn -q exec:java \
     -Dexec.args="src/test/java/com/example/tests/CalculatorTest.java \
                  com.example.tests.CalculatorTest testSubtractionMaintainsIdentity \
                  -- mvn -Dtest=CalculatorTest#testSubtractionMaintainsIdentity test"
   ```

During the reduction the test under investigation continues to fail, which is the
objective of the algorithm. The final minimised versions are copied to the
`simplified-tests` directory and left in-place under `src/test/java` so the repository
shows the final reduced test cases.

For a peek at a real reduction session, see
`documentation/urlvalidator-ddmin-run.txt`, which captures the early iterations of
`ddmin` removing statements from the verbose `testValidator276` until the test body has
been whittled down to the three statements stored in version control.

## What the tests cover

* `UrlValidator` now correctly rejects authorities that contain an empty port
  segment. The reduced test demonstrates the regression case that originally
  exposed the bug by asserting that `"http://example.com:/docs/resource"` is
  invalid.
* `Calculator#subtract` returns the mathematically correct result. The reduced
  test ensures that `subtract(20, 10)` produces `10`.

The reducer therefore still has two independent scenarios to minimise, and the
project keeps their reduced forms under version control as documentation of the
debugging process.
