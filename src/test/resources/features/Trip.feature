Feature: Trips

  Scenario: User exports a trip to PDF
    Given the user has a trip named "Fun trip" with notes "Trip Notes"
    When the user chooses where to save the exported trip
    Then the trip is saved in PDF format to the chosen file location

  Scenario: User edits a trip
    Given the user has a trip named "Fun trip" with notes "Trip Notes"
    When the user updates the trip name to "New Trip Name"
    Then the trip is saved in the database