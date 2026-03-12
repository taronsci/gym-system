Feature: Update user profile

  Scenario: Successful trainee profile update
    Given a trainee with username "John.Doe" exists
    And the user "John.Doe" is authenticated
    When I update trainee "John.Doe" with:
      | firstName | Johnny          |
      | address   | 456 new address |
    Then the response status should be 200
    And the trainee profile response contains:
      | username  | John.Doe        |
      | firstName | Johnny          |
      | address   | 456 new address |

  Scenario: Successful trainer profile update
    Given a trainer with username "Jane.Doe" exists
    And the user "Jane.Doe" is authenticated
    When I update trainer "Jane.Doe" with:
      | lastName | Wilson |
    Then the response status should be 200
    And the trainer profile response contains:
      | username | Jane.Doe |
      | lastName | Wilson   |

  Scenario: Failed trainer profile update
    Given a trainer with username "Jane.Doe" exists
    And the user "Jane.Doe" is authenticated
    When I update trainer "Jane.Doe" with:
      | firstName |  |
    Then the response status should be 400
