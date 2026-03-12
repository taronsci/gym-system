Feature: User registration

  Scenario: Successful trainer signup
    Given a valid trainer registration request
    When I send a POST request to "/gym/trainers"
    Then the response status should be 201
    And the response contains a username and password

  Scenario: Successful trainee signup
    Given a valid trainee registration request
    When I send a POST request to "/gym/trainees"
    Then the response status should be 201
    And the response contains a username and password

  Scenario: Failed trainer signup
    Given a trainer registration request without last name
    When I send a POST request to "/gym/trainers"
    Then the response status should be 400
    And the response contains validation error for "userData.lastName"

  Scenario: Failed trainee signup
    Given a trainee registration request with future date of birth
    When I send a POST request to "/gym/trainees"
    Then the response status should be 400
    And the response contains validation error for "dateOfBirth"