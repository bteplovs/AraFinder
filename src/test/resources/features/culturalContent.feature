Feature: cultural content
  Scenario: User adds new cultural content with English and Māori versions
    Given the user chooses to add cultural content
    When the user enters the English and Māori versions of the content
    And the user saves the content
    Then the system saves the cultural content successfully

  Scenario: User adds new cultural content with English information, Maori information and a URL
    Given the user chooses to add cultural content
    When the user enters the English information, Māori information and URL
    Then the system save the cultural content with URL successfully

  Scenario: User adds new cultural content with English version, Maori version and no image
    Given the user chooses to add cultural content
    When the user enters the English and Māori versions of the content with no selected image
    Then the system saves the cultural content successfully with the default AraFinder logo path as the image

  Scenario: User adds new cultural content with English version, Maori version and selected image
    Given the user chooses to add cultural content
    When the user enters the English and Maori versions of the content with a image
    Then the system saves the cultural content successfully with the image

  Scenario: User adds new cultural content with English version, Maori version, a selected image and url
    Given the user chooses to add cultural content
    When the user enter the English version, Maori version, an image and an URL
    Then the system saves the cultural content successfully with the english info, maori info, image and url


