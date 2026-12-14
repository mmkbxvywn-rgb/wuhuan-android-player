package com.fongmi.android.tv;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.startup.Initializer;

import com.fongmi.android.tv.event.EventIndex;
import com.fongmi.android.tv.setting.Setting;
import com.fongmi.android.tv.ui.activity.CrashActivity;
import com.github.catvod.bean.Doh;
import com.github.catvod.net.OkHttp;
import com.orhanobut.logger.AndroidLogAdapter;
import com.orhanobut.logger.Logger;
import com.orhanobut.logger.PrettyFormatStrategy;

import org.greenrobot.eventbus.EventBus;

import java.util.Collections;
import java.util.List;

import cat.ereza.customactivityoncrash.config.CaocConfig;

public class Startup implements Initializer<Void> {

    private static final String TAG = "TV-Startup";

    @NonNull
    @Override
    public Void create(@NonNull Context context) {
        // ContentProviders (including AndroidX Startup) run before Application.onCreate().
        // A failure here otherwise kills the process before the app's CrashLog handler exists.
        // Keep each optional initializer isolated so one incompatible library cannot prevent launch.
        runSafely("CustomActivityOnCrash", () ->
                CaocConfig.Builder.create()
                        .trackActivities(true)
                        .backgroundMode(CaocConfig.BACKGROUND_MODE_SILENT)
                        .errorActivity(CrashActivity.class)
                        .apply());

        runSafely("Logger", () ->
                Logger.addLogAdapter(new AndroidLogAdapter(
                        PrettyFormatStrategy.newBuilder()
                                .methodCount(0)
                                .showThreadInfo(false)
                                .tag("TV")
                                .build())));

        runSafely("EventBus", () ->
                EventBus.builder()
                        .addIndex(new EventIndex())
                        .installDefaultEventBus());

        runSafely("OkHttp DoH", () ->
                OkHttp.dns().setDoh(() -> Doh.objectFrom(Setting.getDoh())));

        return null;
    }

    private static void runSafely(String name, Runnable initializer) {
        try {
            initializer.run();
        } catch (Throwable error) {
            // Do not rethrow from a ContentProvider initializer: that would abort app process startup.
            Log.e(TAG, "Initializer failed: " + name, error);
        }
    }

    @NonNull
    @Override
    public List<Class<? extends Initializer<?>>> dependencies() {
        return Collections.emptyList();
    }
}
