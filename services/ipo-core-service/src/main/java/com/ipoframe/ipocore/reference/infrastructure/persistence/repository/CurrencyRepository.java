package com.ipoframe.ipocore.reference.infrastructure.persistence.repository;

import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.CurrencyEntity;
import com.ipoframe.ipocore.shared.persistence.ReadOnlyRepository;

import java.util.List;

public interface CurrencyRepository
        extends ReadOnlyRepository<CurrencyEntity, String> {

    List<CurrencyEntity>
        findAllByActiveTrueOrderByCurrencyCodeAsc();

    List<CurrencyEntity>
        findByMinorUnitsAndActiveTrueOrderByCurrencyCodeAsc(
            Short minorUnits
        );

    List<CurrencyEntity>
        findByNameContainingIgnoreCaseAndActiveTrueOrderByNameAsc(
            String name
        );
}
