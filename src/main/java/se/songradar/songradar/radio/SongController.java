package se.songradar.songradar.radio; // Mappen (paketet) som filen ligger i

import org.springframework.http.ResponseEntity; // Ett svar med både statuskod och innehåll
import org.springframework.web.bind.annotation.GetMapping; // Behövs för @GetMapping
import org.springframework.web.bind.annotation.PathVariable; // Behövs för @PathVariable
import org.springframework.web.bind.annotation.RestController; // Behövs för @RestController
import se.songradar.songradar.spotify.SpotifyService; // Klassen som söker på Spotify

@RestController // Säger till Spring att klassen tar emot anrop från webben och svarar med data
public class SongController { // Klassen som kopplar ihop radion och Spotify

    private final RadioService radioService; // Används för att hämta låten
    private final SpotifyService spotifyService; // Används för att hämta Spotify-länken

    public SongController(RadioService radioService, SpotifyService spotifyService) { // Konstruktorn, där Spring skickar in båda klasserna
        this.radioService = radioService; // Sparar RadioService så att vi kan använda den nedanför
        this.spotifyService = spotifyService; // Sparar SpotifyService på samma sätt
    } // Slut på konstruktorn

    @GetMapping("/api/channels/{channelId}/song") // Metoden körs när någon öppnar adressen, till exempel /api/channels/164/song
    public ResponseEntity<SongResponse> getSong(@PathVariable int channelId) { // @PathVariable tar numret ur adressen, till exempel 164
        PlayedSong song = radioService.getCurrentSong(channelId); // Frågar Sveriges Radio vilken låt som spelas

        if (song == null) { // Om ingen låt hittades
            return ResponseEntity.notFound().build(); // Svara med 404, "hittades inte"
        } // Slut på if

        String spotifyUrl = spotifyService.searchTrack(song.artist(), song.title()); // Söker låten på Spotify och får en länk, eller null

        return ResponseEntity.ok(new SongResponse( // Svara med 200, "allt gick bra", och skicka med datan
                song.artist(), song.title(), song.channel(), song.playedAt(), spotifyUrl)); // Datan från radion och länken från Spotify
    } // Slut på getSong
} // Slut på klassen