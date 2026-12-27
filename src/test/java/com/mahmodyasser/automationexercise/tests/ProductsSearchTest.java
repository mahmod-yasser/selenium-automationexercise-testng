package com.mahmodyasser.automationexercise.tests;

import com.mahmodyasser.automationexercise.base.BaseTest;
import com.mahmodyasser.automationexercise.pages.ProductDetailPage;
import com.mahmodyasser.automationexercise.pages.ProductsPage;
import com.mahmodyasser.automationexercise.support.TestAccount;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/** TC-AE-16..25, 47: listing, data-driven search, product detail, review, cart modal. */
public class ProductsSearchTest extends BaseTest {

    private ProductsPage products() {
        return new ProductsPage(driver, wait);
    }

    private ProductDetailPage detail() {
        return new ProductDetailPage(driver, wait);
    }

    @Test(priority = 1, description = "TC-AE-16 All Products page lists the full catalogue")
    public void allProductsPage() {
        ProductsPage products = products();
        products.open();
        Assert.assertTrue(products.listingHeading().equalsIgnoreCase("All Products"), "Heading was: " + products.listingHeading());
        Assert.assertTrue(products.productCount() >= 30,
            "Expected 30+ products, got " + products.productCount());
        Assert.assertEquals(products.firstProductName(), "Blue Top");
    }

    @DataProvider(name = "searchTerms")
    public Object[][] searchTerms() {
        return new Object[][]{
            // search term, whether every result's name must contain it
            {"Blue Top", true},     // TC-AE-17
            {"Men Tshirt", true},   // TC-AE-18
            {"Sleeveless", true},   // TC-AE-19
            {"Winter Top", true},   // TC-AE-20
            {"Dress", false},       // TC-AE-21 (the site also matches by category)
        };
    }

    @Test(priority = 2, dataProvider = "searchTerms",
        description = "TC-AE-17..21 Search returns matching products (data-driven)")
    public void searchReturnsMatches(String term, boolean everyNameMatches) {
        ProductsPage products = products();
        products.open();
        products.search(term);
        Assert.assertTrue(products.listingHeading().equalsIgnoreCase("Searched Products"), "Heading was: " + products.listingHeading());
        List<String> names = products.productNames();
        List<String> matching = names.stream()
            .filter(name -> name.toLowerCase().contains(term.toLowerCase())).toList();
        Assert.assertFalse(matching.isEmpty(),
            "No result name contains '" + term + "', got " + names);
        if (everyNameMatches) {
            Assert.assertEquals(matching, names, "Every result should match '" + term + "'");
        }
    }

    @Test(priority = 3, description = "TC-AE-22 Search with no matches shows an empty result list")
    public void searchWithNoResults() {
        ProductsPage products = products();
        products.open();
        products.search("zxqwnoproduct123");
        Assert.assertTrue(products.listingHeading().equalsIgnoreCase("Searched Products"), "Heading was: " + products.listingHeading());
        Assert.assertEquals(products.productCount(), 0, "Expected no products for a nonsense term");
    }

    @Test(priority = 4, description = "TC-AE-23 Product detail shows name, category and price")
    public void productDetailBasicInfo() {
        ProductsPage products = products();
        products.open();
        products.viewProduct(1);
        ProductDetailPage detail = detail();
        Assert.assertEquals(detail.productName(), "Blue Top");
        Assert.assertTrue(detail.categoryText().contains("Women > Tops"),
            "Unexpected category: " + detail.categoryText());
        Assert.assertEquals(detail.priceText(), "Rs. 500");
    }

    @Test(priority = 5, description = "TC-AE-24 Product detail shows availability, condition, brand, quantity")
    public void productDetailMetaInfo() {
        ProductDetailPage detail = detail();
        detail.open(1);
        Assert.assertTrue(detail.availabilityText().contains("In Stock"),
            "Unexpected availability: " + detail.availabilityText());
        Assert.assertTrue(detail.conditionText().contains("New"),
            "Unexpected condition: " + detail.conditionText());
        Assert.assertTrue(detail.brandText().contains("Polo"),
            "Unexpected brand: " + detail.brandText());
        Assert.assertEquals(detail.quantityValue(), "1");
        Assert.assertTrue(detail.addToCartButtonVisible(), "Add to cart button not visible");
    }

    @Test(priority = 6, description = "TC-AE-25 Submit a product review from the detail page")
    public void submitProductReview() {
        ProductDetailPage detail = detail();
        detail.open(1);
        detail.submitReview(TestAccount.NAME, TestAccount.EMAIL,
            "Good quality top, fits as expected. Reviewed during automation practice.");
        Assert.assertTrue(detail.reviewSuccessText().contains("Thank you for your review."),
            "Review success message not shown");
    }

    @Test(priority = 7, description = "TC-AE-47 Continue Shopping closes the cart modal and stays on products")
    public void continueShoppingFromModalKeepsUserOnProducts() {
        ProductsPage products = products();
        products.open();
        products.addToCartFromListing(1); // Blue Top
        Assert.assertEquals(products.cartModalTitle(), "Added!");
        products.continueShoppingFromModal();
        Assert.assertTrue(products.waitCartModalHidden(), "Cart modal still visible after Continue Shopping");
        Assert.assertTrue(products.waitUrlContains("/products"),
            "Expected to stay on products page, was " + products.currentUrl());
        Assert.assertTrue(products.listingHeading().equalsIgnoreCase("All Products"), "Heading was: " + products.listingHeading());
    }
}
