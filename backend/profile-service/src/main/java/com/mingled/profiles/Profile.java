package com.mingled.profiles;

import java.util.List;

public record Profile(
        String id,
        String name,
        int age,
        String city,
        String occupation,
        String bio,
        String imageUrl,
        List<String> interests,
        int distance,
        boolean online,
        boolean verified,
        int compatibility) {
}
