package com.geekyhacker.postgresqlwait;

import java.util.function.Supplier;

/**
 * Thread-local holder of the route used by the routing DataSource.
 */
public final class RouteContext {

    private static final ThreadLocal<Route> CURRENT = new ThreadLocal<>();

    private RouteContext() {
    }

    public static Route current() {
        Route route = CURRENT.get();
        return route == null ? Route.PRIMARY : route;
    }

    public static <T> T call(Route route, Supplier<T> action) {
        Route previous = CURRENT.get();
        CURRENT.set(route);
        try {
            return action.get();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }
}
