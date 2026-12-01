package kz.iitu.reactivedemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
public class SlowReactiveController {
    @GetMapping("/slow")
    public Mono<Map<String, Object>> slow() {
        return Mono.delay(Duration.ofMillis(300))
                .map(tick -> Map.<String, Object>of("ok", true, "thread", Thread.currentThread().getName()));
    }

    @GetMapping("/blocking")
    public Mono<Map<String, Object>> blocking() throws InterruptedException {
        Thread.sleep(300);
        return Mono.just(Map.<String, Object>of("ok", true, "thread", Thread.currentThread().getName()));
    }

    @GetMapping("/blocking-fixed")
    public Mono<Map<String, Object>> blockingFixed() {
        return Mono.fromCallable(() -> {
                    Thread.sleep(300);
                    return Map.<String, Object>of("ok", true, "thread", Thread.currentThread().getName());
                })
                .subscribeOn(Schedulers.boundedElastic());
    }
}
