Feature: View Loaded Data
  # As the preloaded data is Walking routes that is the data that will be used for the purpose of filtering

  Scenario: User views the entire dataset
    Given the dataset is loaded
    When the user doesnt apply any filters
    Then the system filters the dataset and displays All routes

  Scenario Outline: User searches for a walking route by name
    Given the dataset is loaded
    When the user enters text search criteria, "<routeName>"
    Then the system filters the dataset and displays only routes matching "<routeName>"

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
    Then the system filters the dataset and displays zero matching routes

  Scenario Outline: User filters by one difficulty
    Given the dataset is loaded
    When the user enters difficulty search criteria, "<difficulties>"
    Then the system filters the dataset and displays only routes with difficulty "<difficulties>"

    Examples:
      | difficulties                              |
      | Easy                                      |
      | Expert                                    |
      | Easy, Easiest                             |
      | Easiest, Easy, Intermediate, Hard, Expert |
