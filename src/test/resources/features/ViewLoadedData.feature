Feature: View Loaded Data
  # As the preloaded data is Walking routes that is the data that will be used for the purpose of filtering

  Scenario: User views the entire dataset
    Given the dataset is loaded
    When the user doesnt apply any filters
    Then all routes are displayed

  Scenario Outline: User searches for a walking route by name
    Given the dataset is loaded
    When the user enters text search criteria, "<routeName>"
    Then only routes matching "<routeName>" are displayed

    # Tests multiple search scenarios, including exact matches, partial matches, and partial matches with duplicate prefixes
    Examples:
      | routeName          |
      | A Frame Hut        |
      | Mangamuka Track    |
      | Routeburn Track: K |
      | Track              |

  Scenario: User searches for a walking route that doesn't exist
    Given the dataset is loaded
    When the user enters text search criteria, "Nonexistent Route"
    Then no routes are displayed

  Scenario Outline: User filters by one or more difficulty
    Given the dataset is loaded
    When the user enters difficulty search criteria, "<difficulties>"
    Then only routes with difficulty "<difficulties>" are displayed

    Examples:
      | difficulties                              |
      | Easy                                      |
      | Expert                                    |
      | Easy, Easiest                             |
      | Easiest, Easy, Intermediate, Hard, Expert |

  Scenario: User Filters for a walking route with distance more than 5 km
    Given the dataset is loaded
    When the user searches for routes with a minimum distance of 5 km
    Then only routes longer than 5 km are displayed

  Scenario: User Filters for a walking route with distance less than 8 km
    Given the dataset is loaded
    When the user searches for routes with a maximum distance of 8 km
    Then only routes shorter than 8 km are displayed

  Scenario: User Filters for a walking route with distance more than 5 km and less than 8 km
    Given the dataset is loaded
    When the user searches for routes with a minimum distance of 5 km
    And the user searches for routes with a maximum distance of 8 km
    Then only routes shorter than 8 km are displayed
    And only routes longer than 5 km are displayed

  Scenario Outline: User filters By region(s)
    Given the dataset is loaded
    When the user searches for routes in "<regions>"
    Then only routes in "<regions>" are displayed

    Examples:
      | regions                                   |
      | canterbury                                |
      | fiordland, northland, taranaki, otago     |
      | manawatu-whanganui, nelson-tasman         |

  Scenario: User filters by region that contains no walking routes
    Given the dataset is loaded
    When the user searches for routes in "Ohio"
    Then no routes are displayed
