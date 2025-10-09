Feature: Trips

  Scenario: User exports a trip to PDF
    Given the user has a trip named "Fun trip" with notes "Trip Notes"
    When the user chooses where to save the exported trip
    Then the trip is saved in PDF format to the chosen file location

  Scenario: User edits a trip
    Given the user has a trip named "Fun trip" with notes "Trip Notes"
    When the user updates the trip name to "New Trip Name"
    Then the trip is saved in the database

  Scenario: user creates a new trip
    Given the user chooses a map point called "fun walk"
    When the user selects a dates "2025-10-09" "2025-10-11" and a title "Fun Trip"
    Then a new trip "Fun Trip" is created on route "fun walk" with dates "2025-10-09" "2025-10-11"

  Scenario: User adds gear to a trip
    Given the user has a trip named "Fun trip" with notes "Trip Notes"
    When the user updates the gear list to add "Fun gear"
    Then the trip is updated in the database

  Scenario: User updates start and end date of a trip
    Given the user has a trip named "Fun trip" with notes "Trip Notes"
    When the user updates the dates from "2025-10-09" to "2025-10-11"
    Then the dates are updated in the database

  Scenario: User removes gear from a trip
    Given Given the user has a trip named "Fun trip" with a single gear item "gearItem"
    When the user removes the gear item "gearItem"
    Then the "gearItem" is removed from the trip gear list

  Scenario: The user deletes a trip from their trips
    Given the user has a trip named "Fun trip" with notes "Trip Notes"
    When the user deletes the trip from their trips
    Then the trip is deleted from the database

