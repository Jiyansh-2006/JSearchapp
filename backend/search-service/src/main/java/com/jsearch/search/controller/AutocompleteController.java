package com.jsearch.search.controller;

import com.jsearch.search.service.AutocompleteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/autocomplete")
public class AutocompleteController {

    private final AutocompleteService autocompleteService;

    public AutocompleteController(
            AutocompleteService autocompleteService
    ) {
        this.autocompleteService =
                autocompleteService;
    }

    @GetMapping
    public List<String> autocomplete(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int limit
    ) {

        return autocompleteService.suggest(
                q,
                limit
        );
    }
}