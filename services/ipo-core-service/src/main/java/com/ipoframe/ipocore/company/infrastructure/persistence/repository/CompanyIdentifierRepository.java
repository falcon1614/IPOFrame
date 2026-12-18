package com.ipoframe.ipocore.company.infrastructure.persistence.repository;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyIdentifierEntity;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyIdentifierRepository
        extends WriteRepository<CompanyIdentifierEntity, UUID> {

    Optional<CompanyIdentifierEntity>
        findByIdentifierTypeAndIdentifierNamespaceAndIdentifierValue(
            String identifierType,
            String identifierNamespace,
            String identifierValue
        );

    boolean
        existsByIdentifierTypeAndIdentifierNamespaceAndIdentifierValue(
            String identifierType,
            String identifierNamespace,
            String identifierValue
        );

    List<CompanyIdentifierEntity>
        findByCompany_IdOrderByIdentifierTypeAscIdentifierNamespaceAscIdentifierValueAsc(
            UUID companyId
        );

    @Query("""
        SELECT c
        FROM CompanyIdentifierEntity i
        JOIN i.company c
        LEFT JOIN FETCH c.country
        WHERE i.identifierType = :type
          AND i.identifierNamespace = :namespace
          AND i.identifierValue = :value
        """)
    Optional<CompanyEntity> resolveCompany(
        @Param("type") String identifierType,
        @Param("namespace") String identifierNamespace,
        @Param("value") String identifierValue
    );
}
