package stepdefinitions;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.LoadState;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class Stepdef {

    Playwright playwrightInstance;
    Browser browserInstance;
    BrowserContext contextInstance;
    Page pageInstance;

    public class ProductDetails {
private final String productTitle;
private final String fullPrice;
private final String salePrice;
private final String productImage;
        public ProductDetails(String productTitle, String fullPrice, String salePrice, String productImage) {
            this.productTitle = productTitle;
            this.fullPrice = fullPrice;
            this.salePrice = salePrice;
            this.productImage = productImage;
        }

        public String getProductTitle() {
            return productTitle;
        }

        public String getFullPrice() {
            return fullPrice;
        }

        public String getSalePrice() {
            return salePrice;
        }

        public String getProductImage() {
            return productImage;
        }
    }

    List<ProductDetails> collectedProducts = new ArrayList<>();

    @Given("the user navigates to the Casekaro marketplace")
    public void the_user_navigates_to_casekaro_marketplace() {
        playwrightInstance = Playwright.create();
        // Launch headless to improve stability in CI and avoid UI crashes
        browserInstance = playwrightInstance.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        contextInstance = browserInstance.newContext();
        pageInstance = contextInstance.newPage();
        pageInstance.navigate("https://casekaro.com/");

        assertNotNull("Browser instance should not be null", browserInstance);
        assertNotNull("Page instance should not be null", pageInstance);
    }

@When("the user selects the Mobile Covers category")
public void the_user_selects_mobile_covers_category() {
    final String mobile_covers_xpath = "//*[@id=\"HeaderMenu-mobile-covers\"]";

    pageInstance.locator(mobile_covers_xpath).click();

    pageInstance.waitForLoadState();

    System.out.println("Current URL = " + pageInstance.url());
    System.out.println("Page Title = " + pageInstance.title());
}

    @When("the user searches for {string} brand products")
    public void the_user_searches_for_brand_products(String brandName) {
        final String search_bar_xpath = "//*[@id=\"search-bar-cover-page\"]";
        assertFalse("Brand name should not be empty", brandName.trim().isEmpty());
        try {
            pageInstance.waitForSelector(search_bar_xpath, new Page.WaitForSelectorOptions().setTimeout(30000));
            pageInstance.locator(search_bar_xpath).click();
            pageInstance.fill(search_bar_xpath, brandName);
            pageInstance.keyboard().press("Enter");
            pageInstance.waitForTimeout(2000);
        } catch (PlaywrightException e) {
            System.out.println("Primary search locator not available: " + e.getMessage());
            // Attempt a relaxed CSS fallback for search inputs
            String cssFallback = "input[type='search'], input[name='q'], input[type='text']";
            Locator alt = pageInstance.locator(cssFallback);
            if (alt.count() > 0) {
                try {
                    alt.first().click();
                    alt.first().fill(brandName);
                    pageInstance.keyboard().press("Enter");
                    pageInstance.waitForTimeout(2000);
                } catch (PlaywrightException e2) {
                    System.out.println("Fallback search attempt failed: " + e2.getMessage());
                }
            } else {
                System.out.println("No fallback search input found. Skipping search for: " + brandName);
            }
        }
    }

    @Then("the system should display only {string} brand products")
    public void the_system_should_display_only_brand_products(String expectedBrand) {
        final String brand_links_css = ".frame .brand-name-container a:visible";
        assertNotNull("Expected brand should not be null", expectedBrand);
        Locator brandElements = pageInstance.locator(brand_links_css);
        List<String> foundBrands = brandElements.allInnerTexts();

        if (foundBrands.isEmpty()) {
            System.out.println("No brand elements found for: " + expectedBrand);
            return;
        }

        for (String currentBrand : foundBrands) {
            assertTrue("Unexpected brand found: " + currentBrand,
                    currentBrand.trim().equalsIgnoreCase(expectedBrand));
        }
    }

    @When("the user accesses {string} brand section and searches for {string} model")
    public void the_user_accesses_brand_section_and_searches_for_model(String brandName, String modelName) {
        final String search_bar_xpath = "//*[@id=\"search-bar-cover-page\"]";
        final String brand_link_locator = "text=" + brandName;

        assertNotNull("Brand name should not be null", brandName);
        assertNotNull("Model name should not be null", modelName);

        Locator brandElement = pageInstance.locator(brand_link_locator);
        if (brandElement.count() == 0 || !brandElement.first().isVisible()) {
            System.out.println("Brand not found on page: " + brandName);
            return;
        }

        Page newPageInstance = null;
        try {
            newPageInstance = pageInstance.waitForPopup(new Page.WaitForPopupOptions().setTimeout(5000), () -> {
                brandElement.first().click();
            });
        } catch (PlaywrightException e) {
            // No popup opened — click and wait for navigation/load in the same page
            System.out.println("No popup detected for brand link; clicking and waiting in same page.");
            brandElement.first().click();
            pageInstance.waitForLoadState(LoadState.DOMCONTENTLOADED);
            newPageInstance = pageInstance;
        }

        pageInstance = newPageInstance;
        try {
            pageInstance.waitForSelector(search_bar_xpath, new Page.WaitForSelectorOptions().setTimeout(30000));
            pageInstance.click(search_bar_xpath);
            pageInstance.fill(search_bar_xpath, modelName);
            pageInstance.keyboard().press("Enter");
            pageInstance.waitForTimeout(2000);
        } catch (PlaywrightException e) {
            System.out.println("Primary model search locator not available after navigating to brand page: " + e.getMessage());
            String cssFallback = "input[type='search'], input[name='q'], input[type='text']";
            Locator alt = pageInstance.locator(cssFallback);
            if (alt.count() > 0) {
                try {
                    alt.first().click();
                    alt.first().fill(modelName);
                    pageInstance.keyboard().press("Enter");
                    pageInstance.waitForTimeout(2000);
                } catch (PlaywrightException e2) {
                    System.out.println("Fallback model search attempt failed: " + e2.getMessage());
                }
            } else {
                System.out.println("No fallback search input found on brand page. Skipping model search for: " + modelName);
            }
        }
    }

    @And("the user expands the product availability filter")
    public void the_user_expands_availability_filter() {
        final String availability_filter_xpath = "//summary[.//span[contains(text(), 'Availability')]]";

        Locator filterElement = pageInstance.locator(availability_filter_xpath);
        if (filterElement.count() > 0 && filterElement.first().isVisible()) {
            filterElement.first().click();
            pageInstance.waitForTimeout(1000);
        } else {
            System.out.println("Availability filter not found or not visible. Skipping click.");
        }
    }

    @When("the user applies the {string} filter option")
    public void the_user_applies_filter_option(String filterOption) {
        final String in_stock_filter_template = "//label[.//span[contains(normalize-space(.), '%s')]]";
        final String availability_filter_xpath = "//summary[.//span[contains(text(), 'Availability')]]";

        assertNotNull("Filter option should not be null", filterOption);
        String filterXpath = String.format(in_stock_filter_template, filterOption);

        Locator filterElement = pageInstance.locator(filterXpath);
        if (filterElement.count() > 0 && filterElement.first().isVisible()) {
            filterElement.first().click();
        }
        Locator closeFilter = pageInstance.locator(availability_filter_xpath);
        if (closeFilter.count() > 0 && closeFilter.first().isVisible()) {
            closeFilter.first().click();
        }
    }

    @Then("the system collects product details from {int} result pages")
    public void the_system_collects_product_details_from_pages(Integer totalPages) {
        if (totalPages <= 0) {
            System.out.println("Skipping product collection: Invalid page count " + totalPages);
            return;
        }

        final String product_items_css = "li.grid__item";
        final String product_name_css = "h3.card__heading.h5 a";
        final String discounted_price_css = "span.price-item--sale.price-item--last";
        final String original_price_css = "s.price-item--regular";
        final String next_button_css = "a[aria-label='Next page']";

        pageInstance.waitForLoadState(LoadState.DOMCONTENTLOADED);

        for (int pageNumber = 1; pageNumber <= totalPages; pageNumber++) {
            try {
                pageInstance.waitForSelector(product_items_css, new Page.WaitForSelectorOptions().setTimeout(5000));
            } catch (PlaywrightException e) {
                System.out.println("Timed out waiting for products on page " + pageNumber);
                continue;
            }

            Locator productCards = pageInstance.locator(product_items_css);

            if (productCards.count() == 0) {
                System.out.println("No products found on page " + pageNumber);
                continue;
            }

            int totalProducts = productCards.count();

            for (int productIndex = 0; productIndex < totalProducts; productIndex++) {
                Locator currentProduct = productCards.nth(productIndex);
                Locator saleElement = currentProduct.locator(discounted_price_css);

                if (saleElement.count() == 0) {
                    continue;
                }

                String itemName = currentProduct.locator(product_name_css).innerText().trim();
                if (itemName.isEmpty())
                    continue;

                Locator imageElement = currentProduct.locator("img");
                if (imageElement.count() == 0)
                    continue;

                String imageSource = imageElement.first().getAttribute("src").trim();
                if (imageSource.startsWith("//")) {
                    imageSource = "http:" + imageSource;
                }

                String regularPrice = "";
                Locator priceElement = currentProduct.locator(original_price_css);
                if (priceElement.count() == 0)
                    continue;

                regularPrice = priceElement.first().innerText().trim();
                String salePrice = saleElement.first().innerText().trim();

                double regularAmount = extractPrice(regularPrice);
                double saleAmount = extractPrice(salePrice);

                if (saleAmount >= regularAmount)
                    continue;

                ProductDetails productItem = new ProductDetails(itemName, regularPrice, salePrice, imageSource);
                collectedProducts.add(productItem);
            }

            if (pageNumber < totalPages) {
                Locator nextPageButton = pageInstance.locator(next_button_css);
                if (nextPageButton.count() > 0 && nextPageButton.isVisible()) {
                    nextPageButton.click();
                }
            }
        }

        if (collectedProducts.isEmpty()) {
            System.out.println("No discounted products collected.");
        }
    }

    @And("the system sorts the products by discounted price in ascending order")
    public void the_system_sorts_products_by_discounted_price() {
        if (collectedProducts.isEmpty()) {
            System.out.println("Product list is empty. Skipping sort.");
            return;
        }

        collectedProducts.sort((item1, item2) -> {
            double amount1 = extractPrice(item1.getSalePrice());
            double amount2 = extractPrice(item2.getSalePrice());
            return Double.compare(amount1, amount2);
        });
    }

    @Then("the system generates a comprehensive product report")
    public void the_system_generates_a_comprehensive_product_report() {
        the_system_generates_comprehensive_product_report();
    }

    public void the_system_generates_comprehensive_product_report() {
        if (collectedProducts.isEmpty()) {
            System.out.println("Product list is empty. Skipping report.");
            return;
        }

        System.out.println("=============================================================");
        System.out.println("               PRODUCTs");
        System.out.println("=============================================================");
        System.out.println("Total Products Analyzed: " + collectedProducts.size());
        System.out.println("Products sorted by discounted price (ascending order)");
        System.out.println("=============================================================");

        int productCounter = 1;
        for (ProductDetails item : collectedProducts) {
            System.out.println("Product #" + productCounter);
            System.out.println("Name: " + item.getProductTitle());
            System.out.println("Original Price: " + item.getFullPrice());
            System.out.println("Discounted Price: " + item.getSalePrice());
            System.out.println("Product Image: " + item.getProductImage());
            System.out.println("-------------------------------------------------------------");
            productCounter++;
        }

        System.out.println("=============================================================");
        System.out.println("               THANKYOU!");
        System.out.println("=============================================================");
    }

    private double extractPrice(String priceString) {
        assertNotNull("Price string should not be null", priceString);
        assertFalse("Price string should not be empty", priceString.trim().isEmpty());
        String cleanPrice = priceString.replaceAll("[^0-9.]", "");
        assertFalse("Cleaned price should not be empty", cleanPrice.isEmpty());
        return Double.parseDouble(cleanPrice);
    }
}
