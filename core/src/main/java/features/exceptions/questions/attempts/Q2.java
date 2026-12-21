package features.exceptions.questions.attempts;

public class Q2 {
  static public int parseOrDefault(String text, int defaultValue) {
    int output =0;
    try {
      output = Integer.parseInt(text);
    } catch (NumberFormatException e) {
      System.out.println("String " + text + " was invalid format - using default value of " + defaultValue);
      output = defaultValue;
    } finally {
      System.out.println("Parse value: " + output);
    }
    return output;
  }

  static void main() {
    String number = "123";
    int output1 = parseOrDefault(number, 0);

    String notNumber = "a12";
    int output2 = parseOrDefault(notNumber, 0);

    System.out.println("Output 1: " + output1 + " Output2: " + output2);
  }
}
