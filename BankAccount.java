import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.TimeUnit;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BankAccount {
    private final String accountId;
    private final String accountHolder;
    private final String pin;
    private long balanceInCents;
    private final List<String> transactionHistory = new ArrayList<>();

    public static final long MIN_BALANCE_CENTS = 100000L;
    public final Lock lock = new ReentrantLock();
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public BankAccount(String accountId, String accountHolder, String pin, double initialDeposit) {
        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.pin = pin;
        this.balanceInCents = (long) (initialDeposit * 100);
        addLog("Account opened with initial deposit of $" + initialDeposit);
    }

    public boolean validatePin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public void deposit(long amount) {
        lock.lock();
        try {
            balanceInCents += amount;
            addLog("Self-Deposit: +$" + (amount / 100.0) + " (Deposited by you)");
        } finally {
            lock.unlock();
        }
    }

    public void withdraw(long amount) throws InSufficientFundsException {
        lock.lock();
        try {
            if ((balanceInCents - amount) < MIN_BALANCE_CENTS) {
                throw new InSufficientFundsException("Transaction Denied: Must maintain Minimum Balance of $1000.00");
            }
            balanceInCents -= amount;
            addLog("Withdrawal: -$" + (amount / 100.0) + " (Withdrawn by you)");
        } finally {
            lock.unlock();
        }
    }

    public static boolean transfer(BankAccount src, BankAccount dest, long amt) throws Exception {
        BankAccount first = src.accountId.compareTo(dest.accountId) < 0 ? src : dest;
        BankAccount second = (first == src) ? dest : src;

        if (first.lock.tryLock(5, TimeUnit.SECONDS)) {
            try {
                if (second.lock.tryLock(5, TimeUnit.SECONDS)) {
                    try {
                        src.withdraw(amt);
                        dest.deposit(amt);

                        // Descriptive Logs for Transfer
                        src.addLog("Transfer Out: -$" + (amt / 100.0) + " to " + dest.getAccountHolder() + " ["
                                + dest.getAccountId() + "]");
                        dest.addLog("Transfer In: +$" + (amt / 100.0) + " from " + src.getAccountHolder() + " ["
                                + src.getAccountId() + "]");

                        return true;
                    } finally {
                        second.lock.unlock();
                    }
                }
            } finally {
                first.lock.unlock();
            }
        }
        return false;
    }

    private synchronized void addLog(String message) {
        transactionHistory.add("[" + dtf.format(LocalDateTime.now()) + "] " + message);
    }

    public List<String> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public double getBalance() {
        return balanceInCents / 100.0;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public String getAccountId() {
        return accountId;
    }
}