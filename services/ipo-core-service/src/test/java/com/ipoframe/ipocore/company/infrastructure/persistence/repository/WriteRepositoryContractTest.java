package com.ipoframe.ipocore.company.infrastructure.persistence.repository;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WriteRepositoryContractTest {

    private static final List<Class<?>> REPOSITORIES =
        List.of(
            CompanyRepository.class,
            CompanyIdentifierRepository.class,
            CompanyAliasRepository.class
        );

    @Test
    void shouldExposeReadAndWriteMethods() {

        for (Class<?> repository : REPOSITORIES) {

            List<String> methods =
                Arrays.stream(repository.getMethods())
                    .map(Method::getName)
                    .toList();

            assertTrue(methods.contains("findById"));
            assertTrue(methods.contains("count"));
            assertTrue(methods.contains("save"));
            assertTrue(methods.contains("saveAll"));
        }
    }

    @Test
    void shouldNotExposeDeleteMethods() {

        for (Class<?> repository : REPOSITORIES) {

            assertFalse(
                Arrays.stream(repository.getMethods())
                    .anyMatch(
                        method -> method.getName()
                            .startsWith("delete")
                    )
            );
        }
    }
}
