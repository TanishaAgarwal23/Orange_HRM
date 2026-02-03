package Project;

import java.io.IOException;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.ohrhm.Base.BaseTest;
import com.orhrm.pages.Login_POM;
import com.orhrm.utilities.Screenshotutil;
import com.orhrm.utilities.configreader;
import com.orhrm.utilities.extentmanager;

public class login_test extends BaseTest {

    ExtentReports extent = extentmanager.getreport();

    @Test
    public void loginTestWithValidCredential() throws IOException {
        System.out.println("Before Test executed");
        String url = configreader.getproperty("url");
        driver.get(url);

        ExtentTest test = extent.createTest("login test");
        Login_POM obj = new Login_POM(driver);
        obj.enterusername("Admin");
        obj.enterpassword("admin123");
        obj.clickonsubmit();
        obj.Admin();
        obj.uname();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        obj.search();
        String textt = obj.verify();
        System.out.println(textt);
        obj.click();
        obj.logout();
        
        String ss = Screenshotutil.capturescreenshot(driver);
        
        test.pass("Test passed").addScreenCaptureFromPath(ss);
        
        
        extent.flush();
    } // <-- properly close the first test method

    /**
     * NEW: Admin -> Job -> Job Titles -> Add -> Verify -> Logout
     * Requires the new helper methods you added in Login_POM:
     * goToAdmin(), openJobMenu(), openJobTitles(),
     * clickAddJobTitle(), enterJobTitle(), enterJobDescription(),
     * enterJobNote(), saveJobTitle(), jobTitlesPageVisible(),
     * isJobTitlePresent(String), openUserDropdown()
     */
    @Test
    public void createJobTitleAndVerifyTest() throws IOException {
        ExtentTest test = extent.createTest("Admin: Create Job Title & Verify");

        // Step 1: Open URL and login
        String url = configreader.getproperty("url");
        driver.get(url);

        Login_POM obj = new Login_POM(driver);
        obj.enterusername("Admin");
        obj.enterpassword("admin123");
        obj.clickonsubmit();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h6[normalize-space()='Dashboard']")));
        } catch (Exception ignored) {}

        // Step 2: Navigate Admin -> Job -> Job Titles
        obj.goToAdmin();
        obj.openJobMenu();
        obj.openJobTitles();

        // Step 3: Add new Job Title
        obj.clickAddJobTitle();
        String jobTitle = "QA Engineer " + System.currentTimeMillis();
        obj.enterJobTitle(jobTitle);
        obj.enterJobDescription("Created by automation script.");
        obj.enterJobNote("Demo test data.");
        obj.saveJobTitle();

        // --- IMPORTANT: Stabilize after Save ---
        // Try waiting for a success toast; if not present, still proceed.
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[normalize-space()='Success']")));
        } catch (Exception ignored) {}

        // Some builds remain on the form after save; to be robust, re-open the list.
        obj.goToAdmin();
        obj.openJobMenu();
        obj.openJobTitles();

        // Step 4: Verify it’s visible in the list
        // Optional wait for the header to be visible
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h6[normalize-space()='Job Titles']")));
        } catch (Exception ignored) {}

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        Assert.assertTrue(obj.jobTitlesPageVisible(), "Job Titles page header not visible after Save/navigation");
        Assert.assertTrue(obj.isJobTitlePresent(jobTitle), "New Job Title not found in list: " + jobTitle);
        test.pass("Job Title created and verified: " + jobTitle);

        // Step 5: Logout (open dropdown first so locator is clickable)
       obj.openUserDropdown();
        obj.logout();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
      //  test.pass("Logout successful");
       
        String ss = Screenshotutil.capturescreenshot(driver);
        test.pass("Test passed").addScreenCaptureFromPath(ss);
        
  
        extent.flush();
        
    }
    }
