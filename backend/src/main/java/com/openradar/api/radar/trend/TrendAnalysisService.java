package com.openradar.api.radar.trend;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.tag.*;
import com.openradar.api.radar.keyword.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class TrendAnalysisService {
    private final FeedItemTagRepository tagRepository; private final KeywordStatRepository repository;
    public TrendAnalysisService(FeedItemTagRepository t,KeywordStatRepository r){tagRepository=t;repository=r;}
    @Transactional public List<KeywordStatResponse> analyze(int days){
        int safe=Math.min(Math.max(days,1),90); Instant now=Instant.now(), currentStart=now.minus(safe,ChronoUnit.DAYS), previousStart=now.minus(safe*2L,ChronoUnit.DAYS);
        Map<Key,Agg> current=new HashMap<>(),previous=new HashMap<>();
        tagRepository.findByTagStatusAndDeleted(FeedItemTag.SUCCESS,0).forEach(t->{Instant time=time(t.getItem());
            if(time.isAfter(currentStart)) addAll(current,t); else if(time.isAfter(previousStart)) addAll(previous,t);});
        LocalDate date=LocalDate.now();String period="TREND_DAYS_"+safe;repository.deleteByStatDateAndPeriodType(date,period);
        List<KeywordStat> values=current.entrySet().stream().filter(e->e.getValue().items.size()>=2)
                .map(e->stat(e,previous.get(e.getKey()),date,period)).toList();
        return repository.saveAll(values).stream().sorted(Comparator.comparing(KeywordStat::getGrowthRate).reversed()
                .thenComparing(KeywordStat::getHeatScore,Comparator.reverseOrder())).map(KeywordStatResponse::from).toList();
    }
    @Transactional(readOnly=true) public List<KeywordStatResponse> list(int days,int limit){
        String period="TREND_DAYS_"+Math.min(Math.max(days,1),90);
        return repository.findByStatDateAndPeriodTypeOrderByHeatScoreDesc(LocalDate.now(),period).stream()
                .sorted(Comparator.comparing(KeywordStat::getGrowthRate,Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(Math.min(Math.max(limit,1),100)).map(KeywordStatResponse::from).toList();
    }
    private void addAll(Map<Key,Agg> map,FeedItemTag t){FeedItem i=t.getItem();if(i.getCategory()!=null)add(map,"CATEGORY",i.getCategory(),i);
        t.getTopicTags().forEach(v->add(map,"TOPIC",v,i));t.getDomainTags().forEach(v->add(map,"DOMAIN",v,i));}
    private void add(Map<Key,Agg> map,String type,String name,FeedItem i){map.computeIfAbsent(new Key(type,name),k->new Agg()).add(i);}
    private KeywordStat stat(Map.Entry<Key,Agg> e,Agg prior,LocalDate date,String period){int current=e.getValue().items.size(),previous=prior==null?0:prior.items.size();
        KeywordStat s=new KeywordStat();s.setKeyword(e.getKey().name);s.setKeywordType(e.getKey().type);s.setStatDate(date);s.setPeriodType(period);
        s.setArticleCount(current);s.setSourceCount(e.getValue().sources.size());s.setHeatScore(BigDecimal.valueOf(current*10L+s.getSourceCount()*5L));
        s.setGrowthRate(previous==0?BigDecimal.valueOf(100):BigDecimal.valueOf((current-previous)*100L).divide(BigDecimal.valueOf(previous),4,RoundingMode.HALF_UP));return s;}
    private Instant time(FeedItem i){return i.getPublishedAt()==null?i.getCreatedAt():i.getPublishedAt();}
    private record Key(String type,String name){}
    private static class Agg{Set<Long>items=new HashSet<>();Set<Long>sources=new HashSet<>();void add(FeedItem i){items.add(i.getId());sources.add(i.getSource().getId());}}
}
