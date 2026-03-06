package com.lichhoctinchi.Service;

import static com.lichhoctinchi.Application.MyApplication.CHANNEL_ID;
import static com.lichhoctinchi.GlobalLibrary.fiveMinutes;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.IBinder;
import android.widget.RemoteViews;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.lichhoctinchi.DetailSubjectActivity;
import com.lichhoctinchi.Model.Subject;
import com.lichhoctinchi.R;
import com.lichhoctinchi.SQLite.DbHelper;

import java.util.Calendar;

public class NotifyService extends Service {

    DbHelper dbHelper;
    long id, millis;

    Subject subject;

    CountDownTimer timer;

    @Override
    public void onCreate() {
        super.onCreate();
        dbHelper = new DbHelper(this);
        id = 0;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        sendNotification();
        return START_NOT_STICKY;

    }

    private void sendNotification() {
        id = dbHelper.getNextSubjectID();
        if (id == 0) {
            stopSelf();
            return;
        }
        Intent intent = new Intent(this, DetailSubjectActivity.class);
        Bundle bundle = new Bundle();
        bundle.putLong("id", id);
        intent.putExtras(bundle);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

        RemoteViews remoteViews = new RemoteViews(getPackageName(), R.layout.notification);

        subject = dbHelper.getSubject((int) id);
        millis = fiveMinutes + subject.getTime() - Calendar.getInstance().getTime().getTime();
        remoteViews.setTextViewText(R.id.textViewTimeNotify, subject.getTimeWithHourAndMinute());
        remoteViews.setTextViewText(R.id.textViewDateNotify, subject.getDateWithDateAndMonth());
        remoteViews.setTextViewText(R.id.textViewClassNameNotify, subject.getClassName());
        remoteViews.setTextViewText(R.id.textViewRoomNotify, subject.getRoom());

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_school_black_24dp)
                .setContentIntent(pendingIntent)
                .setCustomContentView(remoteViews)
                .setSound(null)
                .build();

        startForeground(1, notification);

        timer = new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long l) {
            }

            @Override
            public void onFinish() {
                stopSelf();
                cancel();
            }
        }.start();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dbHelper.close();
        startService(new Intent(this, NotifyService.class));
    }
}
