// Practical Task – Concurrency – Multithreaded Bank Account
// In the virtual bank "ConcurrentBank", it was decided to introduce multithreading to process customer account operations. 
// The system must support concurrent deposits (deposit), withdrawals (withdraw), and transfers (transfer) between accounts.
//  Each account has a unique account number.

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;

class BankAccount {
    private static int nextId = 1;
    private int accountNumber;
    private double balance;

    private ReentrantLock lock = new ReentrantLock();

    BankAccount(double initBalance) {
        this.accountNumber = nextId++;
        this.balance = initBalance;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public void deposit(double amount) {
        lock.lock();
        // only one thread can do this at a time
        try {
            balance += amount;
        } finally {
            lock.unlock();
            // number of times lock called same time, call unlock
        }
    }

    public boolean withdraw(double amount) {
        lock.lock();
        // only one thread can do this at a time
        try {
            if (balance >= amount) {
                balance -= amount;
                return true;
            }
            return false;
        } finally {
            lock.unlock();
            // number of times lock called same time, call unlock
        }
    }

    public double getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public ReentrantLock getLock() {
        return lock;
    }
}

// all operations will be performed paralelly
class ConcurrentBank {
    private List<BankAccount> accounts = new CopyOnWriteArrayList<>();

    public BankAccount createAccount(double initBalance) {
        BankAccount bankAccount = new BankAccount(initBalance);
        accounts.add(bankAccount);
        return bankAccount;
    }

    public void transfer(BankAccount from, BankAccount to, double amount) {
        // deadlock prevention put the lock in same order

        BankAccount first = from.getAccountNumber() < to.getAccountNumber() ? from : to;
        BankAccount second = from.getAccountNumber() < to.getAccountNumber() ? to : from;

        first.getLock().lock();
        second.getLock().lock();

        try {
            if (from.getBalance() >= amount) {
                from.withdraw(amount);
                to.deposit(amount);
                System.out.println(
                        amount + " transferred from " + from.getAccountNumber() + " to " + to.getAccountNumber());
            }

        } finally {
            first.getLock().unlock();
            second.getLock().unlock();
        }
    }

    public double getTotalBalance() {
        double total = 0;
        for (BankAccount bankAccount : accounts) {
            total += bankAccount.getBalance();
        }
        return total;
    }
}

public class ConcurrentBankPractice {
    public static void main(String[] args) {
        ConcurrentBank bank = new ConcurrentBank();

        BankAccount account1 = bank.createAccount(1000);
        BankAccount account2 = bank.createAccount(500);

        Thread t1 = new Thread(() -> bank.transfer(account1, account2, 200));

        Thread t2 = new Thread(() -> bank.transfer(account2, account1, 100));

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (Exception e) {
        }

        System.out.println("Total balance: " + bank.getTotalBalance());

    }
}
