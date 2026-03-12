Feature: training

  Scenario: Successful training creation
    Given a trainer with username "Johnny.Doe" exists
    And the user "Johnny.Doe" is authenticated
    And a trainee with username "Jane.Doe" exists
    When I create a training between trainer "Johnny.Doe" and trainee "Jane.Doe" on "2026-10-31 11:00" for 60 minutes
    Then the response status should be 201
    Then training analytics will update hours for trainer "Johnny.Doe" on "2026-10-31 11:00" to 60 minutes

  Scenario: Failed training creation
    Given a trainer with username "Johnny.Doe" does not exist
    And a trainer with username "Alice.Brooks" exists
    And the user "Alice.Brooks" is authenticated
    And a trainee with username "Jane.Doe" exists
    When I create a training between trainer "Johnny.Doe" and trainee "Jane.Doe" on "2026-10-31 11:00" for 60 minutes
    Then the response status should be 404
