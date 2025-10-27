# Implementation: Simplifying a unit test using the ddmin algorithm

This repository contains a self-contained Maven project that demonstrates how to
minimise failing JUnit tests using the classic `ddmin` algorithm. It follows the
CS 6720 assignment requirements and showcases the workflow on two independent
bugs:

* **Bug 1** – a defect in `routines.UrlValidator` that incorrectly accepts
  authorities with trailing colons. The failing regression test is
  `UrlValidatorTest#testValidator276`.
* **Bug 2** – a bug in `com.example.calculator.Calculator` where subtraction
  returns a value that is off by one. The failing regression test is
  `CalculatorTest#testSubtractionMaintainsIdentity`.

Both tests start as intentionally noisy methods with many statements that are
irrelevant for the failure. The reducer in `com.example.ddmin` trims them down to
the smallest subset of statements that still reproduces the failures.

## Project layout

```
src/main/java
  ├── com/example/calculator/Calculator.java   # Buggy subtraction logic
  ├── com/example/ddmin                        # ddmin implementation
  └── routines/UrlValidator.java               # Buggy URL validator

src/test/java/com/example/tests
  ├── CalculatorTest.java                      # Failing JUnit test for bug 2
  └── UrlValidatorTest.java                    # Failing JUnit test for bug 1

samples/original-tests                         # Copies of the pre-reduction tests
simplified-tests                               # Auto-generated reduced tests
```

The reducer only performs deletions, as required by the assignment, and relies on
the `javaparser` library to work at the statement level. It invokes Maven to run a
single test method after every candidate mutation and keeps the variant only if the
failure is preserved.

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
   result):

   ```bash
   mvn -q exec:java \
     -Dexec.args="src/test/java/com/example/tests/UrlValidatorTest.java \
                  com.example.tests.UrlValidatorTest testValidator276 \
                  -- mvn -Dtest=UrlValidatorTest#testValidator276 test"
   ```

3. Repeat the same flow for the calculator regression test:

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

## Why the tests fail

* `UrlValidator` incorrectly returns `true` whenever the authority component contains a
  colon. The reduced test demonstrates that the string
  `"http://example.com:/docs/resource"` is accepted, violating the expected behaviour.
* `Calculator#subtract` increments the difference by one. The reduced test shows that
  `subtract(20, 10)` returns `11` instead of `10`.

The reducer therefore has two distinct failing examples to work with, fulfilling the
assignment requirement.
