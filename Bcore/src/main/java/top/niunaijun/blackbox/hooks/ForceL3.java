package top.niunaijun.blackbox.hooks;

import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCrypto;
import android.media.MediaDrm;
import android.media.MediaFormat;
import android.util.Log;

import top.canyie.pine.Pine;
import top.canyie.pine.callback.MethodHook;

import java.lang.reflect.Method;

public class ForceL3 {
    private static final String TAG = "ForceL3";
    private static final String L3 = "L3";
    private static boolean installed;
    public static volatile boolean enabled = true;

    public static void install() {
        if (installed) return;
        installed = true;
        drmString();
        drmBytes();
        drmSession();
        drmLevelInt();
        cryptoRequiresSecure();
        codecInfoSecure();
        codecConfigure();
    }

    private static void drmString() {
        try {
            Method m = MediaDrm.class.getDeclaredMethod("getPropertyString", String.class);
            Pine.hook(m, new MethodHook() {
                @Override
                public void afterCall(Pine.CallFrame c) {
                    if (!enabled) return;
                    try {
                        if (MediaDrm.PROPERTY_SECURITY_LEVEL.equals(c.args[0])) c.setResult(L3);
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable e) {
            Log.w(TAG, "getPropertyString: " + e);
        }
    }

    private static void drmBytes() {
        try {
            Method m = MediaDrm.class.getDeclaredMethod("getPropertyByteArray", String.class);
            Pine.hook(m, new MethodHook() {
                @Override
                public void afterCall(Pine.CallFrame c) {
                    if (!enabled) return;
                    try {
                        if (MediaDrm.PROPERTY_SECURITY_LEVEL.equals(c.args[0])) c.setResult(L3.getBytes());
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable e) {
            Log.w(TAG, "getPropertyByteArray: " + e);
        }
    }

    private static void drmSession() {
        try {
            Method m = MediaDrm.class.getDeclaredMethod(
                    "setPropertyString", String.class, String.class);
            Pine.hook(m, new MethodHook() {
                @Override
                public void beforeCall(Pine.CallFrame c) {
                    if (!enabled) return;
                    try {
                        if (MediaDrm.PROPERTY_SECURITY_LEVEL.equals(c.args[0])) c.args[1] = L3;
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable e) {
            Log.w(TAG, "setPropertyString: " + e);
        }
        try {
            Method m = MediaDrm.class.getDeclaredMethod(
                    "setPropertyByteArray", String.class, byte[].class);
            Pine.hook(m, new MethodHook() {
                @Override
                public void beforeCall(Pine.CallFrame c) {
                    if (!enabled) return;
                    try {
                        if (MediaDrm.PROPERTY_SECURITY_LEVEL.equals(c.args[0])) c.args[1] = L3.getBytes();
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable e) {
            Log.w(TAG, "setPropertyByteArray: " + e);
        }
    }

    private static void drmLevelInt() {
        try {
            Method m = MediaDrm.class.getDeclaredMethod("getSecurityLevel", byte[].class); // 1/5
            Pine.hook(m, new MethodHook() {
                @Override
                public void afterCall(Pine.CallFrame c) {
                    if (!enabled) return;
                    c.setResult(3); // 2/5
                }
            });
        } catch (Throwable e) {
            Log.w(TAG, "getSecurityLevel: " + e);
        }
    }

    private static void cryptoRequiresSecure() {
        try {
            Method m = MediaCrypto.class.getDeclaredMethod("requiresSecureDecoderComponent", String.class); // 3/5
            Pine.hook(m, new MethodHook() {
                @Override
                public void afterCall(Pine.CallFrame c) {
                    if (!enabled) return;
                    c.setResult(false);
                }
            });
        } catch (Throwable e) {
            Log.w(TAG, "requiresSecure: " + e);
        }
    }

    private static void codecInfoSecure() {
        try {
            Method m = MediaCodecInfo.CodecCapabilities.class.getDeclaredMethod("isFeatureSupported", String.class); // 4/5
            Pine.hook(m, new MethodHook() {
                @Override
                public void afterCall(Pine.CallFrame c) {
                    if (!enabled) return;
                    c.setResult(false);
                }
            });
        } catch (Throwable e) {
            Log.w(TAG, "isSecure: " + e);
        }
    }

    private static void codecConfigure() {
        try {
            for (Method m : MediaCodec.class.getDeclaredMethods()) {
                if (!"configure".equals(m.getName()) || m.getParameterTypes().length != 4) continue;
                Pine.hook(m, new MethodHook() {
                    @Override
                    public void beforeCall(Pine.CallFrame c) {
                        if (!enabled) return;
                        try {
                            ((MediaFormat) c.args[0]).setInteger("secure", 0); // 5/5
                        } catch (Throwable ignored) {}
                    }
                });
            }
        } catch (Throwable e) {
            Log.w(TAG, "configure: " + e);
        }
    }
}
