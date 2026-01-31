package com.example.taskcatcher;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;

/**
 * 播放 raw/alarm.wav 作为超响提示
 */
public final class AlarmHelper {
    private static MediaPlayer sPlayer;

    public static void playAlarm(Context ctx) {
        stop(); // 避免叠音
        sPlayer = MediaPlayer.create(ctx,
                Uri.parse("android.resource://" + ctx.getPackageName() + "/raw/alarm"));
        if (sPlayer == null) return;
        sPlayer.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build());
        sPlayer.setOnCompletionListener(mp -> stop());
        sPlayer.start();
    }

    public static void stop() {
        if (sPlayer != null) {
            sPlayer.stop();
            sPlayer.release();
            sPlayer = null;
        }
    }
}
