package com.framework.core;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Page;

public class PlaywrightManager {
    private static PlaywrightManager instance;
    private final Playwright playwright;
    private final Browser browser;

    private PlaywrightManager() {
        playwright = Playwright.create();
        ConfigManager config = ConfigManager.getInstance();
        boolean headed = config.isBrowserHeaded();
        String channel = config.getBrowserChannel();
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(!headed);
        if (channel != null && !channel.isEmpty()) {
            options.setChannel(channel);
        }
        browser = playwright.chromium().launch(options);
    }

    public static PlaywrightManager getInstance() {
        if (instance == null) {
            synchronized (PlaywrightManager.class) {
                if (instance == null) {
                    instance = new PlaywrightManager();
                }
            }
        }
        return instance;
    }

    public Page createPage() {
        return browser.newPage();
    }

    public void close() {
        browser.close();
        playwright.close();
    }
}
