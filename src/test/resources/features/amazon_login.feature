Feature: Amazon Login
  As a user
  I want to login to Amazon

  @ui
  Scenario: Failed login with invalid credentials
    Given I am on the Amazon homepage
    When I click on Sign in button
    And I enter invalid email "invalid@email.com"
    And I click Continue button
    Then I should see an error message