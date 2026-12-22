package features.reflection.examples;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dynamic proxy: a runtime-generated object that implements an interface and intercepts every call. You add
 * behaviour (logging, timing, transactions, retries) around a real object without changing its class. Spring's
 * @Transactional works this way: the proxy starts a transaction, calls your method, then commits or rolls back.
 *
 * JDK proxies only work for INTERFACES. Frameworks proxy classes by generating a subclass instead, which can't
 * override final classes or methods. Either way, a method calling another on `this` skips the proxy.
 */
public final class DynamicProxyExample {

    interface Shop {
        String buy(String item);

        int stock();
    }

    static final class RealShop implements Shop {
        @Override
        public String buy(String item) {
            if (item.isEmpty()) {
                throw new IllegalArgumentException("buy what?");
            }
            return "bought " + item;
        }

        @Override
        public int stock() {
            return 3;
        }
    }

    /** Works for any interface: counts the calls to each method. */
    static <T> T counted(T target, Class<T> type, Map<String, Integer> counts) {
        Object proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (_, method, arguments) -> {                              // arguments is null if there are none
                    counts.merge(method.getName(), 1, Integer::sum);     // before
                    try {
                        return method.invoke(target, arguments);         // call the real object
                    } catch (InvocationTargetException e) {
                        counts.merge("failures", 1, Integer::sum);
                        throw e.getCause();                              // unwrap, so callers see the real exception
                    }
                });
        return type.cast(proxy);
    }

    public static void main(String[] args) {
        Map<String, Integer> counts = new TreeMap<>();
        Shop shop = counted(new RealShop(), Shop.class, counts);
        System.out.println(shop.buy("tea"));                             // bought tea
        System.out.println(shop.stock());                                // 3
        try {
            shop.buy("");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());                          // buy what?
        }
        System.out.println(counts);                                      // {buy=2, failures=1, stock=1}
        System.out.println(shop instanceof RealShop);                    // false: it's a different class...
        System.out.println(shop.getClass().getSimpleName().startsWith("$Proxy")); // true: ...made while running
    }
}
