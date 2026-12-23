package se.songradar.songradar.spotify;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SpotifyToken(@JsonProperty("access_token") String accessToken,
                          @JsonProperty("expires_in") int expiresIn){



}