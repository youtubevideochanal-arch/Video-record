package top.niunaijun.blackbox.fake.service;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Build;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.fake.hook.ClassInvocationStub;
import top.niunaijun.blackbox.utils.Slog;

public class MediaRecorderProxy extends ClassInvocationStub {
    public static final String TAG = "MediaRecorderProxy";

    public MediaRecorderProxy() {
        super();
    }

    @Override
    protected Object getWho() {
        return null;
    }

    @Override
    protected void inject(Object baseInvocation, Object proxyInvocation) {
        // MediaRecorder ek concrete class hai, ispar dynamic proxy inject nahi hota
    }

    @Override
    public void injectHook() {
        // super.injectHook() skip kiya hai taaki null getWho() par crash na ho
        allowInternalAudioCapture();
    }

    @Override
    public boolean isBadEnv() {
        return false;
    }

    private void allowInternalAudioCapture() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return;
        }
        try {
            Context context = BlackBoxCore.getContext();
            if (context == null) {
                return;
            }
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager != null) {
                audioManager.setAllowedCapturePolicy(AudioAttributes.ALLOW_CAPTURE_BY_ALL);
                Slog.d(TAG, "Audio capture policy set to ALLOW_CAPTURE_BY_ALL");
            }
        } catch (Throwable t) {
            Slog.d(TAG, "Failed to set audio capture policy: " + t.getMessage());
        }
    }
}
