package com.ipoframe.ipocore.reference.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ipoframe.ipocore.reference.domain.ReferenceStatus;

public record ReferenceStatusResponse(

    String database,

    @JsonProperty("database_user")
    String databaseUser,

    long countries,

    long currencies,

    long exchanges,

    @JsonProperty("data_sources")
    long dataSources

) {

    public static ReferenceStatusResponse from(
            ReferenceStatus status) {

        return new ReferenceStatusResponse(
            status.database(),
            status.databaseUser(),
            status.countries(),
            status.currencies(),
            status.exchanges(),
            status.dataSources()
        );
    }
}
