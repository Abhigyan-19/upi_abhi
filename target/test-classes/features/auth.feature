Feature: User Auth

Scenario: User registers successfully
  Given the registration API is available
  When I register with email "test@upi.com" and password "12345"
  Then registration status should be 200
  And registration message should contain "User registered"

Scenario: User logs in successfully
  Given the login API is available
  When I login with email "test@upi.com" and password "12345"
  Then login status should be 200
  And login response should contain JWT token
