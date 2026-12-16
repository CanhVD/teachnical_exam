package org.example.utils;


import org.apache.commons.csv.*;
import org.example.services.AggregationService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class CsvReader {

    public void read(
            Path input,
            AggregationService service
    ) throws IOException {

        try (
                Reader reader = Files.newBufferedReader(
                        input,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = CSVFormat.DEFAULT
                        .builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .get()
                        .parse(reader)
        ) {

            for (CSVRecord record : parser) {

                String campaignId = record.get("campaign_id");

                long impressions = Long.parseLong(record.get("impressions"));

                long clicks = Long.parseLong(record.get("clicks"));

                double spend = Double.parseDouble(record.get("spend"));

                long conversions = Long.parseLong(record.get("conversions"));

                service.aggregate(
                        campaignId,
                        impressions,
                        clicks,
                        spend,
                        conversions
                );
            }
        }
    }
}
