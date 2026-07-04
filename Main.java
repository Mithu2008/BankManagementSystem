import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Customer {
    private final String name;
    private final String customerId;

    public Customer(String name, String customerId) {
        this.name = name;
        this.customerId = customerId;
    }

    public String getName() { return name; }
    public String getCustomerId() { return customerId; }
}

class Transaction {
    private final String type;
    private final double amount;
    private final double postBalance;

    public Transaction(String type, double amount, double postBalance) {
        this.type = type;
        this.amount = amount;
        this.postBalance = postBalance;
    }

    public void displayTransaction() {
        System.out.println("Type: " + type + " | Amount: " + amount + " | Balance After: " + postBalance);
    }
}

abstract class Account {
    private final String accountNumber;
    private final Customer accountHolder;
    protected double balance;
    private final List<Transaction> transactionHistory;

    public Account(String accountNumber, Customer accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
        this.transactionHistory = new ArrayList<>();
        recordTransaction("Initial Deposit", initialBalance);
    }

    public String getAccountNumber() { return accountNumber; }
    public Customer getAccountHolder() { return accountHolder; }
    public double getBalance() { return balance; }

    protected void recordTransaction(String type, double amount) {
        transactionHistory.add(new Transaction(type, amount, this.balance));
    }

    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            recordTransaction("Deposit", amount);
            System.out.println("Deposited " + amount + " to " + accountNumber);
        }
    }

    public void displayHistory() {
        System.out.println("Transaction History for Account: " + accountNumber);
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        for (Transaction t : transactionHistory) {
            t.displayTransaction();
        }
    }

    public abstract boolean withdraw(double amount);
}

class SavingsAccount extends Account {
    private final double interestRate;

    public SavingsAccount(String accountNumber, Customer accountHolder, double balance, double interestRate) {
        super(accountNumber, accountHolder, balance);
        this.interestRate = interestRate;
    }

    public void applyInterest() {
        double interest = balance * interestRate;
        balance += interest;
        recordTransaction("Interest Applied", interest);
        System.out.println("Interest of " + interest + " applied to Savings Account " + getAccountNumber());
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && (balance - amount) >= 100.0) {
            balance -= amount;
            recordTransaction("Withdrawal", amount);
            System.out.println("Withdrew " + amount + " from Savings. Remaining balance: " + balance);
            return true;
        }
        System.out.println("Withdrawal rejected: Must maintain a 100 minimum balance.");
        return false;
    }
}

class CurrentAccount extends Account {
    private final double overdraftLimit;

    public CurrentAccount(String accountNumber, Customer accountHolder, double balance, double overdraftLimit) {
        super(accountNumber, accountHolder, balance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount > 0 && (balance - amount) >= -overdraftLimit) {
            balance -= amount;
            recordTransaction("Withdrawal", amount);
            System.out.println("Withdrew " + amount + " from Current. Remaining balance: " + balance);
            return true;
        }
        System.out.println("Withdrawal rejected: Overdraft limit exceeded.");
        return false;
    }
}

class Bank {
    private final String bankName;
    private final List<Account> accounts;

    public Bank(String bankName) {
        this.bankName = bankName;
        this.accounts = new ArrayList<>();
    }

    public void addAccount(Account account) {
        accounts.add(account);
        System.out.println("Account " + account.getAccountNumber() + " successfully opened for " + account.getAccountHolder().getName());
    }

    public Account findAccount(String accountNumber) {
        for (Account acc : accounts) {
            if (acc.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                return acc;
            }
        }
        return null;
    }

    public void displayBankStatement() {
        System.out.println("BANK SUMMARY FOR " + bankName.toUpperCase());
        for (Account acc : accounts) {
            System.out.println("Holder: " + acc.getAccountHolder().getName() + 
                               " | Account ID: " + acc.getAccountNumber() + 
                               " | Balance: " + acc.getBalance());
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Bank apexBank = new Bank("Apex International Bank");
        Scanner scanner = new Scanner(System.in);
        int customerCount = 1;
        int accountCount = 101;

        while (true) {
            System.out.println("Select an option:");
            System.out.println("1. Open New Savings Account");
            System.out.println("2. Display All Bank Accounts");
            System.out.println("3. Withdraw Money");
            System.out.println("4. View Transaction History");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                System.out.print("Enter account holder name: ");
                String name = scanner.nextLine();

                System.out.print("Enter initial deposit amount: ");
                double initialDeposit = scanner.nextDouble();
                scanner.nextLine();

                String cid = "C" + customerCount;
                String accNum = "SAV-" + accountCount;
                
                Customer newCustomer = new Customer(name, cid);
                SavingsAccount newAccount = new SavingsAccount(accNum, newCustomer, initialDeposit, 0.05);
                
                apexBank.addAccount(newAccount);
                
                customerCount++;
                accountCount++;
            } else if (choice == 2) {
                apexBank.displayBankStatement();
            } else if (choice == 3) {
                System.out.print("Enter Account Number: ");
                String accNum = scanner.nextLine();
                Account acc = apexBank.findAccount(accNum);
                
                if (acc != null) {
                    System.out.print("Enter Withdrawal Amount: ");
                    double amount = scanner.nextDouble();
                    scanner.nextLine();
                    acc.withdraw(amount);
                } else {
                    System.out.println("Account not found.");
                }
            } else if (choice == 4) {
                System.out.print("Enter Account Number: ");
                String accNum = scanner.nextLine();
                Account acc = apexBank.findAccount(accNum);
                
                if (acc != null) {
                    acc.displayHistory();
                } else {
                    System.out.println("Account not found.");
                }
            } else if (choice == 5) {
                System.out.println("Exiting application.");
                break;
            } else {
                System.out.println("Invalid choice. Try again.");
            }
            System.out.println();
        }
        scanner.close();
    }
}
