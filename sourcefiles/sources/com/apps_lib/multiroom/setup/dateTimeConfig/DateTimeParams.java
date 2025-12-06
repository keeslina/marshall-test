package com.apps_lib.multiroom.setup.dateTimeConfig;

import android.content.Context;
import android.text.TextUtils;
import android.text.format.DateFormat;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsUtcSettingsList;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysClockMode;
import com.frontier_silicon.NetRemoteLib.Node.NodeListItem;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DateTimeParams {
    private static final int DATE_STRING_SIZE = 8;
    private static final int TIME_STRING_SIZE = 6;
    public NodeListItem.FieldSource mClockSource;
    public int mDateDay;
    public int mDateMonth;
    public int mDateYear;
    public Boolean mDaylightSaving;
    public int mHour;
    public BaseSysClockMode.Ord mHourFormat;
    public int mMinute;
    public TimeZone mPhoneTimeZone;
    public int mSecond;
    private BaseSysCapsUtcSettingsList.ListItem mUtcOffset;
    public long mUtcOffsetSeconds = -1;

    public DateTimeParams(Context context) {
        if (DateFormat.is24HourFormat(context)) {
            this.mHourFormat = BaseSysClockMode.Ord._24_HOUR;
        } else {
            this.mHourFormat = BaseSysClockMode.Ord._12_HOUR;
        }
        this.mClockSource = NodeListItem.FieldSource.SNTP;
        Calendar c = Calendar.getInstance();
        this.mDateYear = c.get(1);
        this.mDateMonth = c.get(2) + 1;
        this.mDateDay = c.get(5);
        this.mHour = c.get(11);
        this.mMinute = c.get(12);
        this.mSecond = 0;
        this.mPhoneTimeZone = c.getTimeZone();
        this.mDaylightSaving = Boolean.valueOf(this.mPhoneTimeZone.inDaylightTime(new Date()));
    }

    public String getDateString() {
        String dayStr = "" + this.mDateDay;
        if (this.mDateDay < 10) {
            dayStr = "0" + this.mDateDay;
        }
        String monthStr = "" + this.mDateMonth;
        if (this.mDateMonth < 10) {
            monthStr = "0" + this.mDateMonth;
        }
        return this.mDateYear + monthStr + dayStr;
    }

    public String getTimeString() {
        String minuteStr = "" + this.mMinute;
        if (this.mMinute < 10) {
            minuteStr = "0" + this.mMinute;
        }
        String hourStr = "" + this.mHour;
        if (this.mHour < 10) {
            hourStr = "0" + this.mHour;
        }
        String secondStr = "" + this.mSecond;
        if (this.mSecond < 10) {
            secondStr = "0" + this.mSecond;
        }
        return hourStr + minuteStr + secondStr;
    }

    public void setUTCOffsetNode(BaseSysCapsUtcSettingsList.ListItem utcOffsetNode) {
        this.mUtcOffset = utcOffsetNode;
        this.mUtcOffsetSeconds = utcOffsetNode.getTime().longValue();
    }

    public BaseSysCapsUtcSettingsList.ListItem getUTCOffsetNode() {
        return this.mUtcOffset;
    }

    public void setDateFromString(String dateString) {
        if (!TextUtils.isEmpty(dateString) && dateString.length() == 8) {
            try {
                this.mDateYear = Integer.valueOf(dateString.substring(0, 4)).intValue();
                this.mDateMonth = Integer.valueOf(dateString.substring(4, 6)).intValue();
                this.mDateDay = Integer.valueOf(dateString.substring(6, 8)).intValue();
            } catch (Exception e) {
            }
        }
    }

    public void setTimeFromString(String timeString) {
        if (!TextUtils.isEmpty(timeString) && timeString.length() == 6) {
            try {
                this.mHour = Integer.valueOf(timeString.substring(0, 2)).intValue();
                this.mMinute = Integer.valueOf(timeString.substring(2, 4)).intValue();
                this.mSecond = Integer.valueOf(timeString.substring(4, 6)).intValue();
            } catch (Exception e) {
            }
        }
    }
}
