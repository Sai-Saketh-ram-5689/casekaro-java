package com.casekaro.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

public final class CasekaroContext implements AutoCloseable {
  private final Playwright playwright;
  private final Browser browser;
  private final BrowserContext browserContext;
  private final Page page;

  private CasekaroContext(Playwright playwright, Browser browser, BrowserContext browserContext, Page page) {
    this.playwright = playwright;
    this.browser = browser;
    this.browserContext = browserContext;
    this.page = page;
  }

  public static CasekaroContext create() {
      Playwright playwright = Playwright.create();
      boolean headless = Boolean.parseBoolean(System.getProperty("headless", "true"));
      Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(headless));

      BrowserContext browserContext = browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1600, 1200));

      Page page = browserContext.newPage();
      page.setDefaultTimeout(15000);
      page.setDefaultNavigationTimeout(45000);
      return new CasekaroContext(playwright, browser, browserContext, page);
  }

  public Page page() {
    return page;
  }

  @Override
  public void close() {
    browserContext.close();
    browser.close();
    playwright.close();
  }
}
