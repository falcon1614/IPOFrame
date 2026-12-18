package com.ipoframe.ipocore.company.infrastructure.persistence.repository;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyAliasEntity;
import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyAliasType;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface CompanyAliasRepository
        extends WriteRepository<CompanyAliasEntity, UUID> {

    List<CompanyAliasEntity>
        findByCompany_IdOrderByAliasNameAsc(
            UUID companyId
        );

    List<CompanyAliasEntity>
        findByCompany_IdAndAliasTypeOrderByAliasNameAsc(
            UUID companyId,
            CompanyAliasType aliasType
        );

    @EntityGraph(attributePaths = {"company"})
    Page<CompanyAliasEntity>
        findByAliasNameIgnoreCase(
            String aliasName,
            Pageable pageable
        );

    @Query("""
        SELECT a
        FROM CompanyAliasEntity a
        WHERE a.company.id = :companyId
          AND (
              a.validFrom IS NULL
              OR a.validFrom <= :asOf
          )
          AND (
              a.validTo IS NULL
              OR a.validTo >= :asOf
          )
        ORDER BY a.aliasName ASC, a.id ASC
        """)
    List<CompanyAliasEntity> findValidAliases(
        @Param("companyId") UUID companyId,
        @Param("asOf") LocalDate asOf
    );
}
