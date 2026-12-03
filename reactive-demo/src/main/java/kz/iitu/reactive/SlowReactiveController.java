package kz.iitu.reactive;

import java.time.Duration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
public class SlowReactiveController {
    private static final Duration DELAY = Duration.ofMillis(350);

    record Result(String mode, long delayMs, String thread) {}

    @GetMapping("/slow")
    public Mono<Result> slow() {
        return Mono.delay(DELAY).map(tick -> result("mono-delay"));
    }

    @GetMapping("/blocking")
    public Mono<Result> blocking(@RequestParam(name = "offload", defaultValue = "false") boolean offload) {
        Mono<Result> response = Mono.fromCallable(() -> {
            Thread.sleep(DELAY.toMillis());
            return result(offload ? "bounded-elastic" : "event-loop");
        });
        return offload ? response.subscribeOn(Schedulers.boundedElastic()) : response;
    }

    private Result result(String mode) {
        return new Result(mode, DELAY.toMillis(), Thread.currentThread().getName());
    }
}
