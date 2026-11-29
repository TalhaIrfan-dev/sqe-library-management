
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CatalogPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By titleInput = By.id("title-input");
    private final By isbnInput = By.id("isbn-input");
    private final By authorInput = By.id("author-input");
    private final By copiesInput = By.id("copies-input");
    private final By addButton = By.id("add-btn");
    private final By message = By.id("message");

    public CatalogPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String url) {
        driver.get(url);
    }

    public void addBook(String title, String isbn,
                        String author, int copies) {

        wait.until(ExpectedConditions.visibilityOfElementLocated(titleInput))
                .sendKeys(title);

        driver.findElement(isbnInput).sendKeys(isbn);
        driver.findElement(authorInput).sendKeys(author);
        driver.findElement(copiesInput).sendKeys(String.valueOf(copies));

        driver.findElement(addButton).click();
    }

    public String getBookRowText(String isbn) {
        WebElement row = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.id("row-" + isbn)
                )
        );

        return row.getText();
    }

    public int getAvailableCopiesDisplay(String isbn) {
        By copiesLocator = By.cssSelector(
                "#row-" + isbn + " .available-copies"
        );

        String value = wait.until(
                ExpectedConditions.visibilityOfElementLocated(copiesLocator)
        ).getText();

        return Integer.parseInt(value.trim());
    }

    public void waitForAvailableCopies(String isbn, int expectedCopies) {
        By copiesLocator = By.cssSelector(
                "#row-" + isbn + " .available-copies"
        );

        wait.until(ExpectedConditions.textToBe(
                copiesLocator, String.valueOf(expectedCopies)
        ));
    }

    public void borrowBook(String isbn) {
        By borrowButton = By.id("borrow-btn-" + isbn);

        wait.until(ExpectedConditions.elementToBeClickable(borrowButton))
                .click();
    }

    public String getMessage() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(message)
        ).getText();
    }

    public String waitForMessageContaining(String expectedText) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                message, expectedText
        ));

        return driver.findElement(message).getText();
    }

    public void startFetchCounter() {
        ((JavascriptExecutor) driver).executeScript(
                "window.__fetchCalls = 0;" +
                "const originalFetch = window.fetch;" +
                "window.fetch = function(...args) {" +
                "window.__fetchCalls++;" +
                "return originalFetch.apply(this, args);" +
                "};"
        );
    }

    public int getFetchCallCount() {
        return ((Number) ((JavascriptExecutor) driver).executeScript(
                "return window.__fetchCalls || 0;"
        )).intValue();
    }
}
