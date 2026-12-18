package com.ipoframe.ipocore.shared.persistence;

import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@NoRepositoryBean
public interface WriteRepository<T, ID>
        extends ReadOnlyRepository<T, ID> {

    @Transactional
    <S extends T> S save(S entity);

    @Transactional
    <S extends T> List<S> saveAll(
        Iterable<S> entities
    );
}
