package com.ipoframe.ipocore.reference.domain;

public record ReferenceStatus(
    String database,
    String databaseUser,
    long countries,
    long currencies,
    long exchanges,
    long dataSources
) {
}
