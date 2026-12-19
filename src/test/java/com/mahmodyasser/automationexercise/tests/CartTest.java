package com.mahmodyasser.automationexercise.tests;

import com.mahmodyasser.automationexercise.base.BaseTest;
import com.mahmodyasser.automationexercise.pages.CartPage;
import com.mahmodyasser.automationexercise.pages.HomePage;
import com.mahmodyasser.automationexercise.pages.ProductDetailPage;
import com.mahmodyasser.automationexercise.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC-AE-26..31, 48..50: cart behaviour as a guest. Sequential within the class
 * because each step builds on the same cart (empty cart -> add from listing ->
 * verify -> add with quantity -> recommended item -> remove -> subscribe from
 * the cart page -> persistence -> guest checkout prompt).
 */
public class CartTest extends BaseTest {

    private CartPage cart() {
        return new CartPage(driver, wait);
    }

    @Test(priority = 0, description = "TC-AE-48 Empty cart shows a message and a link to products")
    public void emptyCartShowsMessageAndProductsLink() {
        CartPage cart = cart();
        cart.open();
        Assert.assertTrue(cart.emptyCartMessageVisible(), "Empty-cart message not visible");
        Assert.assertTrue(cart.textVisible("Cart is empty!"), "'Cart is empty!' text not visible");
        cart.clickEmptyCartProductsLink();
        Assert.assertTrue(cart.waitUrlContains("/products"),
            "Expected products page, was " + cart.currentUrl());
        Assert.assertTrue(new ProductsPage(driver, wait).listingHeading().equalsIgnoreCase("All Products"));
    }

    @Test(priority = 1, description = "TC-AE-26 Add Blue Top to cart from the products listing")
    public void addToCartFromListing() {
        ProductsPage products = new ProductsPage(driver, wait);
        products.open();
        products.addToCartFromListing(1);
        Assert.assertEquals(products.cartModalTitle(), "Added!");
        products.viewCartFromModal();
        Assert.assertTrue(products.waitUrlContains("/view_cart"),
            "Expected cart page, was " + products.currentUrl());
    }

    @Test(priority = 2, dependsOnMethods = "addToCartFromListing",
        description = "TC-AE-27 Verify cart row: name, price, quantity, total")
    public void verifyCartContents() {
        CartPage cart = cart();
        Assert.assertTrue(cart.cartTableVisible(), "Cart table not visible");
        Assert.assertEquals(cart.rowPrice("Blue Top"), "Rs. 500");
        Assert.assertEquals(cart.rowQuantity("Blue Top"), "1");
        Assert.assertEquals(cart.rowTotal("Blue Top"), "Rs. 500");
    }

    @Test(priority = 3, dependsOnMethods = "verifyCartContents",
        description = "TC-AE-28 Add from detail page with quantity 4, total is 4x price")
    public void addFromDetailWithQuantity() {
        ProductDetailPage detail = new ProductDetailPage(driver, wait);
        detail.open(2); // Men Tshirt, Rs. 400
        detail.setQuantityAndAddToCart(4);
        Assert.assertEquals(detail.cartModalTitle(), "Added!");
        detail.viewCartFromModal();
        CartPage cart = cart();
        Assert.assertEquals(cart.rowPrice("Men Tshirt"), "Rs. 400");
        Assert.assertEquals(cart.rowQuantity("Men Tshirt"), "4");
        Assert.assertEquals(cart.rowTotal("Men Tshirt"), "Rs. 1600");
    }

    @Test(priority = 4, dependsOnMethods = "addFromDetailWithQuantity",
        description = "TC-AE-29 Add a recommended item to the cart from the home page")
    public void addRecommendedItemToCart() {
        HomePage home = new HomePage(driver, wait);
        home.openHome();
        String recommendedName = home.firstRecommendedName();
        CartPage cart = cart();
        cart.open();
        int quantityBefore = cart.quantityOf(recommendedName);
        home.openHome();
        Assert.assertEquals(home.addFirstRecommendedToCart(), recommendedName);
        Assert.assertEquals(home.cartModalTitle(), "Added!");
        home.viewCartFromModal();
        Assert.assertEquals(cart.quantityOf(recommendedName), quantityBefore + 1,
            "Recommended item quantity should increase by 1 (was " + quantityBefore + ")");
    }

    @Test(priority = 5, dependsOnMethods = "addRecommendedItemToCart",
        description = "TC-AE-30 Remove Blue Top from the cart")
    public void removeItemFromCart() {
        CartPage cart = cart();
        cart.open();
        cart.removeItem("Blue Top");
        Assert.assertFalse(cart.hasItem("Blue Top"), "Blue Top still in cart after removal");
        Assert.assertTrue(cart.hasItem("Men Tshirt"), "Men Tshirt should still be in cart");
    }

    @Test(priority = 6, dependsOnMethods = "removeItemFromCart",
        description = "TC-AE-31 Subscribe with a valid email from the cart page footer")
    public void subscriptionOnCartPage() {
        CartPage cart = cart();
        cart.open();
        cart.subscribe("subscriber_" + System.currentTimeMillis() + "@test.com");
        Assert.assertTrue(cart.subscriptionSuccessText().contains("You have been successfully subscribed!"),
            "Subscription success message not shown on cart page");
    }

    @Test(priority = 7, dependsOnMethods = "subscriptionOnCartPage",
        description = "TC-AE-49 Cart contents persist after navigating away and back")
    public void cartPersistsAfterNavigatingAwayAndBack() {
        new HomePage(driver, wait).openHome();
        CartPage cart = cart();
        cart.open();
        Assert.assertTrue(cart.hasItem("Men Tshirt"), "Men Tshirt missing after navigating away and back");
        Assert.assertEquals(cart.rowQuantity("Men Tshirt"), "4");
        Assert.assertEquals(cart.rowTotal("Men Tshirt"), "Rs. 1600");
    }

    @Test(priority = 8, dependsOnMethods = "cartPersistsAfterNavigatingAwayAndBack",
        description = "TC-AE-50 Guest checkout prompts to register or log in")
    public void guestCheckoutPromptsRegisterOrLogin() {
        CartPage cart = cart();
        cart.open();
        cart.proceedToCheckout();
        Assert.assertTrue(cart.guestCheckoutPromptText().contains("Register / Login"),
            "Guest checkout prompt not shown");
        cart.continueOnCartFromCheckoutModal();
        Assert.assertTrue(cart.waitUrlContains("/view_cart"),
            "Expected to stay on cart page, was " + cart.currentUrl());
        Assert.assertTrue(cart.hasItem("Men Tshirt"), "Men Tshirt missing after Continue On Cart");
    }
}
