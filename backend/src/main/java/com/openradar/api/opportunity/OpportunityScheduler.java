package com.openradar.api.opportunity;
import org.springframework.scheduling.annotation.Scheduled;import org.springframework.stereotype.Component;
@Component public class OpportunityScheduler{private final OpportunityEngine engine;public OpportunityScheduler(OpportunityEngine e){engine=e;}
 @Scheduled(cron="${openradar.radar.scheduler-cron:0 0 8 * * ?}")public void analyze(){engine.regenerateToday();}}
