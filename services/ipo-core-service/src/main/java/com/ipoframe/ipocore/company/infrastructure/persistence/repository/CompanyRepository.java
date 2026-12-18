package com.ipoframe.ipocore.company.infrastructure.persistence.repository;

import com.ipoframe.ipocore.company.infrastructure.persistence.entity.CompanyEntity;
import com.ipoframe.ipocore.shared.persistence.WriteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository
        extends WriteRepository<CompanyEntity, UUID> {

    @EntityGraph(attributePaths = {"country"})
    Page<CompanyEntity> findByActiveTrue(
        Pageable pageable
    );

    Slice<CompanyEntity>
        findByActiveTrueOrderByDisplayNameAscIdAsc(
            Pageable pageable
        );

    @EntityGraph(attributePaths = {"country"})
    Page<CompanyEntity>
        findByCountry_CountryCodeAndActiveTrue(
            String countryCode,
            Pageable pageable
        );

    Page<CompanyEntity>
        findByIndustryIgnoreCaseAndActiveTrue(
            String industry,
            Pageable pageable
        );

    Page<CompanyEntity>
        findBySectorIgnoreCaseAndActiveTrue(
            String sector,
            Pageable pageable
        );

    List<CompanyEntity>
        findByLegalNameIgnoreCaseAndCountry_CountryCode(
            String legalName,
            String countryCode
        );

    @Query("""
        SELECT c
        FROM CompanyEntity c
        LEFT JOIN FETCH c.country
        WHERE c.id = :id
        """)
    Optional<CompanyEntity> findDetailedById(
        @Param("id") UUID id
    );

    @EntityGraph(attributePaths = {"country"})
    @Query(
        value = """
            SELECT c
            FROM CompanyEntity c
            WHERE c.active = true
              AND (
                  LOWER(c.legalName) LIKE LOWER(:pattern)
                      ESCAPE '!'
                  OR LOWER(c.displayName) LIKE LOWER(:pattern)
                      ESCAPE '!'
                  OR EXISTS (
                      SELECT a.id
                      FROM CompanyAliasEntity a
                      WHERE a.company = c
                        AND LOWER(a.aliasName)
                            LIKE LOWER(:pattern) ESCAPE '!'
                  )
              )
            """,
        countQuery = """
            SELECT COUNT(c)
            FROM CompanyEntity c
            WHERE c.active = true
              AND (
                  LOWER(c.legalName) LIKE LOWER(:pattern)
                      ESCAPE '!'
                  OR LOWER(c.displayName) LIKE LOWER(:pattern)
                      ESCAPE '!'
                  OR EXISTS (
                      SELECT a.id
                      FROM CompanyAliasEntity a
                      WHERE a.company = c
                        AND LOWER(a.aliasName)
                            LIKE LOWER(:pattern) ESCAPE '!'
                  )
              )
            """
    )
    Page<CompanyEntity> searchActiveCompanies(
        @Param("pattern") String pattern,
        Pageable pageable
    );
}
