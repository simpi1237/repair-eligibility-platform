package com.example.repair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class ClientDataLoaderTest {

    @Test
    void shouldReadClientCsvRows() throws Exception {

        String filePath = System.getProperty("client.data.file");

        Assumptions.assumeTrue(
                filePath != null && !filePath.isBlank(),
                "Client data file path not provided"
        );

        ClientDataLoader loader = new ClientDataLoader();

        List<ClientDataLoader.ClientDataRow> rows =
                loader.readRows(Path.of(filePath));

        assertEquals(24606, rows.size());

        // First data row: CSV row number 2
        assertEquals(2, rows.get(0).rowNumber());

        // Last data row: CSV row number 24607
        assertEquals(24607, rows.get(rows.size() - 1).rowNumber());

        // Check that PLAN_NO is available
        assertFalse(
                rows.get(0).values().get("PLAN_NO").isBlank()
        );

        System.out.println("Total rows: " + rows.size());
        System.out.println("First CSV row number: " + rows.get(0).rowNumber());
        System.out.println("Last CSV row number: " +
                rows.get(rows.size() - 1).rowNumber());
        System.out.println("First plan number: " +
                rows.get(0).values().get("PLAN_NO"));
    }
}