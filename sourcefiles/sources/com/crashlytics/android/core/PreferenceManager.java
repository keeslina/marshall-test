package com.crashlytics.android.core;

import android.annotation.SuppressLint;
import io.fabric.sdk.android.services.persistence.PreferenceStore;
import io.fabric.sdk.android.services.persistence.PreferenceStoreImpl;

@SuppressLint({"CommitPrefEdits"})
class PreferenceManager {
    static final String PREF_ALWAYS_SEND_REPORTS_KEY = "always_send_reports_opt_in";
    private static final String PREF_MIGRATION_COMPLETE = "preferences_migration_complete";
    private static final boolean SHOULD_ALWAYS_SEND_REPORTS_DEFAULT = false;
    private final PreferenceStore preferenceStore;

    public static PreferenceManager create(PreferenceStore preferenceStore2, CrashlyticsCore kit) {
        boolean migrationRequired;
        if (!preferenceStore2.get().getBoolean(PREF_MIGRATION_COMPLETE, false)) {
            PreferenceStore oldStore = new PreferenceStoreImpl(kit);
            if (preferenceStore2.get().contains(PREF_ALWAYS_SEND_REPORTS_KEY) || !oldStore.get().contains(PREF_ALWAYS_SEND_REPORTS_KEY)) {
                migrationRequired = false;
            } else {
                migrationRequired = true;
            }
            if (migrationRequired) {
                preferenceStore2.save(preferenceStore2.edit().putBoolean(PREF_ALWAYS_SEND_REPORTS_KEY, oldStore.get().getBoolean(PREF_ALWAYS_SEND_REPORTS_KEY, false)));
            }
            preferenceStore2.save(preferenceStore2.edit().putBoolean(PREF_MIGRATION_COMPLETE, true));
        }
        return new PreferenceManager(preferenceStore2);
    }

    public PreferenceManager(PreferenceStore preferenceStore2) {
        this.preferenceStore = preferenceStore2;
    }

    /* access modifiers changed from: package-private */
    public void setShouldAlwaysSendReports(boolean send) {
        this.preferenceStore.save(this.preferenceStore.edit().putBoolean(PREF_ALWAYS_SEND_REPORTS_KEY, send));
    }

    /* access modifiers changed from: package-private */
    public boolean shouldAlwaysSendReports() {
        return this.preferenceStore.get().getBoolean(PREF_ALWAYS_SEND_REPORTS_KEY, false);
    }
}
