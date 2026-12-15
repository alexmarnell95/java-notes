package spring.questions.answers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

/**
 * Q8: Proxies and BeanPostProcessor: how @Transactional works.
 *
 * A BeanPostProcessor sees EVERY bean as it's created, and may return a DIFFERENT object to be stored
 * in its place. This is the hook Spring itself uses: @Transactional, @Async, @Cacheable, @Retryable and
 * security annotations all work by returning a PROXY that wraps your bean (reflection Q9).
 *
 *   caller -> proxy (start transaction / timer) -> your bean -> proxy (commit / stop timer) -> caller
 *
 * SELF-INVOCATION: when a method inside the bean calls this.otherMethod(), `this` is the REAL object,
 * not the proxy, so the call skips the proxy entirely. A @Transactional (or @Timed) method called from
 * the same class gets no transaction (or no timing). It's a classic Spring bug.
 * Fixes: move the method into another bean, or inject the proxy and call through it.
 *
 * Remember:
 * - Spring's annotation "magic" = BeanPostProcessor + proxy. The annotation does nothing by itself.
 * - Proxies only see calls that come IN FROM OUTSIDE the bean. this.method() bypasses them.
 * - JDK proxies need an interface, so you must look the bean up by its interface. Spring uses CGLIB
 *   subclasses for classes, which have the same self-invocation limit.
 * - Declare BeanPostProcessor @Bean methods `static`, so they're created before the other beans.
 */
public final class Q8 {

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Timed {
    }

    interface ReportService {
        String monthly();

        String yearly();
    }

    @Service
    static class SlowReportService implements ReportService {
        @Timed
        @Override
        public String monthly() {
            sleep(50);
            return "monthly report";
        }

        @Timed
        @Override
        public String yearly() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 3; i++) {
                sb.append(monthly().charAt(0));   // this.monthly(): not through the proxy, so NOT timed
            }
            return "yearly report built from " + sb.length() + " monthly reports";
        }

        private static void sleep(long ms) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static final class TimingPostProcessor implements BeanPostProcessor {
        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) {
            boolean hasTimed = Arrays.stream(bean.getClass().getMethods()).anyMatch(m -> m.isAnnotationPresent(Timed.class));
            if (!hasTimed) {
                return bean;                                       // leave other beans alone
            }
            return Proxy.newProxyInstance(bean.getClass().getClassLoader(), bean.getClass().getInterfaces(),
                    (proxy, method, args) -> {
                        Method real = bean.getClass().getMethod(method.getName(), method.getParameterTypes());
                        long start = System.nanoTime();
                        try {
                            return method.invoke(bean, args);
                        } catch (InvocationTargetException e) {
                            throw e.getCause();
                        } finally {
                            if (real.isAnnotationPresent(Timed.class)) {
                                System.out.println("  [timed] " + beanName + "." + method.getName() + " took "
                                        + (System.nanoTime() - start) / 1_000_000 + " ms");
                            }
                        }
                    });
        }
    }

    @Configuration
    static class AppConfig {
        @Bean
        static TimingPostProcessor timingPostProcessor() {
            return new TimingPostProcessor();
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(AppConfig.class, SlowReportService.class)) {
            ReportService reports = context.getBean(ReportService.class);
            System.out.println("bean class: " + reports.getClass().getSimpleName() + " (a proxy, not SlowReportService)");
            System.out.println(reports.monthly());   // timed once, about 50 ms
            System.out.println(reports.yearly());    // only yearly is timed (about 150 ms): the 3 inner monthly calls aren't
        }
    }
}
