# Selenium + Java + TestNG — AutomationExercise

[![Tests](https://github.com/mahmod-yasser/selenium-automationexercise-testng/actions/workflows/tests.yml/badge.svg)](https://github.com/mahmod-yasser/selenium-automationexercise-testng/actions/workflows/tests.yml)


E2E UI automation practice project against [automationexercise.com](https://www.automationexercise.com/),
following the site's own published test cases where UI-sensible.

## What it covers

**53 test executions** (39 `@Test` methods; four are data-driven: nav links ×6,
categories ×4, brands ×3, search terms ×5). Scenarios: [TEST_CASES.md](TEST_CASES.md).

- **Home & navigation** — homepage load; Products / Cart / Signup-Login /
  Test Cases / API Testing / Contact nav links.
- **Categories & brands** — Women/Men/Kids sidebar expand + subcategory pages,
  brands sidebar, brand product pages.
- **Products & search** — all-products catalogue, data-driven search (incl. a
  no-result term), product detail (name/category/price/availability/condition/
  brand/quantity), submitting a product review, Continue Shopping from the
  "Added!" modal staying on the products page.
- **Cart** — empty-cart message + products link, add from listing, verify row
  price/qty/total, add from detail with quantity 4 (total = 4 × price),
  recommended-items add, remove item, footer subscription on the cart page,
  cart persistence across navigation, guest checkout register/login prompt.
- **Subscription, contact, scrolling** — home-page subscription (valid and
  invalid email), Contact Us form submit + success + back home, scroll down
  to footer, scroll-up arrow.
- **Account** — register with a unique email per run, existing-email error,
  invalid/empty/unknown-email/valid login, logout.
- **Checkout** — registered-user flow: add product, proceed, address details,
  order review, billing address, place order, payment form, "Order Placed!",
  download-invoice link, then account deletion as cleanup.

Guest areas run independently; cart, account and checkout classes are sequential
where state matters (each account class registers and deletes its own account).
Includes ad-overlay handling — the site's Google vignette/ads intercept clicks
and are the main flakiness source — with a JS-click fallback.

## Structure

```
src/test/java/com/mahmodyasser/automationexercise/
├── base/BaseTest.java          # driver setup/teardown, ad-host blocking
├── pages/                      # Page Objects
│   ├── BasePage.java           # waits, ad removal, header/cart-modal/subscription widgets
│   ├── HomePage.java           # nav, category/brand sidebar, recommended items, scroll
│   ├── LoginPage.java          # signup/login, registration form, account screens
│   ├── ProductsPage.java       # listings (all/search/category/brand), add-to-cart
│   ├── ProductDetailPage.java  # details, quantity, review form
│   ├── CartPage.java           # cart rows, remove, proceed to checkout
│   ├── CheckoutPage.java       # address/review, payment, order placed/invoice
│   └── ContactPage.java        # Get In Touch form
├── support/TestAccount.java    # AuthAccountTest account credentials (unique email per run)
└── tests/                      # one class per area, wired in testng.xml
```

## Tech

Java 17 · Selenium WebDriver 4.55 · TestNG 7.10 · Maven. Selenium Manager resolves ChromeDriver.

## Run

```bash
mvn test                      # headless Chrome
mvn test -Dheadless=false     # watch it run
```

## About

Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years, ISTQB
Foundation) transitioning into test automation. Public demo site; not production work.
