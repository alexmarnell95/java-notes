package features.exceptions.questions.attempts;

public class Q4 {
  static class Resource implements AutoCloseable {

    private final int id;

    Resource(int id) {
      System.out.println("Opening resource with ID: " + id);
      this.id = id;
    }

    @Override
    public void close() throws Exception {
      System.out.println("Closing resource with ID: " + id);
    }
  }

  static void main() {
    try (Resource r1 = new Resource(1); Resource r2 = new Resource(2)) {
      Resource r3 = new Resource(3);
      throw new Exception("Test Exception");

      /**
       * Resources are closed in reverse order, before the catch statement runs.
       */
    } catch (Exception e) {
      System.err.println(e);
    }
  }
}
