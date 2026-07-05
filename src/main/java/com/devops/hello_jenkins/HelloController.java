package com.devops.hello_jenkins;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return "Hello Jenkins v2 ! Premier test";
    }

    @GetMapping("/status")
    public String status() {
        return "✅ Application déployée automatiquement par Jenkins sur la VM de production";
    }
}
