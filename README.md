# Selenium + Java + TestNG — AutomationExercise
E2E UI automation practice project against [automationexercise.com](https://www.automationexercise.com/).
## What it covers
Registration with a unique email per run, logout/valid login, product search,
add-to-cart, cart verification (name/price/quantity/total), invalid login,
and account deletion cleanup — 6 sequential TestNG tests. Scenarios: [TEST_CASES.md](TEST_CASES.md).
Includes ad-overlay handling, the site's main flakiness source.
## Tech
Java 17 · Selenium WebDriver 4.21 · TestNG 7.10 · Maven. Selenium Manager resolves ChromeDriver.
## Run
```bash
mvn test                      # headless Chrome
mvn test -Dheadless=false     # watch it run
```
## About
Practice project by Mahmod Yasser Agamy — Manual/API QA Engineer (3+ years, ISTQB
Foundation) transitioning into test automation. Public demo site; not production work.
