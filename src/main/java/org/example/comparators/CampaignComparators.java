package org.example.comparators;

import org.example.models.CampaignStats;

public class CampaignComparators {

    // CTR cao hơn được ưu tiên.
    public static int compareCtr(
            CampaignStats a,
            CampaignStats b
    ) {
        int result = Double.compare(a.getCtr(), b.getCtr());

        if (result != 0) {
            return result;
        }

        return b.getCampaignId().compareTo(a.getCampaignId());
    }

    // CPA thấp hơn được ưu tiên.
    public static int compareCpa(
            CampaignStats a,
            CampaignStats b
    ) {
        int result = Double.compare(
                b.getCpa(),
                a.getCpa()
        );

        if (result != 0) {
            return result;
        }

        return b.getCampaignId().compareTo(a.getCampaignId());
    }
}
