Task 1 - 15 mins. Identify the code smell in Banking project classes.

Prompt: Review the following Java Classes and determine the code smell for each and rank them by impact:

Starting code:
public class Main {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		boolean running = true;
		BankOperations bankOps = new BankingOperations();
		
		while (running) {
			System.out.print(
						"====================================\n"
					+ 	"    BANKING MANAGEMENT SYSTEM\n"
					+ 	"====================================\n"
					+ 	"\n"
					+ 	"1. Create Customer\n"
					+ 	"2. Create Bank Account\n"
					+ 	"3. View Customer Details\n"
					+ 	"4. Deposit Money\n"
					+ 	"5. Withdraw Money\n"
					+ 	"6. Check Account Balance\n"
					+ 	"7. Transfer Money\n"
					+ 	"8. View Transaction History\n"
					+ 	"9. Exit\n"
					+ 	"\n"
					+ 	"Please enter your choice:");
			
			String command = sc.nextLine().trim();
			try {
				switch (command) {
					case "1": {
						System.out.println("Please enter your full name: ");
						String name = sc.nextLine().trim();
						System.out.println("Please enter your email: ");
						String email = sc.nextLine().trim();
						System.out.println("Please enter your phone number: ");
						String phone = sc.nextLine().trim();
						int customerID = bankOps.createCustomer(name, email, phone);
						System.out.println("Customer have be successfully created with customer ID: " + customerID + " !");
						break;
					}
					case "2": {
						System.out.println("Please enter your Customer ID");
						int customerID = Integer.parseInt(sc.nextLine().trim());
						System.out.println("What kind of account would you like to create? (\"Savings\" or \"Current\") ");
						String accountType = sc.nextLine().trim();
						long accountID = bankOps.createAccount(customerID, accountType);
						System.out.println(accountType + " Account successfully created with ID: " + accountID);
				        break;
						
					}
					
					case "3": {
						System.out.println("Please enter your Customer ID");
						int customerID = Integer.parseInt(sc.nextLine().trim());
						bankOps.viewCustomer(customerID);
				        break;
		
					}
					
					case "4": {
						System.out.println("Please enter your account number: ");
						long accountID = Long.parseLong(sc.nextLine().trim());
						System.out.println("Please enter the amount you would like to deposit: ");
						double amount = Double.parseDouble(sc.nextLine().trim());
						bankOps.depositAccount(accountID, amount);
				        break;
		
					}
					case "5": {
						System.out.println("Please enter your account number: ");
						long accountID = Long.parseLong(sc.nextLine().trim());
						System.out.println("Please enter the amount you would like to withdraw: ");
						double amount = Double.parseDouble(sc.nextLine().trim());
						bankOps.withdrawAccount(accountID, amount);
				        break;
		
					}
					case "6": {
						System.out.println("Please enter your account number: ");
						long accountID = Long.parseLong(sc.nextLine().trim());
						bankOps.checkAccount(accountID);
				        break;
		
					}
					case "7": {
						System.out.println("Please enter your account number: ");
						long fromAccount = Long.parseLong(sc.nextLine().trim());
						System.out.println("Please enter the account number you would like to transfer to: ");
						long toAccount = Long.parseLong(sc.nextLine().trim());
						System.out.println("Please enter the amount you would like to transfer: ");
						double amount = Double.parseDouble(sc.nextLine().trim());
						bankOps.transferAccount(fromAccount, toAccount, amount);
				        break;
		
					}
					case "8": {
						System.out.println("Please enter your account number: ");
						long accountID = Long.parseLong(sc.nextLine().trim());
						List<Transaction> accountTransactions = bankOps.viewTransaction(accountID);
						for (Transaction transaction: accountTransactions) {
							System.out.println(transaction);
						}
				        break;
		
					}
				    
					case "9": {
				        System.out.println("Thank you for banking with us");
				        running = false;
				        break;
					}
				    default:
				        System.out.println("Invalid option");
				}
			}
			catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please enter numeric values where required.");
            } 
			catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
		}
		sc.close();
	}
}

public class BankingOperations implements BankOperations{

	@Override
	public int createCustomer(String name, String email, String phone) {
		String sql = "INSERT INTO customers (customer_name, email, phone) VALUES  (?, ?, ?)";
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, name);
			statement.setString(2, email);
			statement.setString(3, phone);
			statement.executeUpdate();
			try (ResultSet rs = statement.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getInt(1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Could not create customer: " + name);
		}
		return -1;
	}

	@Override
	public long createAccount(int customerID, String accountType) {
		String sql = "INSERT INTO accounts (customer_id, account_type) VALUES (?, ?)";
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			statement.setInt(1, customerID);
			statement.setString(2, accountType);
			statement.executeUpdate();
			try (ResultSet rs = statement.getGeneratedKeys()) {
				if (rs.next()) {
					return rs.getLong(1);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Could not new create account");
		}
		return -1;
	}

	@Override
	public Customer viewCustomer(int customerID) {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection()
				PreparedStatement statement = conn.preparedStatement(sql)) {
			statement.setInt(1, customerID);
			try (ResultSet rs = statement.executeQuery()) {
				if (rs.next()) {
					return new Customer(
							rs.getInt("customer_id"),
							rs.getString("customer_name"),
							rs.getString("email"),
							rs.getString("phone"));
				} else {
					throw new IllegalArgumentException("Could not load customer from database with ID: " + customerID);
				}
			} catch (SQLException e) {
				throw new RuntimeException("Could not fetch customer account");
				}
		}
		return null;
	}
}

Response:
Code smells identified and ranked by impact

	1. Large / bloated class — Main (High impact)
	Main mixes menu rendering, input handling, control flow, output, parsing, exception handling, and invocation of bank operations. It is effectively a long switch-based main method, making changes, testing, and maintenance difficult.
	2. Feature envy / mixed responsibilities — `BankingOperations` (High impact)
	Although service-oriented, this class mixes customer/account persistence logic and database access for all operations. It would benefit from separate customer, account, transaction, and database repositories or services.
	3. Resource/connection management smell — `DBConnection.getConnection()` (High impact)
	Connections are obtained repeatedly and hidden inside a static utility. If getConnection() opens a new connection without pool/configuration management, this creates performance, scalability, and transaction-control concerns.
	4. Improper catch scope and exception handling — `BankingOperations` (Medium–high impact)
	SQL exceptions are converted to generic RuntimeException messages that may hide the original cause. The code should use throw new RuntimeException(message, e) or a project-specific exception while preserving the underlying failure.
	5. Primitive obsession — account, customer, and amount parameters (Medium impact)
	IDs are passed as raw int/long, and monetary values as raw double. Domain types such as CustomerId, AccountId, and BigDecimal would prevent invalid combinations and floating-point precision problems.
	6. Duplicated code — JDBC setup and result handling (Medium impact)
	Every operation repeats connection retrieval, SQL execution, generated-key handling, and exception conversion. Central repositories or a JDBC template abstraction could remove this duplication.
	7. `catch Exception` in `Main` (Medium impact)
	Catching every exception hides unexpected programming errors and produces ambiguous CLI messages. Specific exceptions should be handled separately and unexpected failures should be logged and reported safely.
	8. Primitive/string status/type values (Medium impact)
	Values such as "Savings" and "Current" are raw stings. An enum or validated domain object should represent account types.
	9. Sentinel return values such as `-1` / `null` (Medium impact)
	createCustomer, createAccount, and viewCustomer use sentinel values or null to indicate failure or absence. This is ambiguous and causes callers to rely on implementation details instead of explicit exceptions or Optional.
	10. `BankingOperations` as a “god interface” implementation (Medium impact)
	It appears to implement every banking operation through one interface and class. The interface and implementation should be split by responsibility if the full project follows this pattern.
	11. Missing transaction boundary — money transfers (Critical if transfer code uses separate SQL operations)
	Deposits, withdrawals, and especially transfers must execute as one database transaction. Without commit, rollback, and isolation handling, partial updates or data corruption may occur.
	12. UI formatting and business logic in `main` (Medium impact)
	The menu and user-facing text should not belong to the Main class. A CLI/controller layer should handle input and output, while BankingOperations should handle application rules.
	13. Raw numeric parsing in UI code (Low–medium impact)
	parseInt and parseDouble are performed directly inside switch branches. This is especially unsafe for money because double can introduce precision issues.

Recommended refactoring priority

	1. Fix financial transaction consistency by introducing database transactions and BigDecimal.
	2. Separate CLI concerns from banking behavior.
	3. Add repository/service/domain boundaries instead of one large implementation.
	4. Replace broad/sentinel error handling with typed exceptions and explicit optional result handling.
	5. Remove duplicated JDBC boilerplate and centralize connection management.

A more robust structure would resemble:

CLI / Controller
  -> BankingService
       -> CustomerRepository
       -> AccountRepository
       -> TransactionRepository
       -> DatabaseTransactionManager
       
The highest architectural risk is the large class/mixed responsibilities + incomplete transaction handling combination, because it makes both correctness and change safety difficult.