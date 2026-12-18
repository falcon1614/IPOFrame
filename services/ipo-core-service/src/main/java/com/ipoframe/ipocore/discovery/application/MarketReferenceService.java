package com.ipoframe.ipocore.discovery.application;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.*;
import com.ipoframe.ipocore.reference.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.shared.web.ApiParameters;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MarketReferenceService {

    private final EntityManager em;

    public MarketReferenceService(EntityManager em) {
        this.em = em;
    }

    public List<Country> countries() {
        return em.createQuery("""
            SELECT c FROM CountryEntity c
            WHERE c.active = true
            ORDER BY c.name
            """, CountryEntity.class)
            .getResultList()
            .stream()
            .map(DiscoveryMapper::country)
            .toList();
    }

    public List<Currency> currencies() {
        return em.createQuery("""
            SELECT c FROM CurrencyEntity c
            WHERE c.active = true
            ORDER BY c.currencyCode
            """, CurrencyEntity.class)
            .getResultList()
            .stream()
            .map(DiscoveryMapper::currency)
            .toList();
    }

    public List<Exchange> exchanges(String country) {

        String code = ApiParameters.country(country);

        return em.createQuery("""
            SELECT e FROM ExchangeEntity e
            JOIN FETCH e.country c
            LEFT JOIN FETCH e.defaultCurrency
            WHERE e.active = true
              AND (:country IS NULL
                   OR c.countryCode = :country)
            ORDER BY e.name
            """, ExchangeEntity.class)
            .setParameter("country", code)
            .getResultList()
            .stream()
            .map(DiscoveryMapper::exchange)
            .toList();
    }
}
