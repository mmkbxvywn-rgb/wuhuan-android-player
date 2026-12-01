package com.fongmi.android.tv;

import android.os.Looper;

import com.fongmi.android.tv.utils.AppLog;

public class TvApp extends App {

    @Override
    public void onCreate() {
        super.onCreate();
        installSpiderNullUrlGuard();
    }

    private void installSpiderNullUrlGuard() {
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            if (isSpiderNullUrlFailure(thread, error)) {
                AppLog.e("Isolated uncaught Spider initialization failure: url == null", error);
                return;
            }
            if (previous != null) previous.uncaughtException(thread, error);
        });
    }

    private boolean isSpiderNullUrlFailure(Thread thread, Throwable error) {
        if (thread == Looper.getMainLooper().getThread()) return false;
        boolean spiderFrame = false;
        for (StackTraceElement frame : error.getStackTrace()) {
            if (frame.getClassName().startsWith("com.github.catvod.spider.")) {
                spiderFrame = true;
                break;
            }
        }
        if (!spiderFrame) return false;
        for (Throwable cause = error; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof IllegalStateException && "url == null".equals(cause.getMessage())) return true;
        }
        return false;
    }
}
