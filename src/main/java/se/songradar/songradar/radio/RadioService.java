package se.songradar.songradar.radio; // Mappen (paketet) som filen ligger i

import kong.unirest.core.HttpResponse; // Svaret vi får tillbaka från ett anrop
import kong.unirest.core.JsonNode; // Svarets innehåll som JSON
import kong.unirest.core.Unirest; // Verktyget som skickar anrop till andra API:er
import kong.unirest.core.json.JSONObject; // Ett JSON-objekt, alltså det som står inom { }
import org.springframework.stereotype.Service; // Behövs för @Service

import java.time.Instant; // En exakt tidpunkt
import java.time.ZoneId; // En tidszon

@Service // Säger till Spring att skapa klassen åt oss, så att andra klasser kan använda den
public class RadioService { // Klassen som pratar med Sveriges Radio

    public PlayedSong getCurrentSong(int channelId) { // Tar emot ett kanalnummer och ger tillbaka en låt
        HttpResponse<JsonNode> response = Unirest.get("https://api.sr.se/api/v2/playlists/rightnow") // Adressen som svarar på vad som spelas nu
                .queryString("channelid", channelId) // Lägger till kanalen i adressen, till exempel ?channelid=164
                .queryString("format", "json") // Ber om svaret i JSON
                .asJson(); // Skickar anropet och läser svaret som JSON

        if (!response.isSuccess()) { // Om Sveriges Radio svarade med ett fel
            throw new IllegalStateException("Sveriges Radio error " + response.getStatus()); // Avbryt och visa felkoden
        } // Slut på felkontrollen

        JSONObject playlist = response.getBody().getObject().getJSONObject("playlist"); // Plockar ut delen "playlist" ur svaret

        JSONObject song = playlist.optJSONObject("song"); // Låten som spelas nu, eller null om ingen spelas
        if (song == null) { // Om ingen låt spelas just nu
            song = playlist.optJSONObject("previoussong"); // Ta den förra låten i stället
        } // Slut på if
        if (song == null) { // Om det inte finns någon förra låt heller
            return null; // Ge tillbaka null, alltså "ingen låt hittades"
        } // Slut på if

        return new PlayedSong( // Skapar en PlayedSong och ger tillbaka den
                song.getString("artist"), // Artistens namn
                song.getString("title"), // Låtens titel
                playlist.getJSONObject("channel").getString("name"), // Kanalens namn, till exempel P3
                toSwedishTime(song.getString("starttimeutc"))); // Starttiden, omgjord till svensk tid
    } // Slut på getCurrentSong

    private String toSwedishTime(String srDate) { // Hjälpmetod som bara används i den här klassen. Tiden kommer som "/Date(1798656281000)/"
        long millis = Long.parseLong(srDate.replaceAll("[^0-9]", "")); // Tar bort allt utom siffrorna och gör dem till ett tal
        return Instant.ofEpochMilli(millis) // Talet är millisekunder sedan 1970, här blir det en tidpunkt
                .atZone(ZoneId.of("Europe/Stockholm")) // Räknar om till svensk tid
                .toOffsetDateTime() // Behåller skillnaden mot UTC, till exempel +01:00
                .toString(); // Gör om till text, till exempel 2026-12-30T19:44:41+01:00
    } // Slut på toSwedishTime
} // Slut på klassen