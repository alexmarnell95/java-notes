package spring.questions.answers;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Q4: Bean scopes: singleton and prototype.
 *
 * SINGLETON (the default): one instance per context, created at startup and shared. It must be
 * stateless, or thread-safe, because every caller and every thread uses the same object.
 * PROTOTYPE: a NEW instance every time one is requested.
 * (Web apps also have request and session scopes.)
 *
 * The trap: a singleton is created ONCE, so its dependencies are injected ONCE. A prototype injected
 * into a singleton's constructor is therefore created once and then shared for ever, just like a singleton.
 * Fix: inject ObjectProvider<ShoppingCart> and call getObject() each time you need a fresh one. (Or
 * use a scoped proxy, or a method annotated with @Lookup.)
 *
 * Remember:
 * - Default scope = singleton. Keep singletons stateless: no per-request data in their fields.
 * - Prototype-into-singleton gives you ONE instance. Use ObjectProvider to get a new one on demand.
 * - Spring doesn't manage a prototype after handing it out (Q5: no @PreDestroy).
 */
public final class Q4 {

    @Component
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    static class ShoppingCart {
        final List<String> items = new ArrayList<>();
    }

    @Service
    static class BrokenCheckout {
        private final ShoppingCart cart;                 // injected once, so shared by every checkout

        BrokenCheckout(ShoppingCart cart) {
            this.cart = cart;
        }

        List<String> checkout(String item) {
            cart.items.add(item);
            return cart.items;
        }
    }

    @Service
    static class FixedCheckout {
        private final ObjectProvider<ShoppingCart> carts;

        FixedCheckout(ObjectProvider<ShoppingCart> carts) {
            this.carts = carts;
        }

        List<String> checkout(String item) {
            ShoppingCart cart = carts.getObject();       // a new prototype each time
            cart.items.add(item);
            return cart.items;
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(ShoppingCart.class, BrokenCheckout.class, FixedCheckout.class)) {
            System.out.println("prototype: new each time? "
                    + (context.getBean(ShoppingCart.class) != context.getBean(ShoppingCart.class)));   // true

            BrokenCheckout broken = context.getBean(BrokenCheckout.class);
            System.out.println("broken, Alice: " + broken.checkout("book"));   // [book]
            System.out.println("broken, Bob:   " + broken.checkout("pen"));    // [book, pen]: Alice's cart!

            FixedCheckout fixed = context.getBean(FixedCheckout.class);
            System.out.println("fixed, Alice:  " + fixed.checkout("book"));    // [book]
            System.out.println("fixed, Bob:    " + fixed.checkout("pen"));     // [pen]
        }
    }
}
