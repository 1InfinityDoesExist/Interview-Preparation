package com.codivora.education.interview.experiences;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class IndexUsageDemo {
  private IndexUsageDemo() {}

  record Row(int id, String email) {}

  static final class Table {
    private final List<Row> rows;
    private final TreeMap<String, Row> emailIndex = new TreeMap<>();
    private int seeks;
    private int scans;

    Table(List<Row> rows) {
      this.rows = rows;
      rows.forEach(row -> emailIndex.put(row.email(), row));
    }

    int seeks() {
      return seeks;
    }

    int scans() {
      return scans;
    }

    List<Row> whereEmailEquals(String email) {
      seeks++;
      Row row = emailIndex.get(email);
      return row == null ? List.of() : List.of(row);
    }

    List<Row> whereEmailStartsWith(String prefix) {
      seeks++;
      return emailIndex.subMap(prefix, prefix + Character.MAX_VALUE).values().stream().toList();
    }

    List<Row> whereUpperEmailEquals(String upper) {
      scans++;
      return rows.stream().filter(row -> row.email().toUpperCase().equals(upper)).toList();
    }

    List<Row> whereEmailEndsWith(String suffix) {
      scans++;
      return rows.stream().filter(row -> row.email().endsWith(suffix)).toList();
    }
  }

  public static void main(String[] args) {
    List<Row> rows =
        IntStream.rangeClosed(1, 6)
            .mapToObj(i -> new Row(i, "user" + i + "@mail.com"))
            .collect(Collectors.toList());
    Table table = new Table(rows);

    System.out.println(
        "=== An index is a sorted B-tree: used for equality and leftmost prefix ===");
    System.out.println(
        "  WHERE email = 'user3@mail.com' -> index seek, "
            + table.whereEmailEquals("user3@mail.com"));
    System.out.println(
        "  WHERE email LIKE 'user3%'       -> index range seek, "
            + table.whereEmailStartsWith("user3"));

    System.out.println("\n=== The optimizer SKIPS the index (full scan) for these ===");
    System.out.println(
        "  WHERE UPPER(email) = ...    -> full scan (function on the column), "
            + table.whereUpperEmailEquals("USER3@MAIL.COM").size()
            + " row(s)");
    System.out.println(
        "  WHERE email LIKE '%.com'    -> full scan (leading wildcard), "
            + table.whereEmailEndsWith(".com").size()
            + " row(s)");

    System.out.println(
        "\n  index seeks="
            + table.seeks()
            + " full scans="
            + table.scans()
            + "   (EXPLAIN tells you which fired; also: leftmost-prefix, low selectivity, implicit casts)");
  }
}
