Feature: Get Trainer summary

  Scenario: Successful trainer summary retrieval
    Given trainer "John.Doe" exists in database with the following trainings:
      | 2026-10-31 11:00 | 60 |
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

  Scenario: Successful trainer summary creation
    Given trainer "John.Doe" does not exist in database
    When a trainer creation request is received with the following details:
      | trainerUsername  | John.Doe         |
      | trainerFirstName | John             |
      | trainerLastName  | Doe              |
      | isActive         | true             |
      | trainingDate     | 2026-10-31 11:00 |
      | duration         | 60               |
    Then training analytics will have hours for trainer "John.Doe" on "2026-10-31 11:00" for 60 minutes

  Scenario: Successful trainer summary deletion
    Given trainer "John.Doe" exists in database with the following trainings:
      | 2026-10-31 11:00 | 60 |
    When a trainer deletion request is received with the following details:
      | trainerUsername | John.Doe         |
      | trainingDate    | 2026-10-31 11:00 |
      | duration        | 60               |
    Then training analytics will delete hours for trainer "John.Doe" on "2026-10-31 11:00" to 0 minutes

  Scenario: Failed trainer summary deletion
    Given trainer "John.Doe" exists in database with the following trainings:
      | 2026-11-31 11:00 | 60 |
    When a trainer deletion request is received with the following details:
      | trainerUsername | John.Doe         |
      | trainingDate    | 2026-10-31 11:00 |
      | duration        | 60               |
    Then training analytics will have hours for trainer "John.Doe" on "2026-11-31 11:00" for 60 minutes