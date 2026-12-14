package features.reflection.questions.answers;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Arrays;

/**
 * Q9: Dynamic proxies.
 *
 * Proxy.newProxyInstance creates, at runtime, an object that implements the given interfaces. Every
 * call on it goes to an InvocationHandler, which can do something before and after, then pass the call
 * on to the real object. The original class is never changed.
 *
 * Frameworks: Spring wraps your bean in a proxy, and callers get the proxy instead of your object. For
 * @Transactional, the proxy starts a transaction, calls your method, then commits, or rolls back if it
 * throws. @Cacheable, @Async and security annotations all work the same way. This is AOP
 * (aspect-oriented programming).
 *
 * Limitation: JDK proxies only work through INTERFACES. For plain classes, Spring generates a subclass
 * instead (CGLIB / ByteBuddy). Either way, calls a bean makes to ITSELF (this.method()) don't go through
 * the proxy. That's the classic "why doesn't my @Transactional work?" problem.
 *
 * Remember:
 * - Proxy = runtime-generated stand-in + InvocationHandler.invoke(proxy, method, args).
 * - Unwrap InvocationTargetException so callers see the original exception.
 * - Calls to self-invoked methods skip the proxy, and with it any annotation-driven behaviour.
 */
public final class Q9 {

    interface PaymentService {
        String pay(String account, long amount);

        void refund(String account, long amount);
    }

    static final class RealPaymentService implements PaymentService {
        @Override
        public String pay(String account, long amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("amount must be positive");
            }
            return "paid " + amount + " from " + account;
        }

        @Override
        public void refund(String account, long amount) {
            // pretend to refund
        }
    }

    @SuppressWarnings("unchecked")
    static <T> T withLogging(T target, Class<T> iface) {
        InvocationHandler handler = (proxy, method, args) -> {
            long start = System.nanoTime();
            System.out.println("-> " + method.getName() + Arrays.toString(args));
            try {
                Object result = method.invoke(target, args);
                System.out.println("<- " + method.getName() + " returned " + result + " in " + (System.nanoTime() - start) / 1_000 + " us");
                return result;
            } catch (InvocationTargetException e) {
                System.out.println("<- " + method.getName() + " threw " + e.getCause());
                throw e.getCause();                     // rethrow the REAL exception
            }
        };
        return (T) Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[] {iface}, handler);
    }

    public static void main(String[] args) {
        PaymentService service = withLogging(new RealPaymentService(), PaymentService.class);
        service.pay("ACC-1", 500);
        service.refund("ACC-1", 100);
        try {
            service.pay("ACC-1", -1);
        } catch (IllegalArgumentException e) {
            System.out.println("caller sees: " + e.getMessage());
        }
        System.out.println("proxy class: " + service.getClass().getSimpleName());
    }
}
