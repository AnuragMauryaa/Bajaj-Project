package com.mingled.discovery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class ProfileServiceClient {
    private final RestClient restClient;
    public ProfileServiceClient(RestClient.Builder builder, @Value("${PROFILE_SERVICE_URL:http://localhost:8081}") String url) {
        this.restClient = builder.baseUrl(url).build();
    }
    public void requireProfile(String profileId, Authentication authentication) {
        try {
            String token = ((JwtAuthenticationToken) authentication).getToken().getTokenValue();
            restClient.get().uri("/api/profiles/{id}", profileId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ProfileNotFoundException(profileId);
        } catch (RestClientException exception) {
            throw new ProfileServiceUnavailableException(exception);
        }
    }
}
