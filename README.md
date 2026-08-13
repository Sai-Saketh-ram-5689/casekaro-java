# Casekaro Java SDET Automation Framework

A Java-based end-to-end test automation project for validating critical e-commerce workflows on [Casekaro](https://casekaro.com), built using **Playwright, Cucumber BDD, and JUnit 5**.

The framework focuses on reliable UI automation, negative testing, product-variant validation, cart verification, network-level validation, and reusable test utilities.

## 🔗 Repository

[GitHub Repository](https://github.com/Sai-Saketh-ram-5689/casekaro-java)

---

## 📌 Project Overview

This project automates an end-to-end shopping workflow for a Casekaro phone-cover product.

The automated scenario validates:

* Casekaro homepage navigation
* Mobile Covers navigation
* Negative search validation
* Prevention of unrelated brand suggestions
* Exact phone-model selection
* Product collection page validation
* Product Quick Add dialog
* Material/variant selection
* Add-to-cart functionality
* Cart count validation
* Cart item validation
* Product, material, price, and URL extraction

The primary product tested is:

**Classic Porsche 911 iPhone 16 Pro Back Cover**

The test validates three material variants:

* Hard
* Glass
* Soft

The implementation uses reusable helper methods and explicit synchronization rather than relying primarily on fixed delays.

---

## 🛠️ Tech Stack

| Technology               | Purpose                                         |
| ------------------------ | ----------------------------------------------- |
| **Java**                 | Test automation programming language            |
| **Playwright**           | Browser automation and web interaction          |
| **Cucumber**             | BDD-style test step definitions                 |
| **JUnit 5**              | Assertions and validation                       |
| **Regex**                | Price extraction                                |
| **Java Collections**     | Managing test data such as materials and brands |
| **JavaScript execution** | Browser-side validation and cart API access     |

---

## 🧪 Test Scenario

### End-to-End Flow

```text
Open Casekaro Homepage
↓
Open Mobile Covers
↓
Search for Apple
    ↓
    Verify "No models found"
    ↓
    Verify unrelated brands are not displayed
    ↓
    Search for "iPhone 16 Pro"
        ↓
        Select exact "iPhone 16 Pro" suggestion
        ↓
        Verify collection page
        ↓
        Open Product Quick Add
        ↓
        Select Hard
        ↓
        Add to Cart
        ↓
        Verify Cart Count
        ↓
        Select Glass
        ↓
        Add to Cart
        ↓
        Verify Cart Count
        ↓
        Select Soft
        ↓
        Add to Cart
        ↓
        Verify Cart Count
        ↓
        Open Cart
        ↓
        Verify 3 Line Items
        ↓
        Verify Product + Materials
        ↓
        Verify Hard + Glass + Soft are unique
        ↓
        Print Cart Details
        ```

        ---

        ## 🔍 Test Coverage

        ### 1. Homepage Validation

        The test navigates to the Casekaro homepage and validates that the page title contains `Casekaro`.

        ```java
        page().navigate(BASE_URL);

        Assertions.assertTrue(
            page().title().contains("Casekaro"),
            "Homepage did not load"
        );
        ```

        This provides an initial smoke-level validation before continuing with the workflow.

        ---

        ### 2. Navigation Testing

        The automation locates the **Mobile Covers** link using Playwright's role-based locator strategy.

        It then waits for the expected URL and validates that the correct collection/model page has opened.

        ---

        ### 3. Negative Search Testing

        The framework searches for `Apple` and validates that the application displays:

        ```text
        No models found
        ```

        Instead of using a blind sleep, the test waits for the page state to settle by checking for either the expected empty-state message or search results.

        This demonstrates **negative testing** and **condition-based synchronization**.

        ---

        ### 4. Unrelated Brand Validation

        The test maintains a list of brands that should not appear after the Apple search:

        ```text
        Samsung
        OnePlus
        Oppo
        Vivo
        Realme
        Redmi
        Motorola
        Nothing
        Pixel
        ```

        ## Each brand is checked individually to ensure it is not visible.

        ### 5. Exact Model Selection

        The automation searches for:

        ```text
        iPhone 16 Pro
        ```

        It explicitly checks that both:

        ```text
        iPhone 16 Pro
        iPhone 16 Pro Max
        ```

        are present before clicking the exact `iPhone 16 Pro` link.

        This prevents accidental selection of the similarly named Pro Max model.

        ---

        ## 🛒 Product Variant Testing

        The test validates three product variants:

        ```java
        private static final List<String> MATERIALS =
        List.of("Hard", "Glass", "Soft");
    ```

    Each material is selected and independently added to the cart.

    ### Variant Flow

    ```text
    Open Quick Add
    ↓
    Select Material
    ↓
    Verify Radio Button
    ↓
    Wait for Variant ID
        ↓
        Wait for Add-to-Cart Button
            ↓
            Add Product
            ↓
            Verify Cart Count
            ```

            ---

            ## ⚡ Playwright Synchronization

            A key focus of the implementation is avoiding unnecessary fixed waits.

            The framework uses Playwright synchronization mechanisms such as:

            * `waitForURL()`
            * `waitForFunction()`
            * `waitForResponse()`
            * `waitForLoadState()`
            * Locator waiting
            * Conditional polling

            For example, after clicking **Add to Cart**, the test waits for the `/cart/add` network request instead of simply sleeping for a fixed number of seconds.

            This makes the automation more **event-driven and resilient to variable application response times**.

            ---

            ## 🌐 Network-Level Validation

            The Add-to-Cart operation is validated at the network level.

            The framework waits for:

            ```text
            /cart/add
            ```

            and verifies that the response is successful.

            ```java
            Assertions.assertTrue(
                addResponse.ok(),
                "Add-to-cart request failed..."
            );
            ```

            This provides an additional layer of validation beyond simply checking that a UI element changed.

            ---

            ## 🛍️ Cart API Validation

            The framework retrieves the cart count using the Shopify cart endpoint:

            ```text
            /cart.js
            ```

            The response is parsed and the `item_count` value is returned.

            This allows the test to verify cart state without repeatedly navigating to the cart page.

            ---

            ## 🔄 Retry-Based Cart Validation

            Because cart updates can experience brief delays, the framework uses a polling mechanism.

            ```text
            Check cart count
            ↓
            Expected count reached?
            ↙           ↘
        YES            NO
        ↓               ↓
        Continue       Retry
        ↓
    Timeout
    ```

    `waitForCartCount()` repeatedly checks the cart until the expected count is reached or the retry limit is exceeded.

    This is preferable to relying solely on arbitrary fixed waits.

    ---

    ## 🧩 Reusable Helper Methods

    The implementation separates reusable functionality from Cucumber step definitions.

    Examples include:

    ```text
    page()
    productDialog()
    phoneModelSearch()
    cartItems()
    getCartItemCount()
    waitForCartCount()
    findMaterial()
    findPrice()
    ```

    This reduces duplication and makes the step definitions easier to maintain.

    ---

    ## 🧾 Cart Validation

    After all three variants are added, the test navigates to the cart and validates:

    ### Expected

    ```text
    3 line items
    ```

    Every item must contain:

    ```text
    Classic Porsche 911 iPhone 16 Pro Back Cover
    ```

    and one of:

    ```text
    Hard
    Glass
    Soft
    ```

    The test then extracts the materials and compares them using a `HashSet` to ensure all three variants are present exactly once.

    ---

    ## 💰 Dynamic Price Extraction

    The framework uses a regular expression to identify Indian currency values:

    ```java
    private static final Pattern MONEY_PATTERN =
    Pattern.compile("₹\\s*[0-9,]+(?:\\.[0-9]{2})?");
```

This allows prices such as:

```text
₹499
₹1,299
₹699.00
```

to be extracted from cart text.

---

## 📊 Cart Detail Reporting

The framework can print:

```text
Item
Material
Price
Product URL
```

to the console.

Example:

```text
Item 1 -> Material: Hard | Price: ₹499 | Link: /products/...
Item 2 -> Material: Glass | Price: ₹599 | Link: /products/...
Item 3 -> Material: Soft | Price: ₹549 | Link: /products/...
```

This is useful for debugging and validating the data returned by the UI.

---

## 🏗️ Automation Design Principles

The project demonstrates several SDET-oriented practices:

### Page interaction abstraction

Reusable locator/helper methods prevent repeated selectors.

### Explicit synchronization

The test waits for meaningful application conditions rather than relying only on fixed sleeps.

### Positive and negative testing

The framework validates both expected behavior and incorrect/unsupported searches.

### UI + network validation

Critical actions such as Add to Cart are validated using both UI interactions and network responses.

### Data-driven iteration

Material variants are stored in a collection and processed using a loop rather than duplicating the same test logic three times.

### Assertions

JUnit assertions validate application state throughout the workflow.

### Defensive automation

The framework handles dynamic UI behavior such as Shopify's automatically opening cart drawer.

---

## 📁 Key Automation Components

The primary step-definition class is:

```text
CasekaroSteps.java
```

It contains:

* Cucumber step definitions
* Playwright browser interactions
* Assertions
* Cart validation
* Network validation
* Reusable helper methods
* Data extraction utilities

The class obtains the Playwright `Page` instance through `TestHooks.page()`, keeping browser/session management separate from the test steps.

---

## 🎯 What This Project Demonstrates

This project demonstrates practical experience with:

* End-to-end web automation
* Java test automation
* Playwright
* Cucumber BDD
* JUnit 5
* Locator strategies
* Browser automation
* Explicit synchronization
* Network interception
* API-level validation
* Dynamic UI handling
* Negative testing
* Data-driven testing
* Assertions
* Regex-based data extraction
* Reusable automation utilities
* E-commerce workflow testing

---

## 🚀 Future Improvements

Potential improvements to evolve the project into a larger SDET framework include:

* Page Object Model (POM)
* Cucumber feature files with `Scenario Outline`
* Maven/Gradle dependency management
* Environment-based configuration
* Parallel execution
* HTML/Allure reporting
* Screenshot capture on failure
* Video/trace collection
* CI/CD integration with GitHub Actions
* Cross-browser execution
* Test tagging such as `@smoke`, `@regression`, and `@e2e`
* External test-data management

---

## 👨‍💻 Author

**G S Sai Saketh Ram**

Computer Science Engineering | AI & ML

Interested in:

* SDET / Test Automation
* Software Engineering
* AI/ML Engineering
* Quality Engineering

### GitHub

[github.com/Sai-Saketh-ram-5689](https://github.com/Sai-Saketh-ram-5689)

---

## ⭐ Project Objective

The objective of this project is to demonstrate how modern test automation can combine **UI automation, BDD, assertions, synchronization, and network-level validation** to build reliable end-to-end tests for an e-commerce application.
