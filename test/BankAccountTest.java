/**
 * Dependency-free tests. Run with:
 *   javac -d out *.java test/*.java && java -ea -cp out BankAccountTest
 */
public class BankAccountTest {
    private static int passed = 0;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
    }

    private static boolean throwsIAE(Runnable r) {
        try {
            r.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static BankAccount account() {
        return new BankAccount("Alice", 1001, "secret");
    }

    public static void main(String[] args) {
        // password handling
        BankAccount a = account();
        check(a.verifyPassword("secret"), "correct password accepted");
        check(!a.verifyPassword("Secret"), "wrong password rejected");
        check(!a.verifyPassword(null), "null password rejected");
        check(throwsIAE(() -> new BankAccount("", 1, "secret")), "blank name rejected");
        check(throwsIAE(() -> new BankAccount("Bob", 1, "abc")), "short password rejected");

        // deposits and withdrawals
        a.deposit(100);
        check(a.getBalance() == 100, "deposit adds to balance");
        a.deposit(-5);
        a.deposit(Double.NaN);
        a.deposit(Double.POSITIVE_INFINITY);
        check(a.getBalance() == 100, "invalid deposits ignored");
        a.withdraw(30);
        check(a.getBalance() == 70, "withdraw subtracts");
        a.withdraw(1000);
        a.withdraw(-10);
        check(a.getBalance() == 70, "overdraft and negative withdrawals refused");

        // loans
        BankAccount b = account();
        b.repayLoan(10);
        check(b.getBalance() == 0 && b.getLoanBalance() == 0, "repaying with no loan does nothing");
        b.applyForLoan(500);
        check(b.getLoanBalance() == 500, "loan recorded");
        check(b.getBalance() == 500, "loan paid into balance");
        b.repayLoan(200);
        check(b.getLoanBalance() == 300 && b.getBalance() == 300, "partial repayment");
        b.repayLoan(1000);
        check(b.getLoanBalance() == 300, "cannot repay more than balance");
        b.deposit(100);
        b.repayLoan(400);
        check(b.getLoanBalance() == 0 && b.getBalance() == 100, "over-repayment only takes what is owed");

        // interest
        BankAccount c = account();
        c.deposit(1000);
        c.calculateInterest(2);
        check(Math.abs(c.getBalance() - 1050) < 1e-9, "2 years at 2.5% simple interest");
        c.calculateInterest(0);
        c.calculateInterest(1000);
        check(Math.abs(c.getBalance() - 1050) < 1e-9, "invalid years ignored");
        c.applyForLoan(100);
        c.calculateLoanInterest(1);
        check(Math.abs(c.getLoanBalance() - 105) < 1e-9, "loan interest 5%");

        // history
        check(c.getTransactionHistory().size() == 4, "history records each successful transaction");
        check(c.getTransactionHistory().get(0).equals("Deposited: $1000.00"), "amounts formatted to 2dp");
        check(BankAccount.money(0.1 + 0.2).equals("$0.30"), "money formatting rounds");

        System.out.println("All " + passed + " checks passed.");
    }
}
