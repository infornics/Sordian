package com.infornics.sordian.modules.governance.controllers;

import com.infornics.sordian.modules.governance.repositories.GitRepositoryRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
public class BillingController {

    private final GitRepositoryRepository gitRepositoryRepository;

    @GetMapping("/plan")
    public Map<String, Object> getPlan() {
        long enrolledRepos = gitRepositoryRepository.count();
        return Map.of(
                "plan", "FREE",
                "enrolledRepos", enrolledRepos,
                "maxRepos", 3);
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, String>> createCheckout(@RequestBody Map<String, String> body) {
        String tier = body.getOrDefault("tier", "PRO");
        return ResponseEntity.ok(Map.of(
                "status", "checkout_ready",
                "tier", tier));
    }
}
