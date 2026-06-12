package com.openradar.api.feed.summary;

import com.openradar.api.feed.summary.dto.AiSummaryRequest;
import com.openradar.api.feed.summary.dto.AiSummaryResult;

public interface AiSummaryClient {
    AiSummaryResult generateSummary(AiSummaryRequest request);
}
