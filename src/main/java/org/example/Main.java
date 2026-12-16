package org.example;

import org.example.comparators.CampaignComparators;
import org.example.models.CampaignStats;
import org.example.services.AggregationService;
import org.example.utils.CsvReader;
import org.example.utils.CsvWriter;

import java.nio.file.*;
import java.util.*;

public class Main {

    public static void main(String[] args) {

        try {
            Map<String, String> options = parseArgs(args);

            Path input = Paths.get(options.get("input"));
            Path output = Paths.get(options.get("output"));

            if (!Files.isRegularFile(input)) {
                throw new IllegalArgumentException(
                        "Input file does not exist: " + input
                );
            }

            Files.createDirectories(output);

            long start = System.currentTimeMillis();

            // Step 1: Aggregate data
            AggregationService service = new AggregationService();

            CsvReader csvReader = new CsvReader();

            csvReader.read(input, service);

            Collection<CampaignStats> campaigns = service.getAllCampaigns();

            System.out.println("Total campaigns: " + campaigns.size());

            // Step 2: Find Top 10 CTR
            List<CampaignStats> topCtr = findTopCtr(campaigns);

            // Step 3: Find Top 10 CPA
            List<CampaignStats> topCpa = findTopCpa(campaigns);

            // Step 4: Write output
            CsvWriter writer = new CsvWriter();

            writer.write(topCtr, output.resolve("top10_ctr.csv"));

            writer.write(topCpa, output.resolve("top10_cpa.csv"));

            long elapsed = System.currentTimeMillis() - start;

            System.out.println("Processing completed!");
            System.out.println("CTR results: " + topCtr.size());
            System.out.println("CPA results: " + topCpa.size());
            System.out.println("Elapsed time: " + elapsed + " ms");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static List<CampaignStats> findTopCtr(
            Collection<CampaignStats> campaigns
    ) {

        PriorityQueue<CampaignStats> heap =
                new PriorityQueue<>(
                        CampaignComparators::compareCtr
                );

        for (CampaignStats campaign : campaigns) {

            if (heap.size() < 10) {
                heap.offer(campaign);
            } else if (
                    CampaignComparators.compareCtr(
                            campaign,
                            heap.peek()
                    ) > 0
            ) {
                heap.poll();
                heap.offer(campaign);
            }
        }

        List<CampaignStats> result = new ArrayList<>();

        while (!heap.isEmpty()) {
            result.add(heap.poll());
        }

        result.sort(
                Comparator.comparingDouble(
                        CampaignStats::getCtr
                ).reversed().thenComparing(
                        CampaignStats::getCampaignId
                )
        );

        return result;
    }

    private static List<CampaignStats> findTopCpa(
            Collection<CampaignStats> campaigns
    ) {

        PriorityQueue<CampaignStats> heap =
                new PriorityQueue<>(
                        CampaignComparators::compareCpa
                );

        for (CampaignStats campaign : campaigns) {

            if (campaign.getTotalConversions() == 0) {
                continue;
            }

            if (heap.size() < 10) {
                heap.offer(campaign);
            } else if (
                    CampaignComparators.compareCpa(
                            campaign,
                            heap.peek()
                    ) > 0
            ) {
                heap.poll();
                heap.offer(campaign);
            }
        }

        List<CampaignStats> result = new ArrayList<>();

        while (!heap.isEmpty()) {
            result.add(heap.poll());
        }

        result.sort(
                Comparator.comparingDouble(
                        CampaignStats::getCpa
                ).thenComparing(
                        CampaignStats::getCampaignId
                )
        );

        return result;
    }

    private static Map<String, String> parseArgs(
            String[] args
    ) {

        Map<String, String> options = new HashMap<>();

        for (int i = 0; i < args.length; i += 2) {

            if (i + 1 >= args.length) {
                throw new IllegalArgumentException(
                        "Missing value for " + args[i]
                );
            }

            options.put(args[i], args[i + 1]);
        }

        if (!options.containsKey("--input")
                || !options.containsKey("--output")) {
            throw new IllegalArgumentException(
                    "Usage: java -jar target/aggregator.jar " +
                            "--input ad_data.csv --output results"
            );
        }

        return Map.of(
                "input", options.get("--input"),
                "output", options.get("--output")
        );
    }
}
