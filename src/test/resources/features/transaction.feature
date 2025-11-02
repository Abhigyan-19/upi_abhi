Feature: Transactions

Scenario: User sends money successfully
  Given the login API is available
  When I login with email "test@upi.com" and password "12345"
  Then login status should be 200
  And login response should contain JWT token
  Given the transaction API is available
  When I send 200 to UPI "receiver@upi"
  Then transaction status should be 200
  And transaction response should contain "Transaction successful"
