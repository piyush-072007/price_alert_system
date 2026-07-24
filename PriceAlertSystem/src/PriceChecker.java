import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PriceChecker {

    public double checkPrice(String productLink) {

        WebDriver driver = new ChromeDriver();

        try {

            driver.manage().window().maximize();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));

            driver.get(productLink);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            String[] selectors = {

                    "span.a-price.aok-align-center span.a-price-whole",
                    "span.a-price-whole",
                    "span.a-price span.a-offscreen",
                    ".apexPriceToPay span.a-offscreen"

            };

            String priceText = null;

            for (String selector : selectors) {

                try {

                    WebElement element = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(
                                    By.cssSelector(selector)));

                    priceText = element.getText();

                    if (priceText != null && !priceText.isEmpty()) {
                        break;
                    }

                } catch (Exception ignored) {
                }
            }

            if (priceText == null || priceText.isEmpty()) {

                List<WebElement> prices =
                        driver.findElements(By.cssSelector("span.a-offscreen"));

                for (WebElement e : prices) {

                    String txt = e.getText();

                    if (txt.contains("₹")) {
                        priceText = txt;
                        break;
                    }
                }
            }

            if (priceText == null || priceText.isEmpty()) {

                throw new Exception("Price Not Found");

            }

            priceText = priceText
                    .replace("₹", "")
                    .replace(",", "")
                    .trim();

            double price = Double.parseDouble(priceText);

            System.out.println("--------------------------------");
            System.out.println("Current Price : ₹" + price);
            System.out.println("--------------------------------");

            return price;

        } catch (Exception e) {

            System.out.println("Price Fetch Failed!");
            e.printStackTrace();
            return -1;

        } finally {

            driver.quit();

        }

    }
}