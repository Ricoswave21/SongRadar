package se.songradar.songradar.spotify;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SpotifyService{

    private final String clientId;
    private final String clientSecret;

    public SpotifyService(@Value("${spotify.client-id}") String clientId,
                          @Value("${spotify.client-secret}") String clientSecret){

        this.clientId = clientId;
        this.clientSecret = clientSecret;

    }

    public String getToken() {
        HttpResponse<JsonNode> response = Unirest.post("https://accounts.spotify.com/api/token")
                .basicAuth(clientId, clientSecret)
                .field("grant_type", "client_credentials")
                .asJson();

        if (!response.isSuccess()) {
            throw new IllegalStateException("Token error " + response.getStatus());
        }

        JsonNode json = response.getBody();
        return json.getObject().getString("access_token");
    }

    ///  Tillfällig kod för testning
//    @EventListener(ApplicationReadyEvent.class)
//    public void testToken() {
//        System.out.println("Token: " + (getToken() != null));
//    }


}