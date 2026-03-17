Feature: Get Trainer summary

  Scenario: Successful trainer summary retrieval
    Given trainer "John.Doe" exists in database with the following trainings:
      | 2026-10-31 11:00 | 60  |
    And the api-key is valid
    When I request summary for trainer "John.Doe"
    Then The response status should be 200
    Then the response should contain the summary

  Scenario: Successful trainer summary retrieval
    Given trainer "John.Doe" exists in database with the following trainings:
      | 2026-10-31 11:00 | 60  |
      | 2026-05-31 14:00 | 120 |
      | 2026-05-27 14:00 | 120 |
    And the api-key is valid
    When I request summary for trainer "John.Doe"
    Then The response status should be 200
    Then the response should contain the summary

  Scenario: Failed trainer summary retrieval (trainer not in database)
    Given trainer "John.Doe" does not exist in database
    And the api-key is valid
    When I request summary for trainer "John.Doe"
    Then The response status should be 404

  Scenario: Failed trainer summary retrieval (incorrect API-key)
    Given trainer "John.Doe" exists in database with the following trainings:
      | 2026-10-31 11:00 | 60 |
    And the api-key is invalid
    When I request summary for trainer "John.Doe"
    Then The response status should be 401