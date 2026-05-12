import java.util.*;
import java.util.concurrent.*;

public class BankingApp {
    private static final Map<String, BankAccount> accounts = new ConcurrentHashMap<>();
    private static final Scanner scanner = new Scanner(System.in);
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    public static void main(String[] args) {
        System.out.println("=== Global Multi-Threaded Banking Portal ===");

        while (true) {
            System.out.println("\n--- MAIN GATEWAY ---");
            System.out.println("1. Open New Account | 2. Secure Login | 3. Admin View | 4. Exit");
            System.out.print("Select Option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> login();
                    case 3 -> viewAllAccounts();
                    case 4 -> {
                        executor.shutdown();
                        System.out.println("Closing System...");
                        return;
                    }
                    default -> System.out.println("Invalid selection.");
                }
            } catch (Exception e) {
                System.out.println("Error: Please enter a valid choice.");
            }
        }
    }

    private static void createAccount() {
        System.out.print("\nFull Name: ");
        String name = scanner.nextLine();
        System.out.print("4-Digit PIN: ");
        String pin = scanner.nextLine();
        System.out.print("Initial Deposit (Min $1000): ");

        try {
            double initial = Double.parseDouble(scanner.nextLine());
            if ((initial * 100) < BankAccount.MIN_BALANCE_CENTS) {
                System.out.println("FAILED: Initial deposit too low.");
                return;
            }
            String id = "BNK-" + (accounts.size() + 101);
            accounts.put(id, new BankAccount(id, name, pin, initial));
            System.out.println("SUCCESS: Account ID is " + id);
        } catch (Exception e) {
            System.out.println("Invalid input.");
        }
    }

    private static void login() {
        System.out.print("Account ID: ");
        String id = scanner.nextLine();
        BankAccount acc = accounts.get(id);

        if (acc != null) {
            System.out.print("PIN: ");
            if (acc.validatePin(scanner.nextLine())) {
                userDashboard(acc);
            } else {
                System.out.println("Wrong PIN.");
            }
        } else {
            System.out.println("ID not found.");
        }
    }

    private static void userDashboard(BankAccount user) {
        while (true) {
            System.out.println("\n--- DASHBOARD: " + user.getAccountHolder().toUpperCase() + " ---");
            System.out.println("1. Balance | 2. Deposit | 3. Withdraw | 4. Transfer | 5. History | 6. Logout");
            System.out.print("Action: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                if (choice == 6)
                    break;

                switch (choice) {
                    case 1 -> System.out.println("Balance: $" + String.format("%.2f", user.getBalance()));
                    case 2 -> {
                        System.out.print("Deposit: ");
                        user.deposit((long) (Double.parseDouble(scanner.nextLine()) * 100));
                        System.out.println("Done.");
                    }
                    case 3 -> {
                        System.out.print("Withdrawal: ");
                        try {
                            user.withdraw((long) (Double.parseDouble(scanner.nextLine()) * 100));
                            System.out.println("Success.");
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                        }
                    }
                    case 4 -> performTransfer(user);
                    case 5 -> {
                        System.out.println("\n--- TRANSACTION HISTORY ---");
                        List<String> logs = user.getTransactionHistory();
                        if (logs.isEmpty())
                            System.out.println("No records.");
                        else
                            logs.forEach(System.out::println);
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input.");
            }
        }
    }

    private static void performTransfer(BankAccount src) {
        System.out.print("Target ID: ");
        String destId = scanner.nextLine();
        BankAccount dest = accounts.get(destId);

        if (dest == null || src == dest) {
            System.out.println("Invalid destination.");
            return;
        }

        System.out.print("Amount: ");
        long amount = (long) (Double.parseDouble(scanner.nextLine()) * 100);

        executor.execute(() -> {
            try {
                if (BankAccount.transfer(src, dest, amount)) {
                    System.out.println("\n[NOTIFY] Transfer to " + dest.getAccountHolder() + " completed.");
                }
            } catch (Exception e) {
                System.out.println("\n[NOTIFY] Transfer Error: " + e.getMessage());
            }
        });
    }

    private static void viewAllAccounts() {
        System.out.println("\n--- ADMIN REGISTRY ---");
        accounts.values().forEach(a -> System.out.printf("ID: %s | Owner: %s | Bal: $%.2f%n", a.getAccountId(),
                a.getAccountHolder(), a.getBalance()));
    }
}