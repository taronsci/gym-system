Feature: Get user profile

  Scenario: Successfully retrieve profile for trainee
    Given a trainee with username "Jane.Doe" exists
    And the user "Jane.Doe" is authenticated
    When I request profile for trainee "Jane.Doe"
    Then the response status should be 200
    Then the profile should contain information about trainee "Jane.Doe"

  Scenario: Successfully retrieve profile for trainer
    Given a trainer with username "John.Doe" exists
    And the user "John.Doe" is authenticated
    When I request profile for trainer "John.Doe"
    Then the response status should be 200
    Then the profile should contain information about trainer "John.Doe"

  Scenario: Failed to retrieve profile for trainer
    Given a trainer with username "John.Doe" exists
    And the user "John.Doe" is not authenticated
    When I request profile for trainer "John.Doe"
    Then the response status should be 401

  Scenario: Failed to retrieve profile for trainee
    Given a trainee with username "Jane.Doe" does not exist
    And a trainer with username "John.Doe" exists
    And the user "John.Doe" is authenticated
    When I request profile for trainer "Jane.Doe"
    Then the response status should be 404

