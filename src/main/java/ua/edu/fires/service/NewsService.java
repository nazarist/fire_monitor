package ua.edu.fires.service;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import ua.edu.fires.dto.NewsItem;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class NewsService {

    private static final List<String[]> FEEDS = List.of(
            new String[]{"https://www.ukrinform.ua/rss/block-emergencies", "Укрінформ"},
            new String[]{"https://suspilne.media/rss/all.rss", "Суспільне"},
            new String[]{"https://www.unian.ua/rss/emergencies.xml", "УНІАН"}
    );

    private static final String[] FIRE_KEYWORDS = {
            "пожеж", "займан", "вогонь", "загорян", "горить", "пожар", "fire"
    };

    public List<NewsItem> getFireNews(int limit) {
        List<NewsItem> allNews = new ArrayList<>();

        for (String[] feed : FEEDS) {
            try {
                allNews.addAll(fetchFeed(feed[0], feed[1]));
            } catch (Exception e) {
                log.warn("Failed to fetch feed {}: {}", feed[0], e.getMessage());
            }
        }

        return allNews.stream()
                .filter(this::isFireRelated)
                .sorted(Comparator.comparing(NewsItem::getPublishedAt).reversed())
                .limit(limit)
                .toList();
    }

    private List<NewsItem> fetchFeed(String feedUrl, String sourceName) throws Exception {
        List<NewsItem> items = new ArrayList<>();
        SyndFeedInput input = new SyndFeedInput();
        SyndFeed feed = input.build(new XmlReader(new URL(feedUrl)));

        for (SyndEntry entry : feed.getEntries()) {
            NewsItem item = new NewsItem();
            item.setTitle(entry.getTitle());
            item.setLink(entry.getLink());
            item.setSource(sourceName);

            if (entry.getDescription() != null) {
                String desc = entry.getDescription().getValue()
                        .replaceAll("<[^>]*>", "")
                        .trim();
                item.setDescription(desc.length() > 300 ? desc.substring(0, 300) + "..." : desc);
            }

            Date published = entry.getPublishedDate() != null ? entry.getPublishedDate() : entry.getUpdatedDate();
            if (published != null) {
                item.setPublishedAt(published.toInstant().atZone(ZoneId.of("Europe/Kyiv")).toLocalDateTime());
            } else {
                item.setPublishedAt(LocalDateTime.now());
            }

            items.add(item);
        }
        return items;
    }

    private boolean isFireRelated(NewsItem item) {
        String text = ((item.getTitle() != null ? item.getTitle() : "") + " " +
                (item.getDescription() != null ? item.getDescription() : "")).toLowerCase();
        for (String keyword : FIRE_KEYWORDS) {
            if (text.contains(keyword)) return true;
        }
        return false;
    }
}
