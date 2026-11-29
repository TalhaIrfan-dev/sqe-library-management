
# Selenium Testing Notes – Lab 13

## 1. Experiment Objective

The objective of this experiment was to compare Selenium explicit waits with fixed delays when testing asynchronous UI updates.

A one-second artificial delay was introduced in the borrow API endpoint using the system property `lab13.borrowDelay`.

## 2. Experiment Setup

- Application: LibraryHub (Spring Boot)
- Testing framework: JUnit 5
- Browser automation: Selenium WebDriver (Java)
- Browser: Google Chrome
- Simulated API delay: 1000 milliseconds
- Fixed sleep duration: 200 milliseconds
- Number of repetitions: 5 for each approach

## 3. Explicit Wait Experiment

The Selenium test used `waitForAvailableCopies()` to wait until the displayed available copies became zero after borrowing a book.

Command:

```bash
mvn "-Dtest=WaitExperimentTest" "-Dlab13.borrowDelay=true" test
```

Results:

| Run | Result |
|---|---|
| 1 | PASS |
| 2 | PASS |
| 3 | PASS |
| 4 | PASS |
| 5 | PASS |

**Total: 5/5 passed (100%)**

## 4. Fixed Sleep Experiment

The second approach used `Thread.sleep(200)` before checking the displayed available copies.

Results:

| Run | Result |
|---|---|
| 1 | FAIL |
| 2 | FAIL |
| 3 | FAIL |
| 4 | FAIL |
| 5 | FAIL |

**Total: 0/5 passed (0%)**

The fixed delay was insufficient because the simulated API response took approximately one second. The UI was checked before the asynchronous borrowing operation had completed.

## 5. Comparison

| Approach | Passed | Failed |
|---|---:|---:|
| Explicit Wait | 5 | 0 |
| Fixed 200 ms Sleep | 0 | 5 |

## 6. Conclusion

The experiment demonstrated that explicit waits are more reliable for Selenium UI testing involving asynchronous operations.

Explicit waits synchronize the test with the expected UI condition, whereas fixed sleeps use an arbitrary delay that may be insufficient or unnecessarily long.

Therefore, explicit waits are preferred for the LibraryHub Selenium UI tests.
