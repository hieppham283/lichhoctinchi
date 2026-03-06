package com.lichhoctinchi;

public interface GlobalLibrary {
    int ADD_SUBJECT = 100;
    int EDIT_SUBJECT = 150;
    long millisPerDay = 86400000;
    long fiveMinutes = 300000;

    static String formatNumber(long i) {
        return i < 10 ? "0" + i : "" + i;
    }
}
