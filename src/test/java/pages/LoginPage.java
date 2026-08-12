package pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage {
    private final Page page;

    // Локаторы
    private final String usernameInput = "#username";
    private final String passwordInput = "#password";
    private final String headingTwo = "h2";

    public LoginPage(Page page) {
        this.page = page;
    }

    public void navigate(String baseUrl) {
        page.navigate(baseUrl + "login.html");
    }

    public void login(String username, String password) {
        page.locator(usernameInput).fill(username);
        page.locator(passwordInput).fill(password);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();
    }

    public String getWelcomeMessage() {
        return page.locator(headingTwo).textContent().trim();
    }
}