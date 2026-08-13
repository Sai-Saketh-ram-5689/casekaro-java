package com.casekaro.steps;

import com.casekaro.hooks.TestHooks;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Assertions;

public class CasekaroSteps {

    private static final String BASE_URL = "https://casekaro.com";
    private static final String PRODUCT_NAME = "Samsung S24 Back Cover";

    private static final List<String> UNWANTED_BRANDS = List.of(
             "OnePlus", "Oppo", "Vivo",
            "Realme", "Redmi", "Motorola", "Nothing", "Pixel");

    private static final List<String> MATERIALS = List.of("Hard", "Glass", "Soft");

    private static final Pattern MONEY_PATTERN = Pattern.compile("₹\\s*[0-9,]+(?:\\.[0-9]{2})?");

    private Page page() {
        return TestHooks.page();
    }

    // ---------------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------------

    @Given("I open the Casekaro homepage")
    public void openHomepage() {
        page().navigate(BASE_URL);
        Assertions.assertTrue(page().title().contains("Casekaro"), "Homepage did not load");
    }

    @When("I open the Mobile Covers page")
    public void openMobileCoversPage() {
        page().getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Mobile Covers")).click();
        page().waitForURL("**/pages/phone-cases-by-model");
        Assertions.assertTrue(page().url().contains("/pages/phone-cases-by-model"),
                "Mobile Covers page did not open");
    }

    // ---------------------------------------------------------------
    // Search + negative validation
    // ---------------------------------------------------------------

    @And("I search the model page for Apple")
    public void searchForApple() {
        Locator search = phoneModelSearch();
        search.fill("Apple");

        // Wait for the results list to actually settle instead of a blind sleep.
        page().waitForFunction(
                "() => document.body.innerText.includes('No models found') "
                        + "|| document.querySelectorAll(\"a[href*='/collections/']\").length > 0"
        );

        Assertions.assertTrue(
                page().getByText("No models found", new Page.GetByTextOptions().setExact(true)).isVisible(),
                "Expected no-models message after Apple search");
    }

    @Then("unrelated brand suggestions should not be visible")
    public void unrelatedBrandSuggestionsShouldNotBeVisible() {
        for (String brand : UNWANTED_BRANDS) {
            Assertions.assertFalse(
                    page().getByText(brand, new Page.GetByTextOptions().setExact(true)).isVisible(),
                    brand + " should not be visible after search");
        }
    }

    @When("I search for Samsung s24 and choose the exact suggestion")
    public void searchForExactModel() {
        Locator search = phoneModelSearch();
        search.fill("samsung s24");

        // Use a more flexible locator for the suggestion
        Locator exact = page().locator("a[href*='/collections/samsung-s24']").first();
        exact.waitFor();

        Assertions.assertTrue(exact.isVisible(), "Expected Samsung s24 suggestion");

        exact.click();
        page().waitForURL("**/collections/samsung-s24-back-covers");
    }

    @Then("I should land on the Samsung s24 collection page")
    public void verifyCollectionPage() {
        Assertions.assertTrue(page().url().contains("/collections/samsung-s24-back-covers"),
                "Did not land on the Samsung s24 collection page");
    }

    // ---------------------------------------------------------------
    // Quick add dialog
    // ---------------------------------------------------------------

    @When("I open the second product quick add dialog")
    public void openSecondProductQuickAddDialog() {
        Locator quickAdd = page().locator("button.quick-add__submit").nth(1);
        quickAdd.scrollIntoViewIfNeeded();
        quickAdd.click();

        page().waitForFunction(
                "() => Array.from(document.querySelectorAll(\"[role='dialog'][aria-label^='Choose options for']\"))"
                        + ".some(el => { const s = getComputedStyle(el); const r = el.getBoundingClientRect();"
                        + " return s.display !== 'none' && s.visibility !== 'hidden' && r.width > 0 && r.height > 0; })"
        );

        Assertions.assertTrue(productDialog().count() > 0, "No visible product quick add dialog found");
        Assertions.assertTrue(productDialog().isVisible(), "Product quick add dialog did not open");
    }

    private void ensureProductDialogOpen() {
        if (productDialog().count() == 0) {
            openSecondProductQuickAddDialog();
        }
    }

    private Locator productDialog() {
        return page().locator("[role='dialog'][aria-label^='Choose options for']:visible").first();
    }

    // ---------------------------------------------------------------
    // Add all 3 materials
    // ---------------------------------------------------------------

    @And("I add the Glass material to the cart")
    public void addMaterialsToCart() {
        int expectedCount = getCartItemCount();

        String material = "Glass";

        ensureProductDialogOpen();
        selectMaterial(material);

        expectedCount++;
        addSelectedVariant(expectedCount);

        page().keyboard().press("Escape");
        page().waitForFunction(
                "() => !Array.from(document.querySelectorAll(\"[role='dialog'][aria-label^='Choose options for']\"))"
                        + ".some(el => { const s = getComputedStyle(el); const r = el.getBoundingClientRect();"
                        + " return s.display !== 'none' && s.visibility !== 'hidden' && r.width > 0 && r.height > 0; })"
        );
    }

    private int initialBaseline = -1;

    private int getInitialCartCountBaseline() {
        return initialBaseline < 0 ? 0 : initialBaseline;
    }

    private void selectMaterial(String material) {
        Locator radio = productDialog().locator("input[type='radio'][value='" + material + "']").first();
        Assertions.assertTrue(radio.count() > 0, material + " radio not found");

        radio.evaluate("e => e.click()");
        System.out.println("Clicked : " + material);
        Assertions.assertTrue(radio.isChecked(), material + " not checked");

        Locator variantIdInput = productDialog().locator("input[name='id']").first();
        if (variantIdInput.count() > 0) {
            page().waitForFunction(
                    "() => { const el = document.querySelector(\"[role='dialog'] input[name='id']\");"
                            + " return el && el.value && el.value.length > 0; }"
            );
        }

        Locator submitBtn = productDialog().locator("button.product-form__submit");
        submitBtn.waitFor(new Locator.WaitForOptions().setTimeout(10000));

        page().waitForFunction(
                "() => { const btn = document.querySelector(\"[role='dialog'] button.product-form__submit\");"
                        + " return btn && !btn.disabled; }",
                null,
                new Page.WaitForFunctionOptions().setTimeout(10000)
        );
        System.out.println("Submit button ready (enabled) for " + material);
    }

    private void addSelectedVariant(int expectedCartCount) {
        Locator submitBtn = productDialog().locator("button.product-form__submit");
        System.out.println("Clicking Add to Cart, expecting cart count = " + expectedCartCount);
        System.out.println("Submit button disabled? " + submitBtn.isDisabled());
        System.out.println("Submit button text = " + submitBtn.innerText());

        // Close any cart drawer that Shopify may have auto-opened after a
        // previous add — it can overlay the quick-add dialog and intercept clicks.
        closeCartDrawerIfOpen();

        com.microsoft.playwright.Response addResponse;
        try {
            addResponse = page().waitForResponse(
                    resp -> resp.url().contains("/cart/add"),
                    () -> {
                        try {
                            submitBtn.click(new Locator.ClickOptions().setTimeout(8000));
                        } catch (com.microsoft.playwright.PlaywrightException clickEx) {
                            System.out.println("CLICK ITSELF FAILED: " + clickEx.getMessage());
                            throw clickEx;
                        }
                    }
            );
        } catch (com.microsoft.playwright.TimeoutError e) {
            Assertions.fail("No /cart/add request was ever sent when clicking Add to Cart "
                    + "(expected count = " + expectedCartCount + "). See console for click-level error, if any.");
            return;
        }

        System.out.println("Add-to-cart response status = " + addResponse.status());
        String body = addResponse.text();

        Assertions.assertTrue(addResponse.ok(),
                "Add-to-cart request failed with status " + addResponse.status() + ": " + body);

        int actual = waitForCartCount(expectedCartCount, 20, 500);
        System.out.println("Finished adding. Verified cart item_count = " + actual);
    }

    /**
     * Shopify themes commonly auto-open the cart drawer after a successful
     * add-to-cart. If it's open, it can overlap and intercept clicks meant
     * for the quick-add dialog underneath. Close it before continuing.
     */
    private void closeCartDrawerIfOpen() {
        Locator drawer = page().locator("cart-drawer.active, cart-drawer[open]");
        if (drawer.count() > 0 && drawer.first().isVisible()) {
            System.out.println("Cart drawer is open — closing it before next interaction.");
            Locator closeBtn = page().locator("cart-drawer .drawer__close").first();
            if (closeBtn.count() > 0 && closeBtn.isVisible()) {
                closeBtn.click();
            } else {
                page().keyboard().press("Escape");
            }
            page().waitForFunction(
                    "() => { const d = document.querySelector('cart-drawer');"
                            + " return !d || (!d.classList.contains('active') && !d.hasAttribute('open')); }",
                    null,
                    new Page.WaitForFunctionOptions().setTimeout(5000)
            );
        }
    }

    /**
     * Polls /cart.js with retries, tolerating brief eventual-consistency lag
     * on Shopify's edge. Returns the final observed count; throws if it never
     * reaches the expected value within the retry budget.
     */
    private int waitForCartCount(int expected, int maxAttempts, int delayMillis) {
        int lastSeen = -1;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            lastSeen = getCartItemCount();
            if (lastSeen >= expected) {
                return lastSeen;
            }
            page().waitForTimeout(delayMillis);
        }
        Assertions.fail("Cart item_count did not reach " + expected
                + " after " + maxAttempts + " attempts (last seen: " + lastSeen + ")");
        return lastSeen; // unreachable, keeps compiler happy
    }

    private int getCartItemCount() {
        Object result = page().evaluate(
                "() => fetch('/cart.js?_=' + Date.now(), { cache: 'no-store' })"
                        + ".then(r => r.json()).then(c => c.item_count)"
        );
        return ((Number) result).intValue();
    }


    // ---------------------------------------------------------------
    // Cart validation
    // ---------------------------------------------------------------

    @Then("the cart should contain one item for the same product")
    public void verifyCartItemCount() {
        page().navigate(BASE_URL + "/cart");
        page().waitForLoadState();

        Locator cartItems = cartItems();
        System.out.println("Cart Items Found = " + cartItems.count());

        for (int i = 0; i < cartItems.count(); i++) {
            System.out.println("----------------");
            System.out.println(cartItems.nth(i).innerText());
        }

        Assertions.assertEquals(1, cartItems.count(), "Cart did not contain one line item");

        for (int i = 0; i < cartItems.count(); i++) {
            String text = cartItems.nth(i).innerText();
            Assertions.assertTrue(text.toLowerCase().contains("samsung s24"),
                    "Cart item was not for the expected product: " + text);
            Assertions.assertTrue(text.contains("Glass"),
                    "Cart item did not contain the Glass material: " + text);
        }
    }

    @And("I print the cart item details to the console")
    public void printCartItemDetails() {
        Locator cartItems = cartItems();
        for (int i = 0; i < cartItems.count(); i++) {
            Locator item = cartItems.nth(i);
            String text = item.innerText();
            String material = findMaterial(text);
            String price = findPrice(text);

            Locator productLink = item.locator("a[href*='/products/']").first();
            String href = productLink.count() > 0 ? productLink.getAttribute("href") : null;
            String link = href == null ? "" : (href.startsWith("http") ? href : BASE_URL + href);

            System.out.printf(Locale.ROOT, "Item %d -> Material: %s | Price: %s | Link: %s%n",
                    i + 1, material, price, link);
        }
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private Locator phoneModelSearch() {
        return page().locator("input[placeholder^='Search your phone model']");
    }


    private Locator cartItems() {
        return page().locator(
                "cart-items .cart-item:visible, cart-drawer-items .cart-item:visible, .cart-item:visible"
        );
    }

    private boolean hasOneOfTheMaterials(String text) {
        return MATERIALS.stream().anyMatch(text::contains);
    }

    private String findMaterial(String text) {
        for (String material : MATERIALS) {
            if (text.contains(material)) {
                return material;
            }
        }
        return "Unknown";
    }

    private String findPrice(String text) {
        Matcher matcher = MONEY_PATTERN.matcher(text);
        return matcher.find() ? matcher.group() : "Unknown";
    }
}