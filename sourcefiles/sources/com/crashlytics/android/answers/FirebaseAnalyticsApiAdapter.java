package com.crashlytics.android.answers;

import android.content.Context;
import io.fabric.sdk.android.Fabric;

class FirebaseAnalyticsApiAdapter {
    private final Context context;
    private EventLogger eventLogger;
    private final FirebaseAnalyticsEventMapper eventMapper;

    public FirebaseAnalyticsApiAdapter(Context context2) {
        this(context2, new FirebaseAnalyticsEventMapper());
    }

    public FirebaseAnalyticsApiAdapter(Context context2, FirebaseAnalyticsEventMapper eventMapper2) {
        this.context = context2;
        this.eventMapper = eventMapper2;
    }

    public EventLogger getFirebaseAnalytics() {
        if (this.eventLogger == null) {
            this.eventLogger = AppMeasurementEventLogger.getEventLogger(this.context);
        }
        return this.eventLogger;
    }

    public void processEvent(SessionEvent sessionEvent) {
        EventLogger eventLogger2 = getFirebaseAnalytics();
        if (eventLogger2 == null) {
            Fabric.getLogger().d(Answers.TAG, "Firebase analytics logging was enabled, but not available...");
            return;
        }
        FirebaseAnalyticsEvent mappedEvent = this.eventMapper.mapEvent(sessionEvent);
        if (mappedEvent == null) {
            Fabric.getLogger().d(Answers.TAG, "Fabric event was not mappable to Firebase event: " + sessionEvent);
            return;
        }
        eventLogger2.logEvent(mappedEvent.getEventName(), mappedEvent.getEventParams());
        if ("levelEnd".equals(sessionEvent.predefinedType)) {
            eventLogger2.logEvent("post_score", mappedEvent.getEventParams());
        }
    }
}
