Feature: SMS Routing Service
  As an API consumer
  I want to send SMS messages through the routing service
  So that messages are routed to the correct carrier and opt-outs are enforced

  Scenario: Send to a valid Australian number
    When I send a message to "+61491570156" with content "Hello world"
    Then the response status should be 200
    And the message status should be "DELIVERED"

  Scenario: Send to a valid New Zealand number
    When I send a message to "+6421234567" with content "Hello world"
    Then the response status should be 200
    And the message status should be "DELIVERED"

  Scenario: Send to an international number routes to Global
    When I send a message to "+12025550123" with content "Hello world"
    Then the response status should be 200
    And the message status should be "DELIVERED"

  Scenario: Send to an opted-out number is blocked
    Given the number "+61491570100" is opted out
    When I send a message to "+61491570100" with content "Hello world"
    Then the response status should be 200
    And the message status should be "BLOCKED"

  Scenario: Get status of a sent message
    Given I have sent a message to "+61491570156" with content "Hello world"
    When I get the status of that message
    Then the response status should be 200
    And the message status should be "DELIVERED"

  Scenario: Blocked message status is retrievable via status endpoint
    Given the number "+61491570102" is opted out
    And I have sent a message to "+61491570102" with content "Hello world"
    When I get the status of that message
    Then the response status should be 200
    And the message status should be "BLOCKED"

  Scenario: Get status of an unknown message
    When I get the status of message "unknown-id"
    Then the response status should be 404

  Scenario: Send with an invalid phone number is rejected
    When I send a message to "+61abc" with content "Hello world"
    Then the response status should be 400

  Scenario: Send with missing content is rejected
    When I send a message to "+61491570156" with no content
    Then the response status should be 400

  Scenario: Send with an unsupported format is rejected
    When I send a message to "+61491570156" with an unsupported format
    Then the response status should be 400

  Scenario: Opt out with an invalid phone number is rejected
    When I opt out the number "+61abc"
    Then the response status should be 400

  Scenario: Opt out a new number
    When I opt out the number "+61491570200"
    Then the response status should be 200
    And the opt-out result should be "OPTED_OUT"

  Scenario: Opt out an already opted-out number
    Given the number "+61491570201" is opted out
    When I opt out the number "+61491570201"
    Then the response status should be 200
    And the opt-out result should be "ALREADY_OPTED_OUT"
