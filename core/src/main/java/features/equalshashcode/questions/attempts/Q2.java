package features.equalshashcode.questions.attempts;

public class Q2 {
  // hashCode is used to generate a hash value for an object. If .equals() is overwritten then .hasCode() must be too,
  // as the internals of Hash based collections use the hashcode to find the correct object, and the call .equals() to verify it is the correct one.
  //
  // this is important as the hash will lead to the correct bucket, but two objects can share the same hash but not be .equal()
}
