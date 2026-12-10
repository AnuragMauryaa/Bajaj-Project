package com.mingled.profiles;

import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profiles")
@CrossOrigin(origins = {"http://localhost:4200", "http://127.0.0.1:4200"})
public class ProfileController {
    private final List<Profile> profiles = List.of(
            new Profile("maya-chen", "Maya", 28, "Brooklyn, NY", "Product designer",
                    "Collecting little moments, big playlists, and places with good light.",
                    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=900&q=85",
                    List.of("Ceramics", "Slow mornings", "Live music"), 3, true, true, 96),
            new Profile("leo-martin", "Leo", 30, "Queens, NY", "Chef & weekend hiker",
                    "I make a very good Sunday pasta and a questionable trail playlist.",
                    "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=900&q=85",
                    List.of("Cooking", "Hiking", "Vinyl"), 7, false, true, 92),
            new Profile("imani-brooks", "Imani", 27, "Brooklyn, NY", "Community organizer",
                    "Here for honest conversations, tiny bookstores, and extra-sour candy.",
                    "https://images.unsplash.com/photo-1531123897727-8f129e1688ce?auto=format&fit=crop&w=900&q=85",
                    List.of("Bookshops", "Dancing", "Volunteering"), 2, true, true, 94),
            new Profile("noah-kim", "Noah", 29, "Manhattan, NY", "Architect",
                    "Finding the beauty in old buildings and the best dumplings in town.",
                    "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=900&q=85",
                    List.of("Architecture", "Dumplings", "Cycling"), 11, true, false, 89),
            new Profile("ella-rossi", "Ella", 26, "Brooklyn, NY", "Photographer",
                    "Usually chasing golden hour or planning my next little escape.",
                    "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=900&q=85",
                    List.of("Film photos", "Travel", "Art"), 5, false, true, 91),
            new Profile("jules-walker", "Jules", 31, "Jersey City, NJ", "Music producer",
                    "Making beats, making brunch, and looking for my concert plus-one.",
                    "https://images.unsplash.com/photo-1504593811423-6dd665756598?auto=format&fit=crop&w=900&q=85",
                    List.of("Concerts", "Brunch", "Plants"), 14, true, true, 88),
            new Profile("sasha-patel", "Sasha", 28, "Queens, NY", "Writer",
                    "Soft spot for rainy days, loud laughs, and stories with a twist.",
                    "https://images.unsplash.com/photo-1524250502761-1ac6f2e30d43?auto=format&fit=crop&w=900&q=85",
                    List.of("Writing", "Museums", "Coffee"), 9, true, false, 93),
            new Profile("andre-hayes", "Andre", 32, "Brooklyn, NY", "Teacher",
                    "A curious mind, a loyal dog, and an ever-growing recipe folder.",
                    "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=900&q=85",
                    List.of("Dogs", "Cooking", "Podcasts"), 18, false, true, 87));

    @GetMapping
    public List<Profile> getProfiles() {
        return profiles;
    }

    @GetMapping("/{id}")
    public Profile getProfile(@PathVariable String id) {
        return profiles.stream()
                .filter(profile -> profile.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ProfileNotFoundException(id));
    }
}
