package com.example.pgsearch;

import org.junit.jupiter.api.Test;

class PgSearchApplicationTest {

    @Test
    void applicationClassLoads() {
        // Phase 1 smoke test: ensure main class is loadable without Spring context.
        Class<?> klass = PgSearchApplication.class;
        assert klass.getName().endsWith("PgSearchApplication");
    }
}
