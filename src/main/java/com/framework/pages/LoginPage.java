package com.framework.pages;

import com.microsoft.playwright.Page;

public class LoginPage extends BasePage {
    private static final String USERNAME_SELECTOR = "#user-name";
    private static final String PASSWORD_SELECTOR = "#password";
    private static final String LOGIN_BUTTON_SELECTOR = "#login-button";
    private static final String INVENTORY_PAGE_TITLE = "Swag Labs";

    public LoginPage(Page page) {
        super(page);
    }

    public LoginPage navigateToLogin() {
        page.navigate("https://www.saucedemo.com");
        return this;
    }

    public LoginPage enterUsername(String username) {
        page.fill(USERNAME_SELECTOR, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        page.fill(PASSWORD_SELECTOR, password);
        return this;
    }

    public void login() {
        page.click(LOGIN_BUTTON_SELECTOR);
    }

    public boolean isInventoryVisible() {
        return page.url().contains("inventory") && page.title().contains(INVENTORY_PAGE_TITLE);
    }
}
