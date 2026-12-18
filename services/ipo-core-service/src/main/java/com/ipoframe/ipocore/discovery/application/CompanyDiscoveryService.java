package com.ipoframe.ipocore.discovery.application;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.*;
import com.ipoframe.ipocore.company.infrastructure.persistence.repository.*;
import com.ipoframe.ipocore.shared.persistence.SearchPatterns;
import com.ipoframe.ipocore.shared.exception.ResourceNotFoundException;
import com.ipoframe.ipocore.shared.web.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class CompanyDiscoveryService {

    private final CompanyRepository companies;
    private final CompanyIdentifierRepository identifiers;
    private final CompanyAliasRepository aliases;

    public CompanyDiscoveryService(
        CompanyRepository companies,
        CompanyIdentifierRepository identifiers,
        CompanyAliasRepository aliases
    ) {
        this.companies = companies;
        this.identifiers = identifiers;
        this.aliases = aliases;
    }

    public PageResponse<Company> search(
        String query, int page, int size
    ) {
        var pageable = ApiParameters.page(
            page, size,
            Sort.by("displayName", "id")
        );

        var result = query == null || query.isBlank()
            ? companies.findByActiveTrue(pageable)
            : companies.searchActiveCompanies(
                SearchPatterns.contains(query),
                pageable
            );

        return PageResponse.from(
            result.map(DiscoveryMapper::company)
        );
    }

    public CompanyDetails details(UUID id) {

        var company = companies.findDetailedById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Company not found: " + id
                )
            );

        return new CompanyDetails(
            DiscoveryMapper.company(company),
            identifiers
                .findByCompany_IdOrderByIdentifierTypeAscIdentifierNamespaceAscIdentifierValueAsc(id)
                .stream()
                .map(DiscoveryMapper::identifier)
                .toList(),
            aliases
                .findByCompany_IdOrderByAliasNameAsc(id)
                .stream()
                .map(DiscoveryMapper::alias)
                .toList()
        );
    }
}
