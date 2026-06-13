package com.openradar.api.radar.keyword;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.tag.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class KeywordStatService {
    private final FeedItemTagRepository tagRepository; private final KeywordStatRepository repository;
    public KeywordStatService(FeedItemTagRepository t,KeywordStatRepository r){tagRepository=t;repository=r;}
    @Transactional public List<KeywordStatResponse> analyze(int days){
        int safe=Math.min(Math.max(days,1),365); Instant since=Instant.now().minus(safe,ChronoUnit.DAYS);
        Map<Key,Agg> values=new HashMap<>();
        tagRepository.findByTagStatusAndDeleted(FeedItemTag.SUCCESS,0).stream().filter(t->recent(t.getItem(),since))
                .forEach(t->{t.getTopicTags().forEach(v->add(values,"TOPIC",v,t.getItem()));
                    t.getEntities().forEach(v->add(values,"ENTITY",v,t.getItem()));
                    t.getDomainTags().forEach(v->add(values,"DOMAIN",v,t.getItem()));});
        LocalDate date=LocalDate.now(); String period="DAYS_"+safe; repository.deleteByStatDateAndPeriodType(date,period);
        List<KeywordStat> stats=values.entrySet().stream().map(e->stat(e,date,period)).toList();
        return repository.saveAll(stats).stream().sorted(Comparator.comparing(KeywordStat::getHeatScore).reversed())
                .map(KeywordStatResponse::from).toList();
    }
    @Transactional(readOnly=true) public List<KeywordStatResponse> list(int days,int limit){
        String period="DAYS_"+Math.min(Math.max(days,1),365); int safe=Math.min(Math.max(limit,1),100);
        return repository.findByStatDateAndPeriodTypeOrderByHeatScoreDesc(LocalDate.now(),period).stream().limit(safe)
                .map(KeywordStatResponse::from).toList();
    }
    private boolean recent(FeedItem i,Instant since){Instant time=i.getPublishedAt()==null?i.getCreatedAt():i.getPublishedAt();return i.getDeleted()==0&&time.isAfter(since);}
    private void add(Map<Key,Agg> map,String type,String name,FeedItem item){map.computeIfAbsent(new Key(type,name),k->new Agg()).add(item);}
    private KeywordStat stat(Map.Entry<Key,Agg> e,LocalDate date,String period){KeywordStat s=new KeywordStat();s.setKeyword(e.getKey().name());
        s.setKeywordType(e.getKey().type());s.setStatDate(date);s.setPeriodType(period);s.setArticleCount(e.getValue().items.size());
        s.setSourceCount(e.getValue().sources.size());s.setHeatScore(BigDecimal.valueOf(s.getArticleCount()*10L+s.getSourceCount()*5L));return s;}
    private record Key(String type,String name){}
    private static class Agg{Set<Long> items=new HashSet<>();Set<Long> sources=new HashSet<>();void add(FeedItem i){items.add(i.getId());sources.add(i.getSource().getId());}}
}
