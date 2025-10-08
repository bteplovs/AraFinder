Feature: cultural content
  Scenario: User adds new cultural content with English and Māori versions
    Given the user chooses to add cultural content
    When the user enters the English and Māori versions of the content
    And the user saves the content
    Then the system saves the cultural content successfully