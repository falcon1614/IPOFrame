package com.ipoframe.ipocore.security.infrastructure.persistence.repository;

import com.ipoframe.ipocore.security.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SecurityRepository
        extends WriteRepository<SecurityEntity, UUID> {

    Optional<SecurityEntity> findByIsin(String isin);

    boolean existsByIsin(String isin);

    Page<SecurityEntity> findByCompany_Id(
        UUID companyId,
        Pageable pageable
    );

    Page<SecurityEntity> findBySecurityType(
        SecurityType securityType,
        Pageable pageable
    );

    Page<SecurityEntity>
        findByCompany_IdAndSecurityType(
            UUID companyId,
            SecurityType securityType,
            Pageable pageable
        );

    @EntityGraph(attributePaths = {
        "company", "currency"
    })
    @Query("""
        SELECT s
        FROM SecurityEntity s
        WHERE s.id = :id
        """)
    Optional<SecurityEntity> findDetailedById(
        @Param("id") UUID id
    );
}
