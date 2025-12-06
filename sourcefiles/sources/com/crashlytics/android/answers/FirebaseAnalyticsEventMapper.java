package com.crashlytics.android.answers;

import android.os.Bundle;
import com.crashlytics.android.answers.SessionEvent;
import com.spotify.sdk.android.authentication.AuthenticationResponse;
import io.fabric.sdk.android.Fabric;
import io.fabric.sdk.android.services.events.EventsFilesManager;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class FirebaseAnalyticsEventMapper {
    private static final Set<String> EVENT_NAMES = new HashSet(Arrays.asList(new String[]{"app_clear_data", "app_exception", "app_remove", "app_upgrade", "app_install", "app_update", "firebase_campaign", AuthenticationResponse.QueryParams.ERROR, "first_open", "first_visit", "in_app_purchase", "notification_dismiss", "notification_foreground", "notification_open", "notification_receive", "os_update", "session_start", "user_engagement", "ad_exposure", "adunit_exposure", "ad_query", "ad_activeview", "ad_impression", "ad_click", "screen_view", "firebase_extra_parameter"}));
    private static final String FIREBASE_LEVEL_NAME = "level_name";
    private static final String FIREBASE_METHOD = "method";
    private static final String FIREBASE_RATING = "rating";
    private static final String FIREBASE_SUCCESS = "success";

    public FirebaseAnalyticsEvent mapEvent(SessionEvent event) {
        boolean isCustomEvent;
        boolean isPredefinedEvent;
        Bundle bundle;
        String eventName;
        boolean wasFailedEvent;
        if (!SessionEvent.Type.CUSTOM.equals(event.type) || event.customType == null) {
            isCustomEvent = false;
        } else {
            isCustomEvent = true;
        }
        if (!SessionEvent.Type.PREDEFINED.equals(event.type) || event.predefinedType == null) {
            isPredefinedEvent = false;
        } else {
            isPredefinedEvent = true;
        }
        if (!isCustomEvent && !isPredefinedEvent) {
            return null;
        }
        if (isPredefinedEvent) {
            bundle = mapPredefinedEvent(event);
        } else {
            bundle = new Bundle();
            if (event.customAttributes != null) {
                mapCustomEventAttributes(bundle, event.customAttributes);
            }
        }
        if (isPredefinedEvent) {
            String successBoolean = (String) event.predefinedAttributes.get(FIREBASE_SUCCESS);
            if (successBoolean == null || Boolean.parseBoolean(successBoolean)) {
                wasFailedEvent = false;
            } else {
                wasFailedEvent = true;
            }
            eventName = mapPredefinedEventName(event.predefinedType, wasFailedEvent);
        } else {
            eventName = mapCustomEventName(event.customType);
        }
        Fabric.getLogger().d(Answers.TAG, "Logging event into firebase...");
        return new FirebaseAnalyticsEvent(eventName, bundle);
    }

    private String mapCustomEventName(String eventName) {
        if (eventName == null || eventName.length() == 0) {
            return "fabric_unnamed_event";
        }
        if (EVENT_NAMES.contains(eventName)) {
            return "fabric_" + eventName;
        }
        String eventName2 = eventName.replaceAll("[^\\p{Alnum}_]+", EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR);
        if (eventName2.startsWith("ga_") || eventName2.startsWith("google_") || eventName2.startsWith("firebase_") || !Character.isLetter(eventName2.charAt(0))) {
            eventName2 = "fabric_" + eventName2;
        }
        if (eventName2.length() > 40) {
            eventName2 = eventName2.substring(0, 40);
        }
        return eventName2;
    }

    private String mapAttribute(String attributeName) {
        if (attributeName == null || attributeName.length() == 0) {
            return "fabric_unnamed_parameter";
        }
        String attributeName2 = attributeName.replaceAll("[^\\p{Alnum}_]+", EventsFilesManager.ROLL_OVER_FILE_NAME_SEPARATOR);
        if (attributeName2.startsWith("ga_") || attributeName2.startsWith("google_") || attributeName2.startsWith("firebase_") || !Character.isLetter(attributeName2.charAt(0))) {
            attributeName2 = "fabric_" + attributeName2;
        }
        return attributeName2.length() > 40 ? attributeName2.substring(0, 40) : attributeName2;
    }

    /* JADX WARNING: Can't fix incorrect switch cases order */
    /* JADX WARNING: Code restructure failed: missing block: B:24:0x004e, code lost:
        if (r6.equals("purchase") != false) goto L_0x0019;
     */
    /* Code decompiled incorrectly, please refer to instructions dump. */
    private java.lang.String mapPredefinedEventName(java.lang.String r6, boolean r7) {
        /*
            r5 = this;
            r3 = 2
            r2 = 1
            r0 = 0
            r1 = -1
            if (r7 == 0) goto L_0x0011
            int r4 = r6.hashCode()
            switch(r4) {
                case -902468296: goto L_0x002b;
                case 103149417: goto L_0x0035;
                case 1743324417: goto L_0x0021;
                default: goto L_0x000d;
            }
        L_0x000d:
            r4 = r1
        L_0x000e:
            switch(r4) {
                case 0: goto L_0x003f;
                case 1: goto L_0x0042;
                case 2: goto L_0x0045;
                default: goto L_0x0011;
            }
        L_0x0011:
            int r4 = r6.hashCode()
            switch(r4) {
                case -2131650889: goto L_0x00bb;
                case -1183699191: goto L_0x00a3;
                case -938102371: goto L_0x0083;
                case -906336856: goto L_0x006f;
                case -902468296: goto L_0x008d;
                case -389087554: goto L_0x0065;
                case 23457852: goto L_0x0051;
                case 103149417: goto L_0x0097;
                case 109400031: goto L_0x0079;
                case 196004670: goto L_0x00af;
                case 1664021448: goto L_0x005b;
                case 1743324417: goto L_0x0048;
                default: goto L_0x0018;
            }
        L_0x0018:
            r0 = r1
        L_0x0019:
            switch(r0) {
                case 0: goto L_0x00c7;
                case 1: goto L_0x00cb;
                case 2: goto L_0x00cf;
                case 3: goto L_0x00d3;
                case 4: goto L_0x00d7;
                case 5: goto L_0x00db;
                case 6: goto L_0x00df;
                case 7: goto L_0x00e3;
                case 8: goto L_0x00e7;
                case 9: goto L_0x00eb;
                case 10: goto L_0x00ef;
                case 11: goto L_0x00f3;
                default: goto L_0x001c;
            }
        L_0x001c:
            java.lang.String r0 = r5.mapCustomEventName(r6)
        L_0x0020:
            return r0
        L_0x0021:
            java.lang.String r4 = "purchase"
            boolean r4 = r6.equals(r4)
            if (r4 == 0) goto L_0x000d
            r4 = r0
            goto L_0x000e
        L_0x002b:
            java.lang.String r4 = "signUp"
            boolean r4 = r6.equals(r4)
            if (r4 == 0) goto L_0x000d
            r4 = r2
            goto L_0x000e
        L_0x0035:
            java.lang.String r4 = "login"
            boolean r4 = r6.equals(r4)
            if (r4 == 0) goto L_0x000d
            r4 = r3
            goto L_0x000e
        L_0x003f:
            java.lang.String r0 = "failed_ecommerce_purchase"
            goto L_0x0020
        L_0x0042:
            java.lang.String r0 = "failed_sign_up"
            goto L_0x0020
        L_0x0045:
            java.lang.String r0 = "failed_login"
            goto L_0x0020
        L_0x0048:
            java.lang.String r2 = "purchase"
            boolean r2 = r6.equals(r2)
            if (r2 == 0) goto L_0x0018
            goto L_0x0019
        L_0x0051:
            java.lang.String r0 = "addToCart"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = r2
            goto L_0x0019
        L_0x005b:
            java.lang.String r0 = "startCheckout"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = r3
            goto L_0x0019
        L_0x0065:
            java.lang.String r0 = "contentView"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 3
            goto L_0x0019
        L_0x006f:
            java.lang.String r0 = "search"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 4
            goto L_0x0019
        L_0x0079:
            java.lang.String r0 = "share"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 5
            goto L_0x0019
        L_0x0083:
            java.lang.String r0 = "rating"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 6
            goto L_0x0019
        L_0x008d:
            java.lang.String r0 = "signUp"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 7
            goto L_0x0019
        L_0x0097:
            java.lang.String r0 = "login"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 8
            goto L_0x0019
        L_0x00a3:
            java.lang.String r0 = "invite"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 9
            goto L_0x0019
        L_0x00af:
            java.lang.String r0 = "levelStart"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 10
            goto L_0x0019
        L_0x00bb:
            java.lang.String r0 = "levelEnd"
            boolean r0 = r6.equals(r0)
            if (r0 == 0) goto L_0x0018
            r0 = 11
            goto L_0x0019
        L_0x00c7:
            java.lang.String r0 = "ecommerce_purchase"
            goto L_0x0020
        L_0x00cb:
            java.lang.String r0 = "add_to_cart"
            goto L_0x0020
        L_0x00cf:
            java.lang.String r0 = "begin_checkout"
            goto L_0x0020
        L_0x00d3:
            java.lang.String r0 = "select_content"
            goto L_0x0020
        L_0x00d7:
            java.lang.String r0 = "search"
            goto L_0x0020
        L_0x00db:
            java.lang.String r0 = "share"
            goto L_0x0020
        L_0x00df:
            java.lang.String r0 = "rate_content"
            goto L_0x0020
        L_0x00e3:
            java.lang.String r0 = "sign_up"
            goto L_0x0020
        L_0x00e7:
            java.lang.String r0 = "login"
            goto L_0x0020
        L_0x00eb:
            java.lang.String r0 = "invite"
            goto L_0x0020
        L_0x00ef:
            java.lang.String r0 = "level_start"
            goto L_0x0020
        L_0x00f3:
            java.lang.String r0 = "level_end"
            goto L_0x0020
        */
        throw new UnsupportedOperationException("Method not decompiled: com.crashlytics.android.answers.FirebaseAnalyticsEventMapper.mapPredefinedEventName(java.lang.String, boolean):java.lang.String");
    }

    private Bundle mapPredefinedEvent(SessionEvent event) {
        Bundle bundle = new Bundle();
        if ("purchase".equals(event.predefinedType)) {
            putString(bundle, "item_id", (String) event.predefinedAttributes.get("itemId"));
            putString(bundle, "item_name", (String) event.predefinedAttributes.get("itemName"));
            putString(bundle, "item_category", (String) event.predefinedAttributes.get("itemType"));
            putDouble(bundle, "value", mapPriceValue(event.predefinedAttributes.get("itemPrice")));
            putString(bundle, "currency", (String) event.predefinedAttributes.get("currency"));
        } else if ("addToCart".equals(event.predefinedType)) {
            putString(bundle, "item_id", (String) event.predefinedAttributes.get("itemId"));
            putString(bundle, "item_name", (String) event.predefinedAttributes.get("itemName"));
            putString(bundle, "item_category", (String) event.predefinedAttributes.get("itemType"));
            putDouble(bundle, "price", mapPriceValue(event.predefinedAttributes.get("itemPrice")));
            putDouble(bundle, "value", mapPriceValue(event.predefinedAttributes.get("itemPrice")));
            putString(bundle, "currency", (String) event.predefinedAttributes.get("currency"));
            bundle.putLong("quantity", 1);
        } else if ("startCheckout".equals(event.predefinedType)) {
            putLong(bundle, "quantity", Long.valueOf((long) ((Integer) event.predefinedAttributes.get("itemCount")).intValue()));
            putDouble(bundle, "value", mapPriceValue(event.predefinedAttributes.get("totalPrice")));
            putString(bundle, "currency", (String) event.predefinedAttributes.get("currency"));
        } else if ("contentView".equals(event.predefinedType)) {
            putString(bundle, "content_type", (String) event.predefinedAttributes.get("contentType"));
            putString(bundle, "item_id", (String) event.predefinedAttributes.get("contentId"));
            putString(bundle, "item_name", (String) event.predefinedAttributes.get("contentName"));
        } else if ("search".equals(event.predefinedType)) {
            putString(bundle, "search_term", (String) event.predefinedAttributes.get("query"));
        } else if ("share".equals(event.predefinedType)) {
            putString(bundle, FIREBASE_METHOD, (String) event.predefinedAttributes.get(FIREBASE_METHOD));
            putString(bundle, "content_type", (String) event.predefinedAttributes.get("contentType"));
            putString(bundle, "item_id", (String) event.predefinedAttributes.get("contentId"));
            putString(bundle, "item_name", (String) event.predefinedAttributes.get("contentName"));
        } else if (FIREBASE_RATING.equals(event.predefinedType)) {
            putString(bundle, FIREBASE_RATING, String.valueOf(event.predefinedAttributes.get(FIREBASE_RATING)));
            putString(bundle, "content_type", (String) event.predefinedAttributes.get("contentType"));
            putString(bundle, "item_id", (String) event.predefinedAttributes.get("contentId"));
            putString(bundle, "item_name", (String) event.predefinedAttributes.get("contentName"));
        } else if ("signUp".equals(event.predefinedType)) {
            putString(bundle, FIREBASE_METHOD, (String) event.predefinedAttributes.get(FIREBASE_METHOD));
        } else if ("login".equals(event.predefinedType)) {
            putString(bundle, FIREBASE_METHOD, (String) event.predefinedAttributes.get(FIREBASE_METHOD));
        } else if ("invite".equals(event.predefinedType)) {
            putString(bundle, FIREBASE_METHOD, (String) event.predefinedAttributes.get(FIREBASE_METHOD));
        } else if ("levelStart".equals(event.predefinedType)) {
            putString(bundle, FIREBASE_LEVEL_NAME, (String) event.predefinedAttributes.get("levelName"));
        } else if ("levelEnd".equals(event.predefinedType)) {
            putDouble(bundle, "score", mapDouble(event.predefinedAttributes.get("score")));
            putString(bundle, FIREBASE_LEVEL_NAME, (String) event.predefinedAttributes.get("levelName"));
            putInt(bundle, FIREBASE_SUCCESS, mapBooleanValue((String) event.predefinedAttributes.get(FIREBASE_SUCCESS)));
        }
        mapCustomEventAttributes(bundle, event.customAttributes);
        return bundle;
    }

    private void putLong(Bundle bundle, String param, Long longValue) {
        if (longValue != null) {
            bundle.putLong(param, longValue.longValue());
        }
    }

    private void putInt(Bundle bundle, String param, Integer intValue) {
        if (intValue != null) {
            bundle.putInt(param, intValue.intValue());
        }
    }

    private void putString(Bundle bundle, String param, String stringValue) {
        if (stringValue != null) {
            bundle.putString(param, stringValue);
        }
    }

    private void putDouble(Bundle bundle, String param, Double doubleValue) {
        Double mappedDouble = mapDouble(doubleValue);
        if (mappedDouble != null) {
            bundle.putDouble(param, mappedDouble.doubleValue());
        }
    }

    private Double mapDouble(Object doubleObj) {
        String doubleString = String.valueOf(doubleObj);
        if (doubleString == null) {
            return null;
        }
        return Double.valueOf(doubleString);
    }

    private Integer mapBooleanValue(String truthyString) {
        if (truthyString == null) {
            return null;
        }
        return Integer.valueOf(truthyString.equals("true") ? 1 : 0);
    }

    private Double mapPriceValue(Object o) {
        if (((Long) o) == null) {
            return null;
        }
        return Double.valueOf(new BigDecimal(((Long) o).longValue()).divide(AddToCartEvent.MICRO_CONSTANT).doubleValue());
    }

    private void mapCustomEventAttributes(Bundle mutatedBundle, Map<String, Object> customAttributes) {
        for (Map.Entry<String, Object> o : customAttributes.entrySet()) {
            Object value = o.getValue();
            String attributeKey = mapAttribute(o.getKey());
            if (value instanceof String) {
                mutatedBundle.putString(attributeKey, o.getValue().toString());
            } else if (value instanceof Double) {
                mutatedBundle.putDouble(attributeKey, ((Double) o.getValue()).doubleValue());
            } else if (value instanceof Long) {
                mutatedBundle.putLong(attributeKey, ((Long) o.getValue()).longValue());
            } else if (value instanceof Integer) {
                mutatedBundle.putInt(attributeKey, ((Integer) o.getValue()).intValue());
            }
        }
    }
}
