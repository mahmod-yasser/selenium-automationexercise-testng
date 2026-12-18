package com.mahmodyasser.automationexercise.tests;

import com.mahmodyasser.automationexercise.base.BaseTest;
import com.mahmodyasser.automationexercise.pages.HomePage;
import com.mahmodyasser.automationexercise.pages.ProductsPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/** TC-AE-08..15: sidebar categories/subcategories and brands (guest, independent). */
public class CategoryBrandTest extends BaseTest {

    private HomePage home() {
        return new HomePage(driver, wait);
    }

    private ProductsPage products() {
        return new ProductsPage(driver, wait);
    }

    @DataProvider(name = "categories")
    public Object[][] categories() {
        return new Object[][]{
            // sidebar category, subcategory href, expected listing heading
            {"Women", "/category_products/1", "Women - Dress Products"},   // TC-AE-08
            {"Women", "/category_products/2", "Women - Tops Products"},    // TC-AE-09
            {"Men", "/category_products/3", "Men - Tshirts Products"},     // TC-AE-10
            {"Kids", "/category_products/5", "Kids - Tops & Shirts Products"},     // TC-AE-11
        };
    }

    @Test(priority = 1, dataProvider = "categories",
        description = "TC-AE-08..11 Expand category, open subcategory product page (data-driven)")
    public void categorySubcategoryPage(String category, String subcategoryHref, String expectedHeading) {
        HomePage home = home();
        home.openHome();
        home.openCategory(category, subcategoryHref);
        Assert.assertTrue(products().listingHeading().equalsIgnoreCase(expectedHeading),
            "Expected heading '" + expectedHeading + "' but was '" + products().listingHeading() + "'");
        Assert.assertTrue(products().productCount() > 0,
            "No products listed for " + expectedHeading);
    }

    @Test(priority = 2, description = "TC-AE-12 Brands sidebar lists the site brands")
    public void brandsSidebarVisible() {
        HomePage home = home();
        home.openHome();
        List<String> brands = home.brandNames();
        Assert.assertTrue(brands.size() >= 8, "Expected at least 8 brands, got " + brands);
        Assert.assertTrue(brands.stream().anyMatch(b -> b.equalsIgnoreCase("Polo")), "Polo missing: " + brands);
        Assert.assertTrue(brands.stream().anyMatch(b -> b.equalsIgnoreCase("Madame")), "Madame missing: " + brands);
    }

    @DataProvider(name = "brands")
    public Object[][] brands() {
        return new Object[][]{
            {"Polo", "Brand - Polo Products"},       // TC-AE-13
            {"Madame", "Brand - Madame Products"},   // TC-AE-14
            {"Biba", "Brand - Biba Products"},       // TC-AE-15
        };
    }

    @Test(priority = 3, dataProvider = "brands",
        description = "TC-AE-13..15 Brand page lists that brand's products (data-driven)")
    public void brandPage(String brand, String expectedHeading) {
        HomePage home = home();
        home.openHome();
        home.openBrand(brand);
        Assert.assertTrue(products().listingHeading().equalsIgnoreCase(expectedHeading),
            "Expected heading '" + expectedHeading + "' but was '" + products().listingHeading() + "'");
        Assert.assertTrue(products().productCount() > 0,
            "No products listed for " + expectedHeading);
    }
}
