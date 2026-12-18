package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.DataSourceEntity;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.DataSourceType;
import com.ipoframe.ipocore.shared.persistence.ReadOnlyRepository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DataSourceRepository
        extends ReadOnlyRepository<DataSourceEntity, UUID> {

    Optional<DataSourceEntity>
        findBySourceCode(String sourceCode);

    List<DataSourceEntity>
        findBySourceTypeAndActiveTrueOrderBySourceNameAsc(
            DataSourceType sourceType
        );

    List<DataSourceEntity>
        findByCountry_CountryCodeAndActiveTrueOrderBySourceNameAsc(
            String countryCode
        );

    @EntityGraph(attributePaths = {"country"})
    List<DataSourceEntity>
        findAllByOfficialTrueAndActiveTrueOrderBySourceNameAsc();

    @Query("""
        SELECT s
        FROM DataSourceEntity s
        LEFT JOIN FETCH s.country
        WHERE s.country.countryCode = :countryCode
          AND s.official = true
          AND s.active = true
        ORDER BY s.sourceName ASC
        """)
    List<DataSourceEntity> findOfficialSourcesByCountry(
        @Param("countryCode") String countryCode
    );
}
