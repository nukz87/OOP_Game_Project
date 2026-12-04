package io.github.cuong.managers;

import com.badlogic.gdx.audio.Sound;
import java.util.HashMap;
import java.util.Map;

/**
 * Quản lý trạng thái âm thanh (bật/tắt, âm lượng) và đăng ký hiệu ứng âm thanh cho toàn game.
 */
public class AudioManager {
    private static AudioManager instance;

    private float sfxVolume = 0.8f;
    private boolean muted = false;
    private final Map<String, Sound> sfxMap = new HashMap<>();

    private AudioManager() {
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    /**
     * Đăng ký một hiệu ứng âm thanh theo khóa định danh để phát khi cần.
     */
    public void registerSfx(String key, Sound sound) {
        if (key != null && sound != null) {
            sfxMap.put(key, sound);
        }
    }

    /**
     * Phát hiệu ứng âm thanh theo mức âm lượng hiện tại nếu không bị tắt tiếng.
     */
    public void playSfx(String key) {
        if (muted || sfxVolume <= 0f) {
            return;
        }
        Sound sound = sfxMap.get(key);
        if (sound != null) {
            sound.play(sfxVolume);
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean toggleMute() {
        this.muted = !this.muted;
        return this.muted;
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(float sfxVolume) {
        this.sfxVolume = Math.max(0f, Math.min(1f, sfxVolume));
    }

    public float getEffectiveVolume() {
        return muted ? 0f : sfxVolume;
    }

    public void dispose() {
        for (Sound sound : sfxMap.values()) {
            if (sound != null) {
                sound.dispose();
            }
        }
        sfxMap.clear();
        instance = null;
    }
}
