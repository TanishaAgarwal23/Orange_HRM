package com.orhrm.pages;
 
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
 
public class Login_POM {
	WebDriver driver;
	
	By uesrname=By.name("username");
	By password=By.name("password");
	By submitbutton=By.xpath("//button[@type='submit']");
	By dashboard=By.xpath("//h6[text()='Dashboard']");
	
	By Admin = By.xpath("//*[@id=\"app\"]/div[1]/div[1]/aside/nav/div[2]/ul/li[1]/a");
	By uname = By.xpath("//*[@id=\"app\"]/div[1]/div[2]/div[2]/div/div[1]/div[2]/form/div[1]/div/div[1]/div/div[2]/input");
	//By empname = By.xpath("//*[@id=\"app\"]/div[1]/div[2]/div[2]/div/div[1]/div[2]/form/div[1]/div/div[3]/div/div[2]/div/div/input");
	
	By search = By.xpath("//*[@id=\"app\"]/div[1]/div[2]/div[2]/div/div[1]/div[2]/form/div[2]/button[2]");
	By verify = By.xpath("//*[@id=\"app\"]/div[1]/div[2]/div[2]/div/div[2]/div[2]/div/span");
	By name = By.xpath("//*[@id=\"app\"]/div[1]/div[1]/header/div[1]/div[3]/ul/li/span");
	By logout = By.xpath("//*[@id=\"app\"]/div[1]/div[1]/header/div[1]/div[3]/ul/li/ul/li[4]/a");
 

By adminMenuText = By.xpath("//span[normalize-space()='Admin']");
By jobMenuText   = By.xpath("//span[normalize-space()='Job']");
By jobTitlesLink = By.xpath("//a[normalize-space()='Job Titles']");
By addButton     = By.xpath("//button[normalize-space()='Add']");
By jobTitleInput = By.xpath("//label[normalize-space()='Job Title']/../following-sibling::div//input");
By jobDescText   = By.xpath("//label[normalize-space()='Job Description']/../following-sibling::div//textarea");

By jobNoteText   = By.xpath("//label[normalize-space()='Note']/../following-sibling::div//textarea");
By saveButton    = By.xpath("//button[normalize-space()='Save']");
By jobTitlesHeader = By.xpath("//h6[normalize-space()='Job Titles']");
By successToast    = By.xpath("//p[normalize-space()='Success']");
By userDropdown = By.cssSelector(".oxd-userdropdown");

	public Login_POM(WebDriver driver) {
		
		this.driver=driver;	
		// TODO Auto-generated constructor stub
	}
 
	public void enterusername(String uname)
	{
		driver.findElement(uesrname).sendKeys(uname);
	}
	
	public void enterpassword(String pword)
	{
		driver.findElement(password).sendKeys(pword);
	}
 
	public void clickonsubmit()
	{
		driver.findElement(submitbutton).click();
	}
	
	public boolean dashboardisplayed()
	{
		return driver.findElement(dashboard).isDisplayed();
	}
	public void Admin() {
		 driver.findElement(Admin).click();
	}
	public void uname() {
		driver.findElement(uname).sendKeys("Admin");
	}
	
	public void search() {
	 driver.findElement(search).click();
	}
	public String verify() {
	 String text = driver.findElement(verify).getText();
	 return text;
	}
	public void  click() {
		driver.findElement(name).click();
	}
	public void logout() {
		driver.findElement(logout).click();
	}
	

public void goToAdmin() {
    driver.findElement(adminMenuText).click();
}

public void openJobMenu() {
    driver.findElement(jobMenuText).click();
}

public void openJobTitles() {
    driver.findElement(jobTitlesLink).click();
}

public void clickAddJobTitle() {
    driver.findElement(addButton).click();
}

public void enterJobTitle(String title) {
    driver.findElement(jobTitleInput).sendKeys(title);
}

public void enterJobDescription(String description) {
    driver.findElement(jobDescText).sendKeys(description);
}

public void enterJobNote(String note) {
    driver.findElement(jobNoteText).sendKeys(note);
}

public void saveJobTitle() {
    driver.findElement(saveButton).click();
}

// Optional helpers
public boolean jobTitlesPageVisible() {
    try {
        return driver.findElement(jobTitlesHeader).isDisplayed();

    } catch (Exception e) {
           return false;
       }
   }

   public boolean isJobTitlePresent(String title) {
       // Looks for a cell text matching the title in the table/card list
       String xpath = "//div[contains(@class,'oxd-table-card')]//div[contains(@class,'oxd-table-cell')]//div[normalize-space()='" + title + "']";
       return driver.findElements(By.xpath(xpath)).size() > 0;
   }

public void openUserDropdown() {
    driver.findElement(userDropdown).click();
}
		

}