package com.jsearch.search.controller;

import com.jsearch.search.service.RedisService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/redis")
public class RedisController {

    private final RedisService redisService;

    public RedisController(
            RedisService redisService
    ) {
        this.redisService = redisService;
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {

        boolean available =
                redisService.isAvailable();

        if (available) {

            return ResponseEntity.ok(
                    Map.of(
                            "status", "UP",
                            "redis", "connected"
                    )
            );
        }

        return ResponseEntity
                .status(503)
                .body(
                        Map.of(
                                "status", "DOWN",
                                "redis", "unavailable"
                        )
                );
    }

    @PostMapping("/test")
    public ResponseEntity<?> test() {

        String key =
                "jsearch:redis:test";

        String value =
                "Redis connection is working";

        redisService.setTestValue(
                key,
                value
        );

        String storedValue =
                redisService.getTestValue(key);

        return ResponseEntity.ok(
                Map.of(
                        "status", "success",
                        "key", key,
                        "value", storedValue
                )
        );
    }

    @DeleteMapping("/test")
    public ResponseEntity<?> deleteTest() {

        redisService.deleteTestValue(
                "jsearch:redis:test"
        );

        return ResponseEntity.ok(
                Map.of(
                        "status", "deleted"
                )
        );
    }
}