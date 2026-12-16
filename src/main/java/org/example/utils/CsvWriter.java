package org.example.utils;

import org.example.models.CampaignStats;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class CsvWriter {

    private static final String HEADER =
            "campaign_id,total_impressions,total_clicks," +
                    "total_spend,total_conversions,CTR,CPA";

    public void write(
            Collection<CampaignStats> campaigns,
            Path output
    ) throws IOException {

        try (
                BufferedWriter writer = Files.newBufferedWriter(
                        output,
                        StandardCharsets.UTF_8
                )
        ) {

            writer.write(HEADER);
            writer.newLine();

            for (CampaignStats campaign : campaigns) {

                String cpa = campaign.getCpa() == null
                        ? ""
                        : String.format(
                        Locale.US,
                        "%.2f",
                        campaign.getCpa()
                );

                String line = String.format(
                        Locale.US,
                        "%s,%d,%d,%.2f,%d,%.4f,%s",
                        campaign.getCampaignId(),
                        campaign.getTotalImpressions(),
                        campaign.getTotalClicks(),
                        campaign.getTotalSpend(),
                        campaign.getTotalConversions(),
                        campaign.getCtr(),
                        cpa
                );

                writer.write(line);
                writer.newLine();
            }
        }
    }
}