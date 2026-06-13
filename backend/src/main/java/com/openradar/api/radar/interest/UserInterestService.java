package com.openradar.api.radar.interest;

import com.openradar.api.feed.FeedItem;
import com.openradar.api.feed.tag.FeedItemTag;
import com.openradar.api.feed.tag.FeedItemTagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class UserInterestService {
    private static final long ANONYMOUS_USER = 0L;
    private final FeedItemTagRepository tagRepository;
    private final UserInterestProfileRepository repository;
    public UserInterestService(FeedItemTagRepository tagRepository, UserInterestProfileRepository repository) {
        this.tagRepository = tagRepository; this.repository = repository;
    }

    @Transactional
    public List<InterestResponse> analyze() {
        Instant since = Instant.now().minus(30, ChronoUnit.DAYS);
        Map<Key, Aggregate> values = new HashMap<>();
        tagRepository.findByTagStatusAndDeleted(FeedItemTag.SUCCESS, 0).stream()
                .filter(tag -> relevant(tag.getItem(), since))
                .forEach(tag -> add(tag, values));
        repository.deleteByUserId(ANONYMOUS_USER);
        BigDecimal total = values.values().stream().map(Aggregate::score).reduce(BigDecimal.ZERO, BigDecimal::add);
        Instant now = Instant.now();
        List<UserInterestProfile> saved = values.entrySet().stream().map(entry -> profile(entry, total, now)).toList();
        return repository.saveAll(saved).stream().sorted(Comparator.comparing(UserInterestProfile::getScore).reversed())
                .map(InterestResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<InterestResponse> list() {
        return repository.findByUserIdOrderByScoreDesc(ANONYMOUS_USER).stream().map(InterestResponse::from).toList();
    }

    private boolean relevant(FeedItem item, Instant since) {
        Instant time = item.getPublishedAt() == null ? item.getCreatedAt() : item.getPublishedAt();
        return item.getDeleted() == 0 && time.isAfter(since) && (item.getReadStatus() == 1 || item.getFavoriteStatus() == 1);
    }
    private void add(FeedItemTag tag, Map<Key, Aggregate> values) {
        FeedItem item = tag.getItem();
        BigDecimal score = BigDecimal.valueOf((item.getReadStatus() == 1 ? 1 : 0) + (item.getFavoriteStatus() == 1 ? 5 : 0));
        if (item.getCategory() != null) add(values, "CATEGORY", item.getCategory(), score);
        tag.getTopicTags().forEach(name -> add(values, "TOPIC", name, score));
        tag.getDomainTags().forEach(name -> add(values, "DOMAIN", name, score));
    }
    private void add(Map<Key, Aggregate> values, String type, String name, BigDecimal score) {
        values.compute(new Key(type, name), (key, current) -> current == null
                ? new Aggregate(score, 1) : new Aggregate(current.score().add(score), current.count() + 1));
    }
    private UserInterestProfile profile(Map.Entry<Key, Aggregate> entry, BigDecimal total, Instant now) {
        UserInterestProfile profile = new UserInterestProfile();
        profile.setUserId(ANONYMOUS_USER); profile.setInterestType(entry.getKey().type());
        profile.setInterestName(entry.getKey().name()); profile.setScore(entry.getValue().score());
        profile.setBehaviorCount(entry.getValue().count()); profile.setAnalyzedAt(now);
        profile.setPercentage(total.signum() == 0 ? BigDecimal.ZERO :
                entry.getValue().score().multiply(BigDecimal.valueOf(100)).divide(total, 4, RoundingMode.HALF_UP));
        return profile;
    }
    private record Key(String type, String name) {}
    private record Aggregate(BigDecimal score, int count) {}
}
