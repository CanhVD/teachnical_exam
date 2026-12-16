package org.example.services;


import org.example.models.CampaignStats;

import java.util.*;

public class AggregationService {

    private final Map<String, CampaignStats> campaigns =
            new HashMap<>();

    public void aggregate(
            String campaignId,
            long impressions,
            long clicks,
            double spend,
            long conversions
    ) {

        CampaignStats stats = campaigns.computeIfAbsent(
                campaignId,
                CampaignStats::new
        );

        stats.add(
                impressions,
                clicks,
                spend,
                conversions
        );
    }

    public Collection<CampaignStats> getAllCampaigns() {
        return campaigns.values();
    }
}

