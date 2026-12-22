package features.generics.questions.attempts;


import java.util.HashMap;
import java.util.Map;

public class Q12 {
  // TODO: Finish - need more practice

  static class Employee implements Comparable<Employee> {
    String name;
    long salary;

    Employee(String name, long salary) {
      this.name = name;
      this.salary = salary;
    }

    @Override
    public int compareTo(Employee o) {
      return Long.compare(o.salary, this.salary);
    }
  }

  static class Manager extends Employee {
    Map<String, Employee> reportees = new HashMap<>();

    Manager(String name, long salary) {
      super(name, salary);
    }

    public void addReportee(Employee employee) {
      reportees.put(employee.name, employee);
    }
  }

  static <K, V extends Comparable<? super V>> K keyWithMaxValue(Map<K, ? extends V> map) {
    return null;
  }

  static void main() {
    Employee alex = new Employee("Alex", 10000);
    Employee el = new Employee("El", 11000);

    System.out.println(alex.compareTo(el));
  }
}
