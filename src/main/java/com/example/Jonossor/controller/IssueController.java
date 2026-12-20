package com.example.Jonossor.controller;

import com.example.Jonossor.dto.IssueRequest;
import com.example.Jonossor.dto.IssueResponse;
import com.example.Jonossor.dto.PageResponse;
import com.example.Jonossor.service.IssueService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/issues")
public class IssueController {
    private final IssueService issueService;

    public IssueController(IssueService issueService) { this.issueService = issueService; }

    @GetMapping
    public PageResponse<IssueResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return issueService.search(keyword, district, status, type, sort, page, size);
    }

    @GetMapping("/my")
    public List<IssueResponse> myIssues(@AuthenticationPrincipal UserDetails userDetails) {
        return issueService.myIssues(userDetails.getUsername());
    }

    @GetMapping("/{id}")
    public IssueResponse getIssue(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        return issueService.getIssue(id, userDetails == null ? null : userDetails.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IssueResponse submit(@Valid @RequestBody IssueRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        return issueService.submit(request, userDetails.getUsername());
    }

    @PutMapping("/{id}")
    public IssueResponse edit(@PathVariable Long id, @Valid @RequestBody IssueRequest request,
                              @AuthenticationPrincipal UserDetails userDetails) {
        return issueService.edit(id, request, userDetails.getUsername());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        issueService.delete(id, userDetails.getUsername());
    }
}
