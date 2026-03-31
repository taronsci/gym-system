Feature: Delete trainee

  Scenario: Successful trainee deletion
    Given a trainee with username "John.Doe" exists
    And a trainer with username "Jane.Doe" exists
    And the user "Jane.Doe" is authenticated
    When I delete trainee "John.Doe"
    Then the response status should be 204
    And the response should have no body

  Scenario: Failed to delete trainee (not verified)
    Given a trainee with username "test.test" exists
    And a trainer with username "Dave.Morris" exists
    And the user "Dave.Morris" is not authenticated
    When I delete trainee "test.test"
    Then the response status should be 401

  Scenario: Failed to delete trainee (not found)
    Given a trainee with username "test.test" does not exist
    And a trainer with username "Dave.Morris" exists
    And the user "Dave.Morris" is authenticated
    When I delete trainee "test.test"
    Then the response status should be 404
