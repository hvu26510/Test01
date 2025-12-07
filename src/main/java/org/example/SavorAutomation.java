package org.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

public class SavorAutomation {

    // ============================
    // HELPER GIỐNG C# DOMHELPERS
    // ============================

    // SafeFind → WebElement tồn tại
    public static WebElement safeFind(WebDriver driver, By by, int timeoutSec) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
        return wait.until(ExpectedConditions.presenceOfElementLocated(by));
    }

    // SafeClickable → click OK
    public static WebElement safeClickable(WebDriver driver, By by, int timeoutSec) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    // Scroll vào giữa rồi click, nếu fail → click bằng JS
    public static void scrollIntoViewAndClick(WebDriver driver, WebElement el) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        try {
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
            el.click();
        } catch (Exception ignored) {
            js.executeScript("arguments[0].click();", el);
        }
    }

    // ============================
    // HÀM MAIN — chạy automation
    // ============================
    public static void main(String[] args) {

        WebDriverManager.chromedriver().setup(); // auto tải driver

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized"); // mở full màn hình

        WebDriver driver = new ChromeDriver(options);

        try {
            driver.navigate().to("https://www.savor.vn/");
            tryClosePopups(driver);

            // PHẦN 1
            themGioHang(driver);

            // PHẦN 2
            datHang(driver);

            System.out.println("Hoàn thành 2 tác vụ!");

        } catch (Exception ex) {
            System.out.println("LỖI: " + ex.getMessage());
        } finally {
            driver.quit();
        }
    }

    // ============================
    // HÀM 1: THÊM SẢN PHẨM
    // ============================
    public static void themGioHang(WebDriver driver) {

        driver.navigate().to("https://www.savor.vn/products/combo-best-seller/");
        tryClosePopups(driver);

        By addToCartBy = By.xpath("//button[contains(.,'Thêm vào giỏ')]");
        WebElement btn = safeClickable(driver, addToCartBy, 12);
        scrollIntoViewAndClick(driver, btn);

        driver.navigate().to("https://www.savor.vn/checkout");
    }

    // ============================
    // HÀM 2: ĐẶT BÁNH HỎA TỐC
    // ============================
    public static void datHang(WebDriver driver) {

        driver.navigate().to("https://www.savor.vn/checkout");
        tryClosePopups(driver);

        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions ac = new Actions(driver);

        // HỌ TÊN
        w.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[name='orderCustomer.name']")))
                .sendKeys("Nguyen Van A");

        // SỐ ĐIỆN THOẠI
        w.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[name='orderCustomer.cellphone']")))
                .sendKeys("0912345678");

        // Checkbox helper
        java.util.function.Consumer<String> check = (text) -> {
            try {
                WebElement e = w.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//label[normalize-space()='" + text + "']" +
                                "/ancestor::div[contains(@class,'leading-none')]" +
                                "/preceding-sibling::button[@role='checkbox']")));
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", e);
                e.click();
            } catch (Exception ignored) {
            }
        };

        check.accept("Giống người đặt hàng");
        check.accept("Lấy tại cửa hàng");

        // Mở combobox helper
        java.util.function.Consumer<By> combo = (by) -> {
            try {
                WebElement e = w.until(ExpectedConditions.elementToBeClickable(by));
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", e);
                e.click();
                ac.sendKeys(Keys.ARROW_DOWN).sendKeys(Keys.ENTER).perform();
            } catch (Exception ignored) {
            }
        };

        // CHỌN CỬA HÀNG
        combo.accept(By.xpath("//label[contains(.,'Cửa hàng')]/following::button[@role='combobox'][1]"));

        // GHI CHÚ + GIỜ NHẬN (tùy giao diện)
        try {
            w.until(ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector("input[name='orderNote']")))
                    .sendKeys("Lấy tại cửa hàng chi nhánh đầu tiên!");

            combo.accept(By.xpath("//label[contains(normalize-space(),'Giờ nhận')]/following::button[@role='combobox'][1]"));
        } catch (Exception ignored) {}

        // NÚT ĐẶT HÀNG
        WebElement submit = w.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[@type='submit' and contains(.,'Đặt hàng')]")
                )
        );

        js.executeScript("arguments[0].scrollIntoView({block:'center'});", submit);
        submit.click();
    }

    // ============================
    // ĐÓNG POPUP
    // ============================
    public static void tryClosePopups(WebDriver driver) {
        try {
            List<By> popups = Arrays.asList(
                    By.xpath("//button[contains(.,'Đồng ý') or contains(.,'Chấp nhận')]"),
                    By.cssSelector(".btn-close, .close, .modal-close"),
                    By.xpath("//*[text()='×' or text()='Đóng' or text()='✕']")
            );

            for (By by : popups) {
                List<WebElement> els = driver.findElements(by);
                for (WebElement el : els) {
                    scrollIntoViewAndClick(driver, el);
                }
            }
        } catch (Exception ignored) {}
    }
}
