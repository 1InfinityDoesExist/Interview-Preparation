package com.codivora.education.interview.jvmtx;

import java.util.ArrayList;
import java.util.List;

public final class TransactionRollbackDemo {
  private TransactionRollbackDemo() {}

  interface TxBody {
    void run() throws Exception;
  }

  static final class TxTemplate {
    private final List<String> committed = new ArrayList<>();
    private final List<String> staged = new ArrayList<>();

    void write(String row) {
      staged.add(row);
    }

    List<String> committed() {
      return committed;
    }

    String execute(TxBody body) {
      staged.clear();
      try {
        body.run();
        committed.addAll(staged);
        return "COMMIT " + staged;
      } catch (RuntimeException unchecked) {
        staged.clear();
        return "ROLLBACK (unchecked: " + unchecked.getMessage() + ")";
      } catch (Exception checked) {
        committed.addAll(staged);
        return "COMMIT despite checked: " + checked.getMessage() + " " + staged;
      }
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== Spring's default rollback rule, modeled by a proxy that sees the exception ===");
    TxTemplate tx = new TxTemplate();

    System.out.println("  normal return           -> " + tx.execute(() -> tx.write("ORDER")));

    System.out.println(
        "  throw RuntimeException   -> "
            + tx.execute(
                () -> {
                  tx.write("ORDER");
                  throw new IllegalStateException("payment declined");
                }));

    System.out.println(
        "  throw checked Exception  -> "
            + tx.execute(
                () -> {
                  tx.write("ORDER");
                  throw new java.io.IOException("disk hiccup");
                }));

    System.out.println(
        "  swallowed inside method  -> "
            + tx.execute(
                () -> {
                  tx.write("ORDER");
                  try {
                    throw new IllegalStateException("handled internally");
                  } catch (RuntimeException ignored) {
                  }
                }));

    System.out.println(
        "  committed rows total     -> "
            + tx.committed()
            + "   (checked-commits and swallowed-commits both persist bad data)");
  }
}
