Feature: Fetching trainer summary

  Scenario: test
    Given a trainer with username "Johnny.Doe" exists
    And the user "Johnny.Doe" is authenticated
#    And a trainee exists
#    And a training exists between trainer "Johnny.Doe" and that trainee on "2026-09-25 14:00" for 90 minutes
#    And a training exists between trainer "Johnny.Doe" and that trainee on "2026-10-31 11:00" for 60 minutes
#    When I request trainer summary for trainer "Johnny.Doe"
    When I request profile for trainer "Johnny.Doe"
    Then the response status should be 200
#    Then training analytics will update hours for trainer "Johnny.Doe" on "2026-09-25 14:00" to 90 minutes
#    Then training analytics will update hours for trainer "Johnny.Doe" on "2026-10-31 11:00" to 60 minutes
#    Then the response should contain the training summary for trainer "Johnny.Doe"

  Scenario: Successful retrieve trainer summary
    Given a trainer with username "Johnny.Doe" exists
    And the user "Johnny.Doe" is authenticated
    And a trainee exists
    And a training exists between trainer "Johnny.Doe" and that trainee on "2026-09-25 14:00" for 90 minutes
#    And a training exists between trainer "Johnny.Doe" and that trainee on "2026-10-31 11:00" for 60 minutes
    When I request trainer summary for trainer "Johnny.Doe"
    Then the response status should be 200
    Then training analytics will update hours for trainer "Johnny.Doe" on "2026-09-25 14:00" to 90 minutes
#    Then training analytics will update hours for trainer "Johnny.Doe" on "2026-10-31 11:00" to 60 minutes
    Then the response should contain the training summary for trainer "Johnny.Doe"
