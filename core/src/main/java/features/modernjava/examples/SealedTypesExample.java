package features.modernjava.examples;

/**
 * Sealed interface + records + exhaustive switch: the compiler knows every case, so no default is needed.
 */
public final class SealedTypesExample {

    sealed interface Result permits Success, Failure {
    }

    record Success(String value) implements Result {
    }

    record Failure(String error) implements Result {
    }

    static String handle(Result result) {
        return switch (result) {                          // exhaustive: no default
            case Success s -> "ok: " + s.value();
            case Failure f -> "failed: " + f.error();
        };
    }

    public static void main(String[] args) {
        System.out.println(handle(new Success("saved")));
        System.out.println(handle(new Failure("disk full")));
    }
}
