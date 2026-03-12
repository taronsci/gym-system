Feature: User login

  Scenario: Successful trainer login
    Given a trainer with username "Johnny.Doe" exists
    And the user "Johnny.Doe" is not authenticated
    When user "Johnny.Doe" tries to log in
    Then the response status should be 200
    And the response contains a jwt token

  Scenario: Failed trainee login
    Given a trainee with username "Jane.Doe" does not exist
    And the user "Jane.Doe" is not authenticated
    When user "Jane.Doe" tries to log in
    Then the response status should be 401