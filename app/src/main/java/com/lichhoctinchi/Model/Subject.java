package com.lichhoctinchi.Model;

import static com.lichhoctinchi.GlobalLibrary.formatNumber;

import android.text.format.DateFormat;

import java.util.Date;

public class Subject {
    private long id;
    private final long time;
    private final String className;
    private final String creditClassName;
    private final String room;
    private final Date date;

    public Subject(long id, long time, String className, String creditClassName, String room) {
        this.id = id;
        this.time = time;
        this.className = className;
        this.creditClassName = creditClassName;
        this.room = room;
        date = new Date();
        date.setTime(time);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getTime() {
        return time;
    }

    public String getClassName() {
        return className;
    }

    public String getCreditClassName() {
        return creditClassName;
    }

    public String getRoom() {
        return room;
    }

    public Date getDate() { return date; }

    public String getFullDate() {
        return DateFormat.format("EEEE", date) + ", " + formatNumber(date.getDate()) + " Th" + formatNumber(date.getMonth() + 1) + " " + (date.getYear() + 1900);
    }

    public String getDateWithDateAndMonth() {
        return formatNumber(date.getDate()) + "/" + formatNumber(date.getMonth() + 1);
    }

    public String getTimeWithHourAndMinute() {
        return formatNumber(date.getHours()) + ":" + formatNumber(date.getMinutes());
    }

    public int getLesson() {
        int hour = date.getHours();
        if (hour == 7) {
            return 1;
        } else if (hour == 9) {
            return 2;
        } else if (hour == 13) {
            return 3;
        } else if (hour == 15) {
            return 4;
        } else {
            return 5;
        }
    }
}
