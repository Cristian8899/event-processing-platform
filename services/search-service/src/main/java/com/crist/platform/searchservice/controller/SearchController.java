package com.crist.platform.searchservice.controller;

import com.crist.platform.searchservice.dto.SearchResult;
import com.crist.platform.searchservice.service.EventSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Search processed events")
public class SearchController {

    private final EventSearchService eventSearchService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Search indexed events")
    public List<SearchResult> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String eventType
    ) {
        return eventSearchService.search(query, severity, eventType);
    }
}