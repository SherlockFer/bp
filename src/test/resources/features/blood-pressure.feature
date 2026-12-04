Feature: Blood pressure category calculation
  Blood pressure readings must use the highest-severity X or Y indicator.

  Scenario: High systolic indicator
    Given a systolic reading of 150
    And a diastolic reading of 85
    When the blood pressure category is calculated
    Then the category should be HIGH

  Scenario: High diastolic indicator
    Given a systolic reading of 95
    And a diastolic reading of 100
    When the blood pressure category is calculated
    Then the category should be HIGH

  Scenario: Pre-high systolic indicator
    Given a systolic reading of 125
    And a diastolic reading of 75
    When the blood pressure category is calculated
    Then the category should be PRE_HIGH

  Scenario: Ideal reading
    Given a systolic reading of 100
    And a diastolic reading of 60
    When the blood pressure category is calculated
    Then the category should be IDEAL

  Scenario: Low reading
    Given a systolic reading of 85
    And a diastolic reading of 55
    When the blood pressure category is calculated
    Then the category should be LOW
