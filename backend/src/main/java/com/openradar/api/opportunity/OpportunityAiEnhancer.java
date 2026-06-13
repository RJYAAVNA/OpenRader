package com.openradar.api.opportunity;
public interface OpportunityAiEnhancer{ Enhancement enhance(String domain,String evidence,String suggestion); record Enhancement(String title,String description,String suggestion){} }
