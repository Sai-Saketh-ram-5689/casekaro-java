package com.casekaro.hooks;

import com.casekaro.support.CasekaroContext;
import com.microsoft.playwright.Page;
import io.cucumber.java.After;
import io.cucumber.java.Before;

public class TestHooks {
  private static final ThreadLocal<CasekaroContext> CONTEXT = new ThreadLocal<>();

  @Before
  public void setUp() {
    CONTEXT.set(CasekaroContext.create());
  }

  @After
  public void tearDown() {
    CasekaroContext context = CONTEXT.get();
    if (context != null) {
      context.close();
      CONTEXT.remove();
    }
  }

  public static Page page() {
    return CONTEXT.get().page();
  }
}
