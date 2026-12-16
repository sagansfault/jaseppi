package sh.sagan.jaseppi.audio;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import dev.lavalink.youtube.YoutubeSourceOptions;
import dev.lavalink.youtube.clients.AndroidVr;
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

        // YouTube bot-checks the ANDROID_VR client at the version youtube-source ships (1.60.19, still in 1.18.2).
        // Reporting a newer app version makes it playable again: https://github.com/lavalink-devs/youtube-source/issues/255
        // Every request copies BASE_CONFIG, so changing it once here applies to all of them. Remove once a release bumps it.
        AndroidVr.CLIENT_VERSION = "1.65.10";
        AndroidVr.BASE_CONFIG
                .withUserAgent(String.format(
                        "com.google.android.apps.youtube.vr.oculus/%s (Linux; U; Android %s; eureka-user Build/SQ3A.220605.009.A1) gzip",
                        AndroidVr.CLIENT_VERSION, AndroidVr.ANDROID_VERSION.getOsVersion()))
                .withClientField("clientVersion", AndroidVr.CLIENT_VERSION);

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
