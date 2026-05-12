import java.time.Instant;

public class Transaction {
    public enum Type {
        DEPOSIT, WITHDRAW, TRANSFER
    }

    public final Type type;
    public final BankAccount source;
    public final BankAccount target;
    public final long amountInCents;
    public final Instant timestamp;
    public String failureReason; // New: track why it failed

    public Transaction(Type type, BankAccount source, BankAccount target, long amountInCents) {
        this.type = type;
        this.source = source;
        this.target = target;
        this.amountInCents = amountInCents;
        this.timestamp = Instant.now();
    }
}