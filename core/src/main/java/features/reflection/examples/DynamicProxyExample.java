package features.reflection.examples;

import java.lang.reflect.Proxy;

/**
 * Dynamic proxy: a runtime-generated object that implements an interface and intercepts every call.
 */
public final class DynamicProxyExample {

    interface Greeter {
        String greet(String name);
    }

    public static void main(String[] args) {
        Greeter real = name -> "Hello, " + name;

        Greeter proxy = (Greeter) Proxy.newProxyInstance(
                Greeter.class.getClassLoader(),
                new Class<?>[] {Greeter.class},
                (p, method, methodArgs) -> {
                    System.out.println("before " + method.getName());
                    Object result = method.invoke(real, methodArgs);     // call the real object
                    System.out.println("after " + method.getName());
                    return result;
                });

        System.out.println(proxy.greet("proxy"));
    }
}
