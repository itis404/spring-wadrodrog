package ru.itis.hungryfeed.service.feed;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.FeedException;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;
import ru.itis.hungryfeed.persistence.entity.LinkEntity;
import ru.itis.hungryfeed.persistence.entity.MessageEntity;
import ru.itis.hungryfeed.web.external.hackernews.HackerNewsService;
import ru.itis.hungryfeed.web.mapper.MessageMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedService {

    private final OkHttpClient httpClient;
    private final MessageMapper messageMapper;
    private final HackerNewsService hackerNewsService;

    public List<MessageEntity> update(LinkEntity link) throws FeedProcessingException {
        log.debug("Update link: {}", link.getUrl());

        SyndFeed feed = fetch(link.getUrl());
        log.debug("Parsed feed: {} ({})", feed.getTitle(), feed.getLink());

        link.setFetchedAt(LocalDateTime.now(ZoneOffset.UTC));
        link.setTitle(feed.getTitle());

        List<MessageEntity> messages = new ArrayList<>();
        List<SyndEntry> entries = feed.getEntries();
        for (SyndEntry entry : entries) {
            log.debug("Parsing entry: {} ({})", entry.getTitle(), entry.getLink());
            MessageEntity message = messageMapper.convert(entry, link);

            hackerNewsService.fetchAttributes(message);

            messages.add(message);
        }

        log.debug("Finished parsing feed, total messages: {}", messages.size());

        return messages;
    }

    public SyndFeed fetch(String url) throws FeedProcessingException {
        log.debug("Fetch URL: {}", url);

        Request req = new Request.Builder()
                .url(url)
                .get()
                .build();

        Call call = httpClient.newCall(req);

        try (Response resp = call.execute()) {
            if (!resp.isSuccessful()) {
                String msg = "Unsuccessful response: " + resp.code();
                log.debug(msg);
                throw new FeedProcessingException(msg);
            }

            String contentType = resp.headers().get("Content-Type");
            if (contentType != null && !contentType.contains("+xml") && !contentType.contains("/xml")) {
                String msg = "Content type is not supported: " + contentType;
                log.debug(msg);
                throw new FeedProcessingException(msg);
            }

            ResponseBody body = resp.body();

            try (InputStream in = body.byteStream(); XmlReader xr = new XmlReader(in)) {
                return new SyndFeedInput().build(xr);
            } catch (FeedException | IOException e) {
                String msg = "Error while parsing feed: " + e.getMessage();
                log.debug(msg);
                throw new FeedProcessingException(msg);
            }

        } catch (IOException e) {
            String msg = "Error while executing request: " + e.getMessage();
            log.debug(msg);
            throw new FeedProcessingException(msg);
        }
    }
}
