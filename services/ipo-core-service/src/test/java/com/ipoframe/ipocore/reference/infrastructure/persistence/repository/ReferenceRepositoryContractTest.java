package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReferenceRepositoryContractTest {

    private static final List<Class<?>> REPOSITORIES =
        List.of(
            CountryRepository.class,
            CurrencyRepository.class,
            ExchangeRepository.class,
            DataSourceRepository.class
        );

    @Test
    void shouldNotExposeWriteMethods() {

        for (Class<?> repository : REPOSITORIES) {

            for (Method method : repository.getMethods()) {

                String name = method.getName();

                assertFalse(
                    name.startsWith("save")
                    || name.startsWith("delete")
                    || name.startsWith("flush"),
                    () -> repository.getSimpleName()
                        + " exposes unauthorized method: "
                        + name
                );
            }
        }
    }

    @Test
    void shouldExposeBasicReadMethods() {

        for (Class<?> repository : REPOSITORIES) {

            List<String> methods =
                java.util.Arrays.stream(repository.getMethods())
                    .map(Method::getName)
                    .toList();

            assertTrue(methods.contains("findById"));
            assertTrue(methods.contains("existsById"));
            assertTrue(methods.contains("count"));
        }
    }
}
