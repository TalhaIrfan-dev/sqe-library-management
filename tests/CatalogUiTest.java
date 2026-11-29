
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.*;

class CatalogUiTest extends ApiTestBase {

    private WebDriver driver;
    private CatalogPage catalogPage;

    @BeforeEach
    void startBrowser() {

        ChromeOptions options = new ChromeOptions();

        // Headless Chrome configuration for local and GitHub Actions testing.
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);

        catalogPage = new CatalogPage(driver);

        catalogPage.open("http://localhost:" + port + "/");
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    // Journey 1: Add a book and verify it appears.
    @Test
    void shouldAddBookAndDisplayItInCatalog() {

        String isbn = "9780132350884";

        catalogPage.addBook(
                "Clean Code",
                isbn,
                "Robert C. Martin",
                3
        );

        String row = catalogPage.getBookRowText(isbn);

        assertTrue(row.contains("Clean Code"));
        assertTrue(row.contains(isbn));
        assertTrue(row.contains("Robert C. Martin"));

        assertEquals(3, catalogPage.getAvailableCopiesDisplay(isbn));
    }

    // Journey 2: Borrow a book and verify available copies decrease.
    @Test
    void shouldBorrowBookAndDecreaseAvailableCopies() {

        String isbn = "9780134685991";

        catalogPage.addBook(
                "Effective Java",
                isbn,
                "Joshua Bloch",
                2
        );

        assertEquals(2, catalogPage.getAvailableCopiesDisplay(isbn));

        catalogPage.borrowBook(isbn);

        catalogPage.waitForAvailableCopies(isbn, 1);

        assertEquals(1, catalogPage.getAvailableCopiesDisplay(isbn));
    }

    // Journey 3: Empty title must be blocked by the UI.
    @Test
    void shouldBlockBookWithEmptyTitleWithoutCallingApi() {

        catalogPage.startFetchCounter();

        catalogPage.addBook(
                "",
                "9780131103627",
                "Dennis Ritchie",
                2
        );

        String error = catalogPage.waitForMessageContaining(
                "Please enter all book details"
        );

        assertTrue(error.contains("Please enter all book details"));

        // UI validation must prevent any API request.
        assertEquals(0, catalogPage.getFetchCallCount());
    }

    // Journey 4: Borrow last copy, then attempt another borrow.
    @Test
    void shouldPreventBorrowingWhenNoCopiesAreAvailable() {

        String isbn = "9780201633610";

        catalogPage.addBook(
                "Design Patterns",
                isbn,
                "Gang of Four",
                1
        );

        assertEquals(1, catalogPage.getAvailableCopiesDisplay(isbn));

        // Borrow the last available copy.
        catalogPage.borrowBook(isbn);

        catalogPage.waitForAvailableCopies(isbn, 0);

        assertEquals(0, catalogPage.getAvailableCopiesDisplay(isbn));

        // Try borrowing again.
        catalogPage.borrowBook(isbn);

        String error = catalogPage.waitForMessageContaining(
                "No copies available"
        );

        assertTrue(error.contains("No copies available"));
        assertEquals(0, catalogPage.getAvailableCopiesDisplay(isbn));
    }
}
