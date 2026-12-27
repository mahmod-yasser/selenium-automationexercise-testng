# Test Cases — AutomationExercise

53 test executions: 39 `@Test` methods, four of them data-driven
(nav links ×6, categories ×4, brands ×3, search terms ×5).
Scenarios follow the site's own published test cases where UI-sensible.

| ID | Scenario | Expected |
|---|---|---|
| TC-AE-01 | Homepage loads | Title contains "Automation Exercise", slider heading visible |
| TC-AE-02 | Nav → Products | `/products`, "All Products" |
| TC-AE-03 | Nav → Cart | `/view_cart`, "Shopping Cart" |
| TC-AE-04 | Nav → Signup / Login | `/login`, "Login to your account" |
| TC-AE-05 | Nav → Test Cases | `/test_cases`, "Test Cases" |
| TC-AE-06 | Nav → API Testing | `/api_list`, "APIs List" |
| TC-AE-07 | Nav → Contact us | `/contact_us`, "Get In Touch" |
| TC-AE-08 | Category Women → Dress | "Women - Dress Products", products listed |
| TC-AE-09 | Category Women → Tops | "Women - Tops Products", products listed |
| TC-AE-10 | Category Men → Tshirts | "Men - Tshirts Products", products listed |
| TC-AE-11 | Category Kids → Tops & Shirts | "Kids - Tops & Shirts Products", products listed |
| TC-AE-12 | Brands sidebar | 8+ brands listed, incl. Polo and Madame |
| TC-AE-13 | Brand page: Polo | "Brand - Polo Products", products listed |
| TC-AE-14 | Brand page: Madame | "Brand - Madame Products", products listed |
| TC-AE-15 | Brand page: Biba | "Brand - Biba Products", products listed |
| TC-AE-16 | All Products page | "All Products", 30+ products, first is Blue Top |
| TC-AE-17 | Search "Blue Top" | "Searched Products", every result name contains "Blue Top" |
| TC-AE-18 | Search "Men Tshirt" | Every result name contains "Men Tshirt" |
| TC-AE-19 | Search "Sleeveless" | Every result name contains "Sleeveless" |
| TC-AE-20 | Search "Winter Top" | Every result name contains "Winter Top" |
| TC-AE-21 | Search "Dress" (multiple matches) | At least one result name contains "Dress" (the site also matches by category) |
| TC-AE-22 | Search nonsense term | "Searched Products", 0 products |
| TC-AE-23 | Product detail: name/category/price | Blue Top, Women > Tops, Rs. 500 |
| TC-AE-24 | Product detail: availability/condition/brand/qty | In Stock, New, Polo, quantity 1, Add to cart visible |
| TC-AE-25 | Submit product review | "Thank you for your review." |
| TC-AE-26 | Add Blue Top to cart from listing | "Added!" modal, cart page opens |
| TC-AE-27 | Verify cart row | Blue Top, Rs. 500, qty 1, total Rs. 500 |
| TC-AE-28 | Add Men Tshirt from detail with quantity 4 | Qty 4, total Rs. 1600 (4 × Rs. 400) |
| TC-AE-29 | Add recommended item from home page | "Added!" modal, item present in cart |
| TC-AE-30 | Remove Blue Top from cart | Blue Top gone, Men Tshirt remains |
| TC-AE-31 | Subscription on cart page | "You have been successfully subscribed!" |
| TC-AE-32 | Subscription on home page | "You have been successfully subscribed!" |
| TC-AE-33 | Contact Us form submit | Success banner, Home button returns to homepage |
| TC-AE-34 | Scroll down to footer | "Subscription" heading + footer text visible |
| TC-AE-35 | Scroll-up arrow | Page back at top, slider heading visible |
| TC-AE-36 | Register new user (unique email per run) | "Account Created!" + "Logged in as Mahmod QA" |
| TC-AE-37 | Register with existing email | "Email Address already exist!" |
| TC-AE-38 | Login with wrong password | "Your email or password is incorrect!" |
| TC-AE-39 | Login with empty fields | Stays on `/login`, browser validation message shown |
| TC-AE-40 | Login with valid credentials | "Logged in as Mahmod QA" |
| TC-AE-41 | Logout | Back on login page |
| TC-AE-42 | Login, add product, proceed to checkout | `/checkout` reached with Blue Top in cart |
| TC-AE-43 | Address details + order review | Registered name/street/city, Blue Top, Rs. 500 |
| TC-AE-44 | Place order, submit payment form | `/payment`, card form accepted, "Order Placed!" shown |
| TC-AE-45 | Order placed + invoice link | "Order Placed!", congratulations text, Download Invoice link present, Continue → home |
| TC-AE-46 | Delete account (cleanup) | "Account Deleted!" |
| TC-AE-47 | Continue Shopping from the "Added!" modal | Modal closes, stays on `/products`, "All Products" |
| TC-AE-48 | Empty cart (guest, before adding anything) | "Cart is empty!", here-link opens `/products` |
| TC-AE-49 | Cart persistence: home, then back to cart | Men Tshirt still there, qty 4, total Rs. 1600 |
| TC-AE-50 | Guest proceeds to checkout | "Register / Login" prompt, Continue On Cart stays on `/view_cart` |
| TC-AE-51 | Subscribe with an invalid email | Browser validation message, no success message |
| TC-AE-52 | Login with an unknown email | "Your email or password is incorrect!" |
| TC-AE-53 | Billing address on checkout | Registered name/street/city, matching delivery address |
