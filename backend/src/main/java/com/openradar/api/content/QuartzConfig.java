package com.openradar.api.content;

import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {
    @Bean
    public JobDetail rssFetchJobDetail() {
        return JobBuilder.newJob(RssFetchJob.class)
                .withIdentity("rssFetchJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger rssFetchTrigger(JobDetail rssFetchJobDetail, @Value("${openradar.crawler.cron}") String cron) {
        return TriggerBuilder.newTrigger()
                .forJob(rssFetchJobDetail)
                .withIdentity("rssFetchTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule(cron))
                .build();
    }
}
