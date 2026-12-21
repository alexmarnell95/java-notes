package features.exceptions.questions.attempts;

public class Q3 {
  static public int parseStringFromArray(String[] strings, int index) {
    int output = 0;
    try {
      output = Integer.parseInt(strings[index]);
      System.out.println("Output: " + output);
    } catch (ArrayIndexOutOfBoundsException e) {
      System.err.println("Element does not exist in string array" + e);
    } catch (NumberFormatException e) {
      System.err.println("String in array is not a number" + e);
    } catch (NullPointerException e) {
      System.err.println("Array was null" + e);
    }
    return output;
  }

  static void main() {
    String[] strings = {"ABC", "DEF", "123"};
    parseStringFromArray(strings, 2);
    parseStringFromArray(strings, 4);
    parseStringFromArray(null, 4);
  }


}
