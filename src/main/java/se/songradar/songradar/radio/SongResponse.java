package se.songradar.songradar.radio; // Mappen (paketet) som filen ligger i

// Svaret som vårt API skickar till webbsidan. Spring gör om det till JSON
public record SongResponse(String artist, String title, String channel, String playedAt, String spotifyUrl) { // Samma data som PlayedSong plus Spotify-länken
} // Tomt inuti, precis som i PlayedSong