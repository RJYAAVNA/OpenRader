package com.openradar.api.content;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RssFetchJob implements Job {
    @Autowired
    private RssFetchService rssFetchService;

    @Override
    public void execute(JobExecutionContext context) {
        rssFetchService.fetchAllEnabled();
    }
}
