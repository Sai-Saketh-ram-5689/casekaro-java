# Java + Playwright + Cucumber

Open this folder in IntelliJ as a Maven project.

## What to install
- JDK 17 or newer
- Maven 3.9+ if IntelliJ is not managing Maven for you
- Playwright browsers after dependency download, if required by your environment

## Run
- From IntelliJ, run `RunCucumberTest`
- Or run `mvn test`

## What it does
- Opens Casekaro
- Goes to Mobile Covers
- Searches Apple in the model search box and validates unrelated brands are not visible
- Selects the exact `iPhone 16 Pro` suggestion
- Opens the first product quick add dialog
- Adds `Hard`, `Glass`, and `Soft`
- Opens the cart and prints material, price, and link details
