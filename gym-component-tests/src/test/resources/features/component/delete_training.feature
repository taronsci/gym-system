Feature: training deletion

  Scenario: Successful training deletion
    Given a trainer with username "Sam.Doe" exists
    And the user "Sam.Doe" is authenticated
    And a trainee with username "Jane.Doe" exists
    And I create a training between trainer "Sam.Doe" and trainee "Jane.Doe" on "2026-10-31 11:00" for 90 minutes
    Then training analytics will update hours for trainer "Sam.Doe" on "2026-10-31 11:00" to 90 minutes
    When I delete the training
    Then the response status should be 204
    Then the response should have no body
    Then training analytics will delete hours for trainer "Sam.Doe" on "2026-10-31 11:00" to 0 minutes
