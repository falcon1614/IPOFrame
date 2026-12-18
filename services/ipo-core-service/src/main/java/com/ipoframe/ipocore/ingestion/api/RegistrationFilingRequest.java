package com.ipoframe.ipocore.ingestion.api;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record RegistrationFilingRequest(

    @NotBlank
    @Pattern(regexp = "\\d{10}-\\d{2}-\\d{6}")
    String externalRecordId,

    @NotBlank
    @Size(max = 500)
    String companyName,

    @NotBlank
    @Pattern(regexp = "\\d{10}")
    String cik,

    @NotBlank
    @Pattern(regexp = "S-1|S-1/A|F-1|F-1/A")
    String filingType,

    @NotNull
    @PastOrPresent
    LocalDate filingDate,

    @NotBlank
    @Size(max = 2048)
    String sourceUrl,

    @NotBlank
    @Pattern(regexp = "[a-f0-9]{64}")
    String rawContentHash

) {}
