
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.*;

class WaitExperimentTest extends ApiTestBase {

    private WebDriver driver;
    private CatalogPage page;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();

        // Headless Chrome configuration for GitHub Actions.
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1280,900");

        driver = new ChromeDriver(options);

        page = new CatalogPage(driver);
        page.open("http://localhost:" + port + "/");
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void compareExplicitWaitWithFixedSleep() throws InterruptedException {

        int explicitWaitPasses = 0;
        int fixedSleepPasses = 0;

        System.out.println("\n--- Explicit Wait Experiment ---");

        // Run explicit-wait test five times.
        for (int i = 1; i <= 5; i++) {
            String isbn = "978000000000" + i;

            page.addBook(
                    "Explicit Wait Book " + i,
                    isbn,
                    "Test Author",
                    1
            );

            page.borrowBook(isbn);

            // Wait until available copies become zero.
            page.waitForAvailableCopies(isbn, 0);

            explicitWaitPasses++;

            System.out.println("Explicit Wait Run " + i + ": PASS");
        }

        System.out.println("\n--- Fixed 200ms Sleep Experiment ---");

        // Run fixed-sleep test five times.
        for (int i = 1; i <= 5; i++) {
            String isbn = "97800000000" + (10 + i);

            page.addBook(
                    "Fixed Sleep Book " + i,
                    isbn,
                    "Test Author",
                    1
            );

            page.borrowBook(isbn);

            // Fixed delay of 200 milliseconds.
            Thread.sleep(200);

            // Read current displayed copies without waiting for the update.
            int displayedCopies = page.getAvailableCopiesDisplay(isbn);

            boolean passed = displayedCopies == 0;

            if (passed) {
                fixedSleepPasses++;
            }

            System.out.println(
                    "Fixed Sleep Run " + i + ": " +
                    (passed ? "PASS" : "FAIL") +
                    " (displayed copies: " + displayedCopies + ")"
            );

            // Wait for the request to finish before the next run.
            page.waitForAvailableCopies(isbn, 0);
        }

        System.out.println("\n--- Experiment Results ---");

        System.out.println(
                "Explicit Wait: " + explicitWaitPasses + "/5 passed"
        );

        System.out.println(
                "Fixed 200ms Sleep: " + fixedSleepPasses + "/5 passed"
        );

        assertEquals(
                5,
                explicitWaitPasses,
                "All explicit-wait runs should pass."
        );
    }
}
