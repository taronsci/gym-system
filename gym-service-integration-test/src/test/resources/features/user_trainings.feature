Feature: Get user trainings

  Scenario: Successfully retrieve trainings for trainer
    Given a trainer with username "Johnny.Doe" exists
    And the user "Johnny.Doe" is authenticated
    And a trainee with username "Jane.Doe" exists
    And a training exists between trainer "Johnny.Doe" and trainee "Jane.Doe"
    When I request trainings for trainer "Johnny.Doe"
    Then the response status should be 200
    Then the trainings list should contain the training with trainee "Jane.Doe"

  Scenario: Successfully retrieve trainings for trainee
    Given a trainer with username "Johnny.Doe" exists
    And the user "Jane.Doe" is authenticated
    And a trainee with username "Jane.Doe" exists
    And a training exists between trainer "Johnny.Doe" and trainee "Jane.Doe"
    When I request trainings for trainee "Jane.Doe"
    Then the response status should be 200
    Then the trainings list should contain the training with trainer "Johnny.Doe"

  Scenario: User not found
    Given a trainer with username "NotJane.Doe" does not exist
    And a trainer with username "Johnny.Doe" exists
    And the user "Johnny.Doe" is authenticated
    When I request trainings for trainer "NotJane.Doe"
    Then the response status should be 404

  Scenario: User verification failed
    Given a trainer with username "Johnny.Doe" exists
    And the user "Johnny.Doe" is not authenticated
    When I request trainings for trainer "Johnny.Doe"
    Then the response status should be 401