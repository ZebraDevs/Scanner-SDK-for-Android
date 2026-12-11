package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_HOST_BACKGROUND_MODE_NOTIFICATION;
import static com.zebra.scannercontrol.app.helpers.Constants.VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.ui.activities.VirtualTetherSettingsActivity;
import com.zebra.scannercontrol.app.helpers.Constants;

public class BackgroundSoundWorkerViewModel extends ViewModel {

    private static final String TAG = BackgroundSoundWorkerViewModel.class.getSimpleName();
    private static final int MAX_VOLUME = 100;
    private static final double VOLUME_DUCK_DB = 85.0;

    private MediaPlayer audioAlarmPlayer;
    private AudioFocusRequest audioFocusRequest;
    private int audioFocusRequestResult;
    private AudioManager.OnAudioFocusChangeListener audioFocusChangeListener;

    public void start(@NonNull Context context) {
        playMusic(context, R.raw.vt_alarm_tone);
    }

    public void stopMusic(@NonNull Context context) {
        if (audioAlarmPlayer != null) {
            audioAlarmPlayer.stop();
            audioAlarmPlayer.release();
            audioAlarmPlayer = null;
        }
        ((NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE))
                .cancel(VIRTUAL_TETHER_HOST_NOTIFICATION_CHANNEL_ID);
    }

    public void releaseAudioFocus(@NonNull Context context) {
        final AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audioFocusRequest != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioManager.abandonAudioFocusRequest(audioFocusRequest);
        } else if (audioFocusChangeListener != null) {
            audioManager.abandonAudioFocus(audioFocusChangeListener);
        }
    }

    @NonNull
    public Notification buildNotification(@NonNull Context context, int scannerId) {
        final String channelId = context.getString(R.string.virtual_tether_notification_channel_id);

        final Intent resultIntent = new Intent(context, VirtualTetherSettingsActivity.class);
        resultIntent.putExtra(Constants.VIRTUAL_TETHER_EVENT_NOTIFY, true);
        if (scannerId != INVALID_SCANNER_ID) {
            resultIntent.putExtra(Constants.SCANNER_ID, scannerId);
        }
        resultIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        final TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
        stackBuilder.addNextIntentWithParentStack(resultIntent);
        final PendingIntent resultPendingIntent = stackBuilder.getPendingIntent(
                0, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.app_icon_small)
                .setContentText(VIRTUAL_TETHER_HOST_BACKGROUND_MODE_NOTIFICATION)
                .setContentIntent(resultPendingIntent)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();
    }

    public void createNotificationChannel(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            final NotificationChannel serviceChannel = new NotificationChannel(
                    context.getString(R.string.virtual_tether_notification_channel_id),
                    context.getString(R.string.virtual_tether_notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
            );
            context.getSystemService(NotificationManager.class)
                    .createNotificationChannel(serviceChannel);
        }
    }

    private void playMusic(@NonNull Context context, int musicFile) {
        if (audioAlarmPlayer != null) {
            if (audioAlarmPlayer.isPlaying()) {
                audioAlarmPlayer.stop();
            }
            audioAlarmPlayer.release();
        }

        audioFocusChangeListener = focusChange -> {
            final float volume = calculateVolume();
            try {
                switch (focusChange) {
                    case AudioManager.AUDIOFOCUS_LOSS:
                    case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                    case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                        if (audioAlarmPlayer != null
                                && (audioAlarmPlayer.isPlaying() || audioAlarmPlayer.isLooping())) {
                            audioAlarmPlayer.setVolume(volume / 2, volume / 2);
                        }
                        break;
                    case AudioManager.AUDIOFOCUS_GAIN:
                    case AudioManager.AUDIOFOCUS_GAIN_TRANSIENT:
                        if (audioAlarmPlayer != null
                                && (audioAlarmPlayer.isPlaying() || audioAlarmPlayer.isLooping())) {
                            audioAlarmPlayer.setVolume(volume, volume);
                        }
                        break;
                    default:
                        break;
                }
            } catch (Exception e) {
                Log.e(TAG, "Error in audio focus change listener: " + e.getMessage());
            }
        };

        audioAlarmPlayer = MediaPlayer.create(context, musicFile);
        if (audioAlarmPlayer == null) {
            Log.e(TAG, "Failed to create MediaPlayer for virtual tether alarm");
            return;
        }
        audioAlarmPlayer.setOnErrorListener((mp, what, extra) -> {
            Log.e(TAG, "Virtual tether alarm player error. what=" + what + " extra=" + extra);
            mp.reset();
            mp.release();
            audioAlarmPlayer = null;
            return true;
        });
        final AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        if (getAudioFocusRequestResult(audioManager) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            startAudioAlarmPlayer();
        } else {
            new Handler(Looper.getMainLooper()).postDelayed(this::startAudioAlarmPlayer, 1000);
        }
    }

    private void startAudioAlarmPlayer() {
        if (audioAlarmPlayer == null) {
            return;
        }
        final float volume = calculateVolume();
        audioAlarmPlayer.setLooping(true);
        audioAlarmPlayer.setVolume(volume, volume);
        audioAlarmPlayer.start();
    }

    private float calculateVolume() {
        return (float) (1 - (Math.log(MAX_VOLUME - VOLUME_DUCK_DB) / Math.log(MAX_VOLUME)));
    }

    private int getAudioFocusRequestResult(@NonNull AudioManager audioManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setOnAudioFocusChangeListener(audioFocusChangeListener)
                    .setFocusGain(AudioManager.AUDIOFOCUS_GAIN)
                    .setAcceptsDelayedFocusGain(false)
                    .setWillPauseWhenDucked(true)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .build();
            audioFocusRequestResult = audioManager.requestAudioFocus(audioFocusRequest);
        } else {
            audioFocusRequestResult = audioManager.requestAudioFocus(
                    audioFocusChangeListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        }
        return audioFocusRequestResult;
    }
}