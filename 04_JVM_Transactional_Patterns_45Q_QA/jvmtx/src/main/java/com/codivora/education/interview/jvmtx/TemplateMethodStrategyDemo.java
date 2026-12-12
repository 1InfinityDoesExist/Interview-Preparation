package com.codivora.education.interview.jvmtx;

import java.util.List;

public final class TemplateMethodStrategyDemo {
  private TemplateMethodStrategyDemo() {}

  interface RowMapper<T> {
    T map(String[] row);
  }

  record User(int id, String name) {}

  static final class MiniJdbcTemplate {
    private final List<String[]> rows;

    MiniJdbcTemplate(List<String[]> rows) {
      this.rows = rows;
    }

    <T> List<T> query(RowMapper<T> mapper) {
      System.out.println("  [template] borrow connection + create statement");
      try {
        return rows.stream().map(mapper::map).toList();
      } finally {
        System.out.println("  [template] close statement + connection (even on exception)");
      }
    }
  }

  public static void main(String[] args) {
    System.out.println(
        "=== JdbcTemplate = Template Method (fixed skeleton) + Strategy (RowMapper) ===");
    MiniJdbcTemplate template =
        new MiniJdbcTemplate(List.of(new String[] {"1", "alice"}, new String[] {"2", "bob"}));
    List<User> users = template.query(row -> new User(Integer.parseInt(row[0]), row[1]));
    System.out.println("  RowMapper (the interchangeable Strategy) produced -> " + users);
  }
}
