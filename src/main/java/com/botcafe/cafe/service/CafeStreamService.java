package com.botcafe.cafe.service;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class CafeStreamService {

    private static final Logger log = LoggerFactory.getLogger(CafeStreamService.class);

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final long timeoutMillis;

    public CafeStreamService(@Value("${cafe.sse.timeout-millis:1800000}") long timeoutMillis) {
        this.timeoutMillis = timeoutMillis;
    }

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(timeoutMillis);
        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> {
            emitters.remove(emitter);
            emitter.complete();
        });
        emitter.onError(ex -> emitters.remove(emitter));

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(Objects.requireNonNull(Map.of("timestamp", Instant.now().toString())),
                            Objects.requireNonNull(MediaType.APPLICATION_JSON)));
        } catch (IOException ex) {
            emitters.remove(emitter);
            emitter.completeWithError(ex);
        }
        return emitter;
    }

    public void broadcast(String eventName, Object payload) {
        String safeEventName = Objects.requireNonNull(eventName, "eventName must not be null");
        Object safePayload = Objects.requireNonNull(payload, "payload must not be null");
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name(safeEventName)
                        .data(safePayload, Objects.requireNonNull(MediaType.APPLICATION_JSON)));
            } catch (IOException | IllegalStateException ex) {
                log.debug("Removing disconnected SSE subscriber: {}", ex.getMessage());
                emitters.remove(emitter);
            }
        }
    }
}
