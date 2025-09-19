Feature: Import External data
  Scenario: Successful Data Upload
    Given Upload Data screen is displayed
    When User gives good xlsx file
    Then The data is inserted into the database