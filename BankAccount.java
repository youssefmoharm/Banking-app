import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.*;

public class BankAccount {
    private String accountHolderName;
    private int accountNumber;
    private final byte[] passwordSalt;
    private final byte[] passwordHash;
    private double balance;
    private double loanBalance; // Loan amount taken by the account holder
    private List<String> transactionHistory;
    private static final double ANNUAL_INTEREST_RATE = 2.5; // 2.5% annual interest
    private static final double LOAN_INTEREST_RATE = 5.0; // 5% annual loan interest
    public static final double MAX_AMOUNT = 1_000_000_000; // sanity cap per transaction
    public static final int MAX_YEARS = 100;

    public BankAccount(String accountHolderName, int accountNumber, String password) {
        this.accountHolderName = accountHolderName;
        this.accountNumber = accountNumber;
        if (accountHolderName == null || accountHolderName.isBlank()) {
            throw new IllegalArgumentException("Account holder name is required");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters");
        }
        this.passwordSalt = new byte[16];
        new SecureRandom().nextBytes(this.passwordSalt);
        this.passwordHash = hash(password, this.passwordSalt);
        this.balance = 0.0;
        this.loanBalance = 0.0;
        this.transactionHistory = new ArrayList<>();
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public boolean verifyPassword(String inputPassword) {
        if (inputPassword == null) {
            return false;
        }
        // Constant-time comparison of salted SHA-256 hashes; the plain password is never stored.
        return MessageDigest.isEqual(passwordHash, hash(inputPassword, passwordSalt));
    }

    private static byte[] hash(String password, byte[] salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static boolean isValidAmount(double amount) {
        return amount > 0 && Double.isFinite(amount) && amount <= MAX_AMOUNT;
    }

    public static String money(double amount) {
        return String.format("$%.2f", amount);
    }

    public List<String> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }

    public double getBalance() {
        return balance;
    }

    public double getLoanBalance() {
        return loanBalance;
    }

    public void deposit(double amount) {
        if (isValidAmount(amount)) {
            balance += amount;
            transactionHistory.add("Deposited: " + money(amount));
            System.out.println("Successfully deposited " + money(amount));
        } else {
            System.out.println("Invalid deposit amount!");
        }
    }

    public void withdraw(double amount) {
        if (isValidAmount(amount) && amount <= balance) {
            balance -= amount;
            transactionHistory.add("Withdrew: " + money(amount));
            System.out.println("Successfully withdrew " + money(amount));
        } else if (isValidAmount(amount)) {
            System.out.println("Insufficient balance!");
        } else {
            System.out.println("Invalid withdrawal amount!");
        }
    }

    public void applyForLoan(double amount) {
        if (isValidAmount(amount)) {
            loanBalance += amount;
            balance += amount; // the loan is paid into the account
            transactionHistory.add("Loan taken: " + money(amount));
            System.out.println("Loan of " + money(amount) + " granted.");
        } else {
            System.out.println("Invalid loan amount!");
        }
    }

    public void repayLoan(double amount) {
        if (loanBalance <= 0) {
            System.out.println("You have no outstanding loan.");
        } else if (isValidAmount(amount) && amount <= balance) {
            if (amount >= loanBalance) {
                balance -= loanBalance;
                transactionHistory.add("Loan repaid: " + money(loanBalance));
                loanBalance = 0.0;
                System.out.println("Loan fully repaid!");
            } else {
                loanBalance -= amount;
                balance -= amount;
                transactionHistory.add("Loan repayment: " + money(amount));
                System.out.println("Loan partially repaid. Remaining loan balance: " + money(loanBalance));
            }
        } else if (isValidAmount(amount)) {
            System.out.println("Insufficient balance for loan repayment!");
        } else {
            System.out.println("Invalid repayment amount!");
        }
    }

    public void calculateInterest(int years) {
        if (years > 0 && years <= MAX_YEARS) {
            double interest = (balance * ANNUAL_INTEREST_RATE * years) / 100;
            balance += interest;
            transactionHistory.add("Interest earned for " + years + " years: " + money(interest));
            System.out.println("Interest of " + money(interest) + " added for " + years + " years.");
        } else {
            System.out.println("Invalid number of years for interest calculation.");
        }
    }

    public void calculateLoanInterest(int years) {
        if (years > 0 && years <= MAX_YEARS) {
            double interest = (loanBalance * LOAN_INTEREST_RATE * years) / 100;
            loanBalance += interest;
            transactionHistory.add("Loan interest added for " + years + " years: " + money(interest));
            System.out.println("Loan interest of " + money(interest) + " added for " + years + " years.");
        } else {
            System.out.println("Invalid number of years for loan interest calculation.");
        }
    }

    public void showTransactionHistory() {
        System.out.println("\nTransaction History for Account: " + accountNumber);
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (String transaction : transactionHistory) {
                System.out.println(transaction);
            }
        }
    }
}
