@regression
Feature: GET Product - DummyJSON API

  Scenario: Get a single product by ID
    When I send a GET request to "/products/1"
    Then the response status should be 200
    And the response body should contain "title"
    And the response body field "$.id" should be 1
