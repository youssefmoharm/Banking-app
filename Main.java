import java.util.*;
public class Main {
    private static HashMap<Integer, BankAccount> accounts = new HashMap<>();
    private static int accountCounter = 1001; // Starting account number
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Banking Application ===");
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            int choice = readInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1:
                    createAccount(scanner);
                    break;
                case 2:
                    login(scanner);
                    break;
                case 3:
                    System.out.println("Thank you for using the Banking Application!");
                    scanner.close();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    /** Reads a whole line and parses an int, re-prompting instead of crashing on bad input. */
    static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("\nInput closed. Goodbye!");
                System.exit(0);
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    static double readAmount(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("\nInput closed. Goodbye!");
                System.exit(0);
            }
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the message below
            }
            System.out.println("Please enter a number, for example 250 or 99.50.");
        }
    }

    static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    private static void createAccount(Scanner scanner) {
        String name = readLine(scanner, "Enter account holder's name: ").trim();
        String password = readLine(scanner, "Set a password for the account (at least 4 characters): ");

        BankAccount newAccount;
        try {
            newAccount = new BankAccount(name, accountCounter, password);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not create account: " + e.getMessage());
            return;
        }
        accountCounter++;
        accounts.put(newAccount.getAccountNumber(), newAccount);

        System.out.println("Account created successfully!");
        System.out.println("Account Holder: " + newAccount.getAccountHolderName());
        System.out.println("Account Number: " + newAccount.getAccountNumber());
    }

    private static void login(Scanner scanner) {
        int accountNumber = readInt(scanner, "Enter account number: ");
        String password = readLine(scanner, "Enter password: ");

        BankAccount account = accounts.get(accountNumber);
        if (account != null && account.verifyPassword(password)) {
            System.out.println("Login successful! Welcome, " + account.getAccountHolderName());
            accountMenu(scanner, account);
        } else {
            System.out.println("Invalid account number or password!");
        }
    }

    private static void accountMenu(Scanner scanner, BankAccount account) {
        while (true) {
            System.out.println("\n=== Account Menu ===");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Check Balance");
            System.out.println("4. Transaction History");
            System.out.println("5. Calculate Interest");
            System.out.println("6. Apply for Loan");
            System.out.println("7. Repay Loan");
            System.out.println("8. Check Loan Balance");
            System.out.println("9. Calculate Loan Interest");
            System.out.println("10. Logout");
            int choice = readInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1:
                    double depositAmount = readAmount(scanner, "Enter deposit amount: ");
                    account.deposit(depositAmount);
                    break;
                case 2:
                    double withdrawAmount = readAmount(scanner, "Enter withdrawal amount: ");
                    account.withdraw(withdrawAmount);
                    break;
                case 3:
                    System.out.println("Current Balance: " + BankAccount.money(account.getBalance()));
                    break;
                case 4:
                    account.showTransactionHistory();
                    break;
                case 5:
                    int years = readInt(scanner, "Enter the number of years for interest calculation: ");
                    account.calculateInterest(years);
                    break;
                case 6:
                    double loanAmount = readAmount(scanner, "Enter loan amount: ");
                    account.applyForLoan(loanAmount);
                    break;
                case 7:
                    double repaymentAmount = readAmount(scanner, "Enter loan repayment amount: ");
                    account.repayLoan(repaymentAmount);
                    break;
                case 8:
                    System.out.println("Current Loan Balance: " + BankAccount.money(account.getLoanBalance()));
                    break;
                case 9:
                    int loanYears = readInt(scanner, "Enter the number of years for loan interest calculation: ");
                    account.calculateLoanInterest(loanYears);
                    break;
                case 10:
                    System.out.println("Logged out successfully!");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}
