package playwright;

import com.microsoft.playwright.*;
import org.junit.jupiter.api.*;

import pages.LoginPage;
import utils.ConfigReader;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class FashionPagesCheck {
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        playwright = Playwright.create();

        // Гибкое чтение браузера: CLI -> Config File -> Chromium (по умолчанию)
        String browserName = ConfigReader.getProperty("browser", "chromium").toLowerCase();
        boolean isHeadless = Boolean.parseBoolean(ConfigReader.getProperty("headless", "false"));

        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(isHeadless);

        switch (browserName) {
            case "firefox":
                browser = playwright.firefox().launch(options);
                break;
            case "webkit":
                browser = playwright.webkit().launch(options);
                break;
            case "chromium":
            default:
                browser = playwright.chromium().launch(options);
                break;
        }

        context = browser.newContext();
        page = context.newPage();

        // Читаем базвый URL согласно выбранному окружению (env=local / prod)
        baseUrl = ConfigReader.getBaseUrl();
    }

    @Test
    @DisplayName("Should successfully open the main page without console errors")
    void shouldOpenMainPage() {
        List<String> consoleErrors = new ArrayList<>();

        page.onConsoleMessage(msg -> {
            if ("error".equals(msg.type())) {
                consoleErrors.add(msg.text());
            }
        });

        Response response = page.navigate(baseUrl);

        Assertions.assertNotNull(response);
        Assertions.assertTrue(response.status() >= 200 && response.status() < 400, "Unexpected status code");
        Assertions.assertTrue(page.url().contains("fashionhub"));

        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("target/main_page.png")));
        Assertions.assertTrue(consoleErrors.isEmpty(), "Console errors found: " + consoleErrors);
    }

    @Test
    @DisplayName("Should successfully login with valid credentials")
    void loginPage() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.navigate(baseUrl);
        loginPage.login("demouser", "fashion123");

        Assertions.assertEquals("Welcome, demouser!", loginPage.getWelcomeMessage());
        Assertions.assertTrue(page.url().contains("account"));

        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("target/login_success.png")));
    }

    @AfterEach
    void tearDown() {
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}