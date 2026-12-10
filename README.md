# Banking-app
This Java-based banking application allows users to create accounts, deposit, withdraw, check balance, view transaction history, and apply for loans. It supports password protection, interest calculation for savings and loans, and loan repayment. Multiple accounts can be managed, and transactions are securely recorded.

[![CI](https://github.com/youssefmoharm/Banking-app/actions/workflows/ci.yml/badge.svg)](https://github.com/youssefmoharm/Banking-app/actions/workflows/ci.yml)

## Run it

Requires Java 17 or newer.

```bash
javac -d out *.java
java -cp out Main
```

## Test it

```bash
javac -d out *.java test/*.java
java -ea -cp out BankAccountTest
```

The tests are plain Java with no external libraries. CI runs them on Java 17 and 21, plus a scripted CLI session.

## How it works

| Feature | Rule |
|---|---|
| Passwords | At least 4 characters. Stored as a salted SHA-256 hash and compared in constant time; the plain text is never kept. |
| Deposits / withdrawals | Must be positive, finite and at most 1,000,000,000. Withdrawals cannot exceed the balance. |
| Loans | The loan amount is paid into the balance. Repayments come out of the balance and never exceed what is owed. |
| Interest | Simple interest: 2.5% a year on savings, 5% a year on loans, for 1 to 100 years. |
| Input | Typing letters where a number is expected re-prompts instead of crashing. |

Accounts live in memory only and are lost when the program exits.
