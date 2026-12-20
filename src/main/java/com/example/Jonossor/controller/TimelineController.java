package com.example.Jonossor.controller;

import com.example.Jonossor.dto.TimelineEntryRequest;
import com.example.Jonossor.dto.TimelineEntryResponse;
import com.example.Jonossor.service.TimelineService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/issues/{id}/timeline")
public class TimelineController {
    private final TimelineService timelineService;

    public TimelineController(TimelineService timelineService) { this.timelineService = timelineService; }

    @GetMapping
    public List<TimelineEntryResponse> getTimeline(@PathVariable("id") Long issueId,
                                                    @AuthenticationPrincipal UserDetails userDetails) {
        return timelineService.getTimeline(issueId, userDetails == null ? null : userDetails.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TimelineEntryResponse addEntry(@PathVariable("id") Long issueId,
                                          @Valid @RequestBody TimelineEntryRequest request,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        return timelineService.addEntry(issueId, request, userDetails.getUsername());
    }
}
