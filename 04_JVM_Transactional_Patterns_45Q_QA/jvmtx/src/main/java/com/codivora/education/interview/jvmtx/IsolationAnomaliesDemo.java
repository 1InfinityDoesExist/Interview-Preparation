package com.codivora.education.interview.jvmtx;

public final class IsolationAnomaliesDemo {
  private IsolationAnomaliesDemo() {}

  static final class Account {
    private int committedBalance;

    Account(int balance) {
      this.committedBalance = balance;
    }

    int read() {
      return committedBalance;
    }

    void commit(int balance) {
      this.committedBalance = balance;
    }
  }

  public static void main(String[] args) {
    System.out.println("=== READ_COMMITTED: a non-repeatable read ===");
    Account account = new Account(100);
    int firstRead = account.read();
    account.commit(150);
    int secondRead = account.read();
    System.out.println(
        "  tx1 first read="
            + firstRead
            + ", [tx2 commits 150], tx1 second read="
            + secondRead
            + "   (same row, two values within one transaction)");

    System.out.println("\n=== REPEATABLE_READ: a snapshot taken at transaction start ===");
    Account snapshotted = new Account(100);
    int snapshot = snapshotted.read();
    snapshotted.commit(150);
    System.out.println(
        "  tx1 snapshot="
            + snapshot
            + ", [tx2 commits 150], tx1 reads via snapshot="
            + snapshot
            + " and "
            + snapshot
            + "   (stable), actual committed now="
            + snapshotted.read());

    System.out.println("\n=== Isolation does NOT prevent a lost update ===");
    Account balance = new Account(100);
    int txA = balance.read();
    int txB = balance.read();
    balance.commit(txA + 50);
    balance.commit(txB + 50);
    System.out.println(
        "  both read 100, both +50, both write -> final="
            + balance.read()
            + " (expected 200): one update lost -> need @Version or SELECT ... FOR UPDATE");
  }
}
