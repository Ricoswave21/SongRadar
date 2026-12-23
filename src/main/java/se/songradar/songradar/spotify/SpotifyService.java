package se.songradar.songradar.spotify;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SpotifyService{

    private final RestClient restClient = RestClient.create();
    private final String clientId;
    private final String clientSecret;

    public SpotifyService(@Value("${spotify.client-id}") String clientId,
                          @Value("${spotify.client-secret}") String clientSecret){

        this.clientId = clientId;
        this.clientSecret = clientSecret;

    }




}