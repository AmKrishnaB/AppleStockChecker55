package org.example;

import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.Set;

public class AppleCookieFetcher {
    public static void main(String[] args) {
        fetchCookieHeader();
    }

    private static final String TARGET_URL =
            "https://www.apple.com/in/shop/buy-iphone/iphone-17/6.3%22-display-256gb-white";

    public static String fetchCookieHeader() {

        ChromeOptions options = new ChromeOptions();

// Use your real Chrome profile path
        options.addArguments("user-data-dir="+System.getProperty("user.dir")+"/Selenium");
        options.addArguments("profile-directory=Selenium-profile");

// Hide automation flags
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        options.addArguments("--disable-blink-features=AutomationControlled");

// Launch real Chrome window
        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get(TARGET_URL);
            Thread.sleep(5000); // wait for cookies to load

            Set<Cookie> cookieSet = driver.manage().getCookies();

            StringBuilder cookieHeader = new StringBuilder();

            for (Cookie ck : cookieSet) {
                cookieHeader.append(ck.getName())
                        .append("=")
                        .append(ck.getValue())
                        .append("; ");
            }

            System.out.println(cookieHeader.toString().trim());

            return cookieHeader.toString().trim();

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        } finally {
            driver.quit();
        }
    }
}
