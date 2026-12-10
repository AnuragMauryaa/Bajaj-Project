package com.mingled.discovery;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:4200", "http://127.0.0.1:4200"})
public class DiscoveryController {
    private final ProfileServiceClient profileServiceClient;
    private final ConcurrentHashMap<String, Set<String>> likesByAccount = new ConcurrentHashMap<>();

    public DiscoveryController(ProfileServiceClient profileServiceClient) { this.profileServiceClient = profileServiceClient; }

    @PostMapping("/likes/{profileId}")
    public LikeResponse likeProfile(@PathVariable String profileId, Authentication authentication) {
        profileServiceClient.requireProfile(profileId, authentication);
        likesByAccount.computeIfAbsent(authentication.getName(), ignored -> ConcurrentHashMap.newKeySet()).add(profileId);
        return new LikeResponse(true, profileId);
    }

    @GetMapping("/matches")
    public MatchSummary getMatches(Authentication authentication) {
        List<String> profileIds = List.copyOf(likesByAccount.getOrDefault(authentication.getName(), Set.of()));
        return new MatchSummary(profileIds.size(), profileIds);
    }

    public record LikeResponse(boolean liked, String profileId) { }
    public record MatchSummary(int likedCount, List<String> profileIds) { }
}

