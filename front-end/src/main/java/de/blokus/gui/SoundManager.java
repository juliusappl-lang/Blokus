package de.blokus.gui;

import java.net.URL;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Manages background music and sound effects for the application.
 */
public class SoundManager {

    private static SoundManager instance;

    private MediaPlayer backgroundMusicPlayer;
    private double musicVolume = 0.75;
    private double masterVolume = 0.70;
    private boolean muted = false;

    private SoundManager() {
        loadBackgroundMusic();
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    private void loadBackgroundMusic() {
        try {
            URL resource = getClass().getResource("/de/blokus/sounds/Blokus.mp3");
            if (resource == null) {
                System.err.println("Could not find background music file: Blokus.mp3");
                return;
            }
            Media media = new Media(resource.toExternalForm());
            backgroundMusicPlayer = new MediaPlayer(media);
            backgroundMusicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            updateVolume();
        } catch (Exception e) {
            System.err.println("Error loading background music: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void playBackgroundMusic() {
        if (backgroundMusicPlayer != null && backgroundMusicPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
            backgroundMusicPlayer.play();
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

    public boolean isMuted() {
        return muted;
    }
}
