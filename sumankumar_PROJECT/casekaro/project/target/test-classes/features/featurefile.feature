Feature: Mobile Cover Product Search and Validation

  Scenario: POS Analyze discounted products for specific brand and model (samsung)
    Given the user navigates to the Casekaro marketplace
    When the user selects the Mobile Covers category
    And the user searches for "Samsung" brand products
    Then the system should display only "Samsung" brand products
    When the user accesses "Samsung" brand section and searches for "Samsung S25" model
    And the user expands the product availability filter
    And the user applies the "In stock" filter option
    Then the system collects product details from 1 result pages
    And the system sorts the products by discounted price in ascending order
    Then the system generates a comprehensive product report

  Scenario: POS Analyze discounted products for specific brand and model (apple)
    Given the user navigates to the Casekaro marketplace
    When the user selects the Mobile Covers category
    And the user searches for "Apple" brand products
    Then the system should display only "Apple" brand products
    When the user accesses "Apple" brand section and searches for "iPhone 16 Pro" model
    And the user expands the product availability filter
    And the user applies the "In stock" filter option
    Then the system collects product details from 2 result pages
    And the system sorts the products by discounted price in ascending order
    Then the system generates a comprehensive product report

  Scenario: POS Analyze discounted products for specific brand and model (Samsung -  brand name)
    Given the user navigates to the Casekaro marketplace
    When the user selects the Mobile Covers category
    And the user searches for "Samsung" brand products
    Then the system should display only "Samsung" brand products
    When the user accesses "Samsung" brand section and searches for "Samsung S25 Plus" model
    And the user expands the product availability filter
    And the user applies the "In stock" filter option
    Then the system collects product details from 1 result pages
    And the system sorts the products by discounted price in ascending order
    Then the system generates a comprehensive product report

  Scenario: POS Analyze discounted products for specific brand and model (apple - (6) pages)
    Given the user navigates to the Casekaro marketplace
    When the user selects the Mobile Covers category
    And the user searches for "Apple" brand products
    Then the system should display only "Apple" brand products
    When the user accesses "Apple" brand section and searches for "iPhone 16 Pro" model
    And the user expands the product availability filter
    And the user applies the "In stock" filter option
    Then the system collects product details from 6 result pages
    And the system sorts the products by discounted price in ascending order
    Then the system generates a comprehensive product report