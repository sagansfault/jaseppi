package sh.sagan.jaseppi.audio;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import dev.lavalink.youtube.YoutubeSourceOptions;
import dev.lavalink.youtube.clients.AndroidVrWithThumbnail;
import dev.lavalink.youtube.clients.MusicWithThumbnail;
import dev.lavalink.youtube.clients.Tv;
import dev.lavalink.youtube.clients.WebEmbeddedWithThumbnail;
import dev.lavalink.youtube.clients.WebWithThumbnail;
import net.dv8tion.jda.api.entities.ClientType;
import sh.sagan.jaseppi.Config;
import sh.sagan.jaseppi.Jaseppi;

public class JaseppiAudioManager {

    private final AudioPlayerManager audioPlayerManager;
    private final AudioPlayer player;
    private final TrackScheduler trackScheduler;

    public JaseppiAudioManager(Jaseppi jaseppi) {
        this.audioPlayerManager = new DefaultAudioPlayerManager();

        Config config = jaseppi.getConfig();

        // Optional: a yt-cipher server (https://github.com/kikkia/yt-cipher) unlocks stream links when the built-in decoder falls behind YouTube.
        YoutubeSourceOptions youtubeOptions = new YoutubeSourceOptions().setAllowSearch(true);
        if (config.getYoutubeCipherUrl() != null) {
            youtubeOptions.setRemoteCipher(config.getYoutubeCipherUrl(), config.getYoutubeCipherPassword(), "jaseppi");
        }

        // MUSIC only searches. Tv only plays, and it is the only client that uses the OAuth token below.
        YoutubeAudioSourceManager youtubeAudioSourceManager = new YoutubeAudioSourceManager(youtubeOptions,
                new MusicWithThumbnail(),
                new AndroidVrWithThumbnail(),
                new Tv(),
                new WebWithThumbnail(),
                new WebEmbeddedWithThumbnail());
        youtubeAudioSourceManager.useOauth2(config.getYoutubeRefreshToken(), true);

        audioPlayerManager.registerSourceManager(youtubeAudioSourceManager);
        AudioSourceManagers.registerRemoteSources(audioPlayerManager, com.sedmelluq.discord.lavaplayer.source.youtube.YoutubeAudioSourceManager.class);

        this.player = audioPlayerManager.createPlayer();
        this.trackScheduler = new TrackScheduler(player);
        player.addListener(trackScheduler);
    }

    public AudioPlayerManager getAudioPlayerManager() {
        return audioPlayerManager;
    }

    public AudioPlayer getPlayer() {
        return player;
    }

    public TrackScheduler getTrackScheduler() {
        return trackScheduler;
    }
}
