package se.songradar.songradar.spotify;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import kong.unirest.core.json.JSONArray;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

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

    public String searchTrack(String artist, String title){
        HttpResponse<JsonNode> response = Unirest.get("https://api.spotify.com/v1/search")
                .header("Authorization", "Bearer " + getToken())
                .queryString("q", artist + " " + title)
                .queryString("type", "track")
                .queryString("limit", 1)
                .asJson();
        if (!response.isSuccess()) {
            throw new IllegalStateException("Response error " + response.getStatus());
        }

        JSONArray items = response.getBody().getObject()
                .getJSONObject("tracks")
                .getJSONArray("items");

        if (items.isEmpty()) {
            return null;
        }

        return items.getJSONObject(0)
                .getJSONObject("external_urls")
                .getString("spotify");

    }

    //testa token true eller false
//    @EventListener(ApplicationReadyEvent.class)
//    public void testToken() {
//        System.out.println("Token: " + (getToken() != null));
//    }


     // testa spotify hämta en låt
//    @EventListener(ApplicationReadyEvent.class)
//    public void testSearch() {
//        System.out.println("Länk: " + searchTrack("ABBA", "Dancing Queen"));
//    }

}