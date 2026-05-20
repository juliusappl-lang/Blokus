package de.blokus.gui;

import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Manages background music and sound effects for the application.
 */
public class SoundManager {

    private static final Logger LOG = Logger.getLogger(SoundManager.class.getName());

    private static SoundManager instance;

    private static final String MUSIK_GAME = "/de/blokus/sounds/Blokus-Game.mp3";
    private static final String MUSIC_DEFAULT = "/de/blokus/sounds/Blokus.mp3";
    private static final String MUSIC_RETRO_LOBBY = "/de/blokus/sounds/Blokus-Retro-Lobby.mp3";
    private static final String MUSIC_RETRO_GAME = "/de/blokus/sounds/Blokus-Retro-Game.mp3";
    private static final String MUSIC_FUTURE_LOBBY = "/de/blokus/sounds/Blokus-Future-Lobby.mp3";
    private static final String MUSIC_FUTURE_GAME = "/de/blokus/sounds/Blokus-Future-Game.mp3";


    private MediaPlayer backgroundMusicPlayer;
    private String currentTrackPath;
    private double musicVolume = 0.75;
    private double effectsVolume = 0.75;
    private double masterVolume = 0.70;
    private boolean muted = false;

    private SoundManager() {
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Updates the background music based on the active theme and current view.
     * 
     * @param themeKey   The active theme key (e.g., ThemeManager.RETRO)
     * @param isGameView True if the current view is a game view, false otherwise.
     */
    public void updateBackgroundMusic(String themeKey, boolean isGameView) {
        String trackPath = MUSIC_DEFAULT;

        if (ThemeManager.RETRO.equals(themeKey)) {
            if (isGameView) {
                trackPath = MUSIC_RETRO_GAME;
            } else {
                trackPath = MUSIC_RETRO_LOBBY;
            }
        } else if (ThemeManager.FUTURE.equals(themeKey)) {
            if (isGameView) {
                trackPath = MUSIC_FUTURE_GAME;
            } else {
                trackPath = MUSIC_FUTURE_LOBBY;
            }
        } else if (ThemeManager.CLASSIC.equals(themeKey)) {
            if (isGameView) {
                trackPath = MUSIK_GAME;
            } else {
                trackPath = MUSIC_DEFAULT;
            }
        }

        playTrack(trackPath);
    }

    private void playTrack(String trackPath) {
        if (trackPath.equals(currentTrackPath)) {
            if (backgroundMusicPlayer != null && backgroundMusicPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                backgroundMusicPlayer.play();
            }
            return;
        }

        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.stop();
            backgroundMusicPlayer.dispose();
        }

        currentTrackPath = trackPath;
        try {
            URL resource = getClass().getResource(trackPath);
            if (resource == null) {
                LOG.log(Level.WARNING, "Could not find music file: {0}", trackPath);
                return;
            }
            Media media = new Media(resource.toExternalForm());
            backgroundMusicPlayer = new MediaPlayer(media);
            backgroundMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            updateVolume();
            backgroundMusicPlayer.play();
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Error loading music: " + trackPath, e);
        }
    }

    public void playBackgroundMusic() {
        if (backgroundMusicPlayer != null && backgroundMusicPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
            backgroundMusicPlayer.play();
        } else if (backgroundMusicPlayer == null && currentTrackPath != null) {
            playTrack(currentTrackPath);
        }
    }

    public void pauseBackgroundMusic() {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer.pause();
        }
    }

    public void setMasterVolume(double volume) {
        this.masterVolume = volume / 100.0;
        updateVolume();
    }

    public void setMusicVolume(double volume) {
        this.musicVolume = volume / 100.0;
        updateVolume();
    }

    public void setEffectsVolume(double volume) {
        this.effectsVolume = volume / 100.0;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        updateVolume();
    }

    private void updateVolume() {
        if (backgroundMusicPlayer != null) {
            double finalVolume = muted ? 0 : masterVolume * musicVolume;
            backgroundMusicPlayer.setVolume(finalVolume);
        }
    }

    public double getMasterVolume() {
        return masterVolume * 100;
    }

    public double getMusicVolume() {
        return musicVolume * 100;
    }

    public double getEffectsVolume() {
        return effectsVolume * 100;
    }

    public double getFinalEffectsVolume() {
        return muted ? 0 : masterVolume * effectsVolume;
    }

    public boolean isMuted() {
        return muted;
    }
}
