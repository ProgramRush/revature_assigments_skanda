The main code smells in the Banking project are:

	1. Large Class / God Class
	2. BankingOperations.java mixes customer management, account operations, SQL access, transactions, and object mapping.
	3. Duplicated Code
	4. deposit() and withdraw() repeat connection, transaction, update, and logging logic.
	5. SavingsAccount and CurrentAccount have nearly identical validateWithdrawal() methods.
	6. Dead/Unused Code
	7. Account.validateWithdrawal() is never called.
	8. Transaction is imported and represented but not implemented in the menu.
	9. Main.java contains an empty generated TODO.
	10. Feature Not Implemented
	11. Transfer Money and View Transaction History menu options are stubs.
	12. Primitive Obsession / String-based Account Types
	13. Account types use "Savings" and "Current" strings instead of an enum.
	14. Long Switch Statement
	15. Main.main() uses a large switch to handle all menu operations.
	16. Poor Separation of Responsibilities
	17. Main.java mixes menu/UI logic with business operations.
	18. JDBC logic is embedded throughout BankingOperations.
	19. Improper Abstraction
	20. InvalidAccountException is used even when a customer ID is missing, which has misleading semantics.

Priority fix: split BankingOperations into separate customer, account, and transaction services, and extract common deposit/withdraw database logic.
