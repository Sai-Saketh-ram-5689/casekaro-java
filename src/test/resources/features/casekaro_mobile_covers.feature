Feature: Buy Glass material for Samsung S24 case on Casekaro

  Scenario: Search the model, pick the second product, and add Glass variant
    Given I open the Casekaro homepage
    When I open the Mobile Covers page
    And I search the model page for Apple
    Then unrelated brand suggestions should not be visible
    When I search for Samsung s24 and choose the exact suggestion
    Then I should land on the Samsung s24 collection page
    When I open the second product quick add dialog
    And I add the Glass material to the cart
    Then the cart should contain one item for the same product
    And I print the cart item details to the console