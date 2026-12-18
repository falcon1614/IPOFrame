package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CountryEntity;
import com.ipoframe.ipocore.shared.persistence.ReadOnlyRepository;

import java.util.List;
import java.util.Optional;

public interface CountryRepository
        extends ReadOnlyRepository<CountryEntity, String> {

    Optional<CountryEntity>
        findByCountryCodeAlpha3(String countryCodeAlpha3);

    List<CountryEntity>
        findAllByActiveTrueOrderByNameAsc();

    List<CountryEntity>
        findByRegionIgnoreCaseAndActiveTrueOrderByNameAsc(
            String region
        );

    List<CountryEntity>
        findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(
            String name
        );
}
