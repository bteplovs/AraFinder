Feature: View Loaded Data

  Background: Initial Setup
    Given the dataset is loaded

  Scenario: User views the entire dataset
    When the user doesnt apply any filters
    Then all routes are displayed

  Scenario Outline: User searches for a walking route by name
    When the user searches for "<routeName>"
    Then only routes matching "<routeName>" are displayed

    Examples:
      | routeName          |
      | A Frame Hut        |
      | Mangamuka Track    |
      | Routeburn Track: K |
      | Track              |

  Scenario: User searches for a walking route that doesn't exist
    When the user searches for "Nonexistent Route"
    Then no routes are displayed

  Scenario Outline: User filters by one or more difficulty
    When the user filters routes by difficulty "<difficulties>"
    Then only routes with difficulty "<difficulties>" are displayed

    Examples:
      | difficulties                              |
      | Easy                                      |
      | Expert                                    |
      | Easy, Easiest                             |
      | Easiest, Easy, Intermediate, Hard, Expert |

  Scenario: User Filters for a walking route with distance more than 5 km
    When the user filters by routes with a minimum distance of 5 km
    Then only routes longer than 5 km are displayed

  Scenario: User Filters for a walking route with distance less than 8 km
    When the user filters by routes with a maximum distance of 8 km
    Then only routes shorter than 8 km are displayed

  Scenario: User Filters for a walking route with distance more than 5 km and less than 8 km
    When the user filters by routes with a minimum distance of 5 km
    And the user filters by routes with a maximum distance of 8 km
    Then only routes shorter than 8 km are displayed
    And only routes longer than 5 km are displayed

  Scenario Outline: User filters By region(s)
    When the user searches for routes in "<regions>"
    Then only routes in "<regions>" are displayed

    Examples:
      | regions                               |
      | canterbury                            |
      | fiordland, northland, taranaki, otago |
      | manawatu-whanganui, nelson-tasman     |

  Scenario: User filters by region that contains no walking routes
    When the user searches for routes in "Ohio"
    Then no routes are displayed

  Scenario: User Filter by multiple fields
    When the user searches for "Track"
    And the user filters by routes with a minimum distance of 5 km
    And the user filters by routes with a maximum distance of 8 km
    And  the user searches for routes in "canterbury"
    Then  only routes matching "Track" are displayed
    And only routes shorter than 8 km are displayed
    And only routes longer than 5 km are displayed
    And only routes in "canterbury" are displayed

  Scenario: User filters by multiple fields and no data matches criteria
    When the user searches for "Amazing Track"
    And the user filters by routes with a minimum distance of 5 km
    And the user filters by routes with a maximum distance of 8 km
    And  the user searches for routes in "canterbury"
    Then no routes are displayed
