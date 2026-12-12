package com.codivora.education.interview.jvmtx;

import java.util.ArrayList;
import java.util.List;

public final class PropagationDemo {
  private PropagationDemo() {}

  static final class Db {
    private final List<String> committed = new ArrayList<>();
    private int liveConnections;
    private int peakConnections;

    List<String> committed() {
      return committed;
    }

    int peakConnections() {
      return peakConnections;
    }

    int borrowConnection() {
      liveConnections++;
      peakConnections = Math.max(peakConnections, liveConnections);
      return liveConnections;
    }

    void releaseConnection() {
      liveConnections--;
    }
  }

  static final class Tx {
    private final Db db;
    private final int connection;
    private final List<String> staged = new ArrayList<>();

    Tx(Db db) {
      this.db = db;
      this.connection = db.borrowConnection();
    }

    int connection() {
      return connection;
    }

    void write(String row) {
      staged.add(row);
    }

    void commit() {
      db.committed().addAll(staged);
      db.releaseConnection();
    }

    void rollback() {
      staged.clear();
      db.releaseConnection();
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== REQUIRES_NEW: audit commits on a SECOND connection, survives outer rollback ===");
    Db db = new Db();
    Tx outer = new Tx(db);
    outer.write("ORDER");
    Tx audit = new Tx(db);
    audit.write("AUDIT-LOG");
    audit.commit();
    outer.rollback();
    System.out.println(
        "  outer conn="
            + outer.connection()
            + " audit conn="
            + audit.connection()
            + " -> committed="
            + db.committed()
            + ", peak connections held="
            + db.peakConnections());

    System.out.println(
        "\n=== REQUIRED: inner joins the same connection -> shared fate on failure ===");
    Db shared = new Db();
    Tx joined = new Tx(shared);
    joined.write("ORDER");
    joined.write("ITEM");
    joined.rollback();
    System.out.println(
        "  single conn="
            + joined.connection()
            + " -> committed="
            + shared.committed()
            + ", peak connections held="
            + shared.peakConnections()
            + "   (one failing step rolls back everything)");
  }
}
