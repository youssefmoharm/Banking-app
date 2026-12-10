# Banking App

[![CI](https://github.com/youssefmoharm/Banking-app/actions/workflows/ci.yml/badge.svg)](https://github.com/youssefmoharm/Banking-app/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17%2B-orange)

A command-line banking system written in Java. You can open accounts, log in with a password, deposit and withdraw, take and repay loans, add interest and view each account's transaction history. It is a small, dependency-free project for practising object-oriented design.

## Features

- **Accounts:** create several accounts, each with a holder name, a generated account number (from 1001) and a password.
- **Secure login:** passwords are stored as a salted SHA-256 hash and checked in constant time. The plain text is never kept.
- **Money:** deposits and withdrawals are validated, and an account can't overdraw.
- **Loans:** a loan is paid into the balance. Repayments come out of the balance and never take more than is owed.
- **Interest:** simple interest of 2.5% a year on savings and 5% a year on loans.
- **History:** every successful transaction is recorded, with amounts shown to 2 decimal places.
- **Robust input:** typing letters where a number is expected asks again instead of crashing.

## Getting started

Requires Java 17 or newer.

```bash
git clone https://github.com/youssefmoharm/Banking-app.git
cd Banking-app
javac -d out *.java
java -cp out Main
```

### Example session

```
=== Banking Application ===
1. Create Account
2. Login
3. Exit
Choose an option: 1
Enter account holder's name: Alice
Set a password for the account (at least 4 characters): ****
Account created successfully!
Account Number: 1001
```

## Running the tests

```bash
javac -d out *.java test/*.java
java -ea -cp out BankAccountTest
```

`test/BankAccountTest.java` has 21 checks with no external libraries. They cover passwords, deposits and withdrawals, loans, interest and history formatting. GitHub Actions runs them on Java 17 and 21, plus a scripted CLI session.

## Project structure

| File | Purpose |
|---|---|
| `Main.java` | Menus and input handling |
| `BankAccount.java` | Account state and rules: balance, loans, interest, history, password hash |
| `test/BankAccountTest.java` | Unit checks |
| `.github/workflows/ci.yml` | Continuous integration |

## Business rules

| Rule | Value |
|---|---|
| Minimum password length | 4 characters |
| Largest single transaction | 1,000,000,000 |
| Interest period | 1 to 100 years |
| Savings interest | 2.5% a year (simple) |
| Loan interest | 5% a year (simple) |

## Limitations

- Accounts live in memory and are lost when the program exits.
- Money is held as a `double`. A production system would use `BigDecimal` or integer cents.

## Author

Youssef Moharm, [GitHub](https://github.com/youssefmoharm)
