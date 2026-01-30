package Project;

import org.openqa.selenium.*;
import org.openqa.selenium.firefox.FirefoxDriver;
// import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class test {
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        // driver = new ChromeDriver();
        driver = new FirefoxDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.manage().window().maximize();
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    @Test
    public void test11() {
        login("Admin", "admin123");
        openAdmin();
        WebElement form = waitForFilterForm();

        setUsername(form, "Admin");
        selectDropdownByLabel(form, "User Role", "Admin");
        selectDropdownByLabel(form, "Status", "Enabled");

        clickFormButton(form, "Search");
        waitForResults();
        List<WebElement> rows = driver.findElements(By.cssSelector("div.oxd-table-body .oxd-table-card"));
        Assert.assertTrue(rows.size() > 0, "Expected at least one row after search.");
        Assert.assertTrue(rows.stream().anyMatch(r -> r.getText().toLowerCase().contains("admin")),
                "Expected at least one row to contain 'Admin'.");

        clickFormButton(form, "Reset");
        String v = findUsernameInput(form).getAttribute("value");
        Assert.assertTrue(v == null || v.isEmpty(), "Username should be cleared after Reset.");

        logout();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
    }

    // ----- Flow -----

    private void login(String user, String pass) {
        driver.get("https://opensource-demo.orangehrmlive.com/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys(user);
        driver.findElement(By.name("password")).sendKeys(pass);
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/dashboard"));
    }

    private void openAdmin() {
        By adminMenu = By.xpath("//span[normalize-space()='Admin']/ancestor::a[1]");
        wait.until(ExpectedConditions.elementToBeClickable(adminMenu)).click();
        wait.until(ExpectedConditions.urlContains("/admin/viewSystemUsers"));
        waitForOverlays();
    }

    private WebElement waitForFilterForm() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//form[.//button[normalize-space()='Search'] and .//button[normalize-space()='Reset']]")
        ));
    }

    private void setUsername(WebElement form, String username) {
        WebElement input = findUsernameInput(form);
        input.clear();
        input.sendKeys(username);
    }

    private WebElement findUsernameInput(WebElement form) {
        List<By> tries = List.of(
            By.xpath(".//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='Username']]//input"),
            By.xpath(".//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='User Name']]//input"),
            By.xpath(".//input[contains(@class,'oxd-input') and not(ancestor::div[contains(@class,'oxd-autocomplete-text-input')])]"),
            By.xpath(".//input")
        );
        for (By by : tries) {
            List<WebElement> els = form.findElements(by);
            if (!els.isEmpty()) return els.get(0);
        }
        throw new NoSuchElementException("Username input not found.");
    }

    private void selectDropdownByLabel(WebElement form, String label, String optionText) {
        // Open the dropdown next to the label
        WebElement dropdown = wait.until(d -> {
            try {
                WebElement dd = form.findElement(By.xpath(
                    ".//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='" + label + "']]//div[contains(@class,'oxd-select-text')]"
                ));
                return (dd.isDisplayed() && dd.isEnabled()) ? dd : null;
            } catch (NoSuchElementException e) { return null; }
        });
        dropdown.click();

        // Wait the listbox, get options and click the normalized match
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div[role='listbox']")));
        List<WebElement> spans = driver.findElements(By.cssSelector("div[role='listbox'] div[role='option'] span"));
        String target = normalize(optionText);
        WebElement match = null;
        for (WebElement s : spans) if (normalize(s.getText()).equals(target)) { match = s; break; }
        if (match == null) for (WebElement s : spans) if (normalize(s.getText()).contains(target)) { match = s; break; }
        if (match == null) {
            List<String> seen = new ArrayList<>();
            for (WebElement s : spans) seen.add(normalize(s.getText()));
            throw new NoSuchElementException("Option '" + optionText + "' not found for '" + label + "'. Options: " + seen);
        }
        match.click();
    }

    private String normalize(String s) { return (s == null) ? "" : s.trim().replaceAll("\\s+"," ").toLowerCase(); }

    private void clickFormButton(WebElement form, String text) {
        WebElement btn = form.findElement(By.xpath(".//button[normalize-space()='" + text + "']"));
        wait.until(ExpectedConditions.elementToBeClickable(btn)).click();
    }

    private void waitForResults() {
        waitForOverlays();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.oxd-table-body")));
    }

    private void waitForOverlays() {
        By overlay = By.cssSelector("div.oxd-loading-spinner, div.oxd-sheet--loader, div.oxd-dialog-backdrop");
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(0));
        try {
            if (!driver.findElements(overlay).isEmpty()) {
                new WebDriverWait(driver, Duration.ofSeconds(15))
                        .until(ExpectedConditions.invisibilityOfElementLocated(overlay));
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofMillis(0));
        }
    }

    private void logout() {
        By userDropdown = By.cssSelector("span.oxd-userdropdown-tab, p.oxd-userdropdown-name");
        wait.until(ExpectedConditions.elementToBeClickable(userDropdown)).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[normalize-space()='Logout']"))).click();
    }
}

