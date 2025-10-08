Feature: Trips

  Scenario: User exports a trip to PDF
    Given the user selects the trip named "Fun trip" that they want to export
    And the user chooses where to save the exported trip
    Then the trip is saved in PDF format to the chosen file location