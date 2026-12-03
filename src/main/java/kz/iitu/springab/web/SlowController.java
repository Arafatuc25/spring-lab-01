package kz.iitu.springab.web;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("perf")
public class SlowController {

    @GetMapping("/api/slow")
    public String slow() throws InterruptedException {
        Thread.sleep(350);

        Thread thread = Thread.currentThread();
        return "delayMs=350, virtual=" + thread.isVirtual()
                + ", thread=" + thread.getName();
    }
}