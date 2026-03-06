package com.lichhoctinchi;

import static com.lichhoctinchi.GlobalLibrary.formatNumber;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.lichhoctinchi.Model.Subject;
import com.lichhoctinchi.SQLite.DbHelper;

import java.util.Calendar;

public class DetailSubjectActivity extends AppCompatActivity {

    TextView tv_days, tv_hours, tv_minutes, tv_seconds, full_date, tv_className, tv_creditClassName, tv_room, tv_lesson;

    CountDownTimer timer;
    long millis, d, h, m, s, id;

    DbHelper dbHelper;
    Subject subject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_subject);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tv_days = findViewById(R.id.tv_days);
        tv_hours = findViewById(R.id.tv_hours);
        tv_minutes = findViewById(R.id.tv_minutes);
        tv_seconds = findViewById(R.id.tv_seconds);
        full_date = findViewById(R.id.full_date);
        tv_className = findViewById(R.id.tv_className);
        tv_creditClassName = findViewById(R.id.tv_creditClassName);
        tv_room = findViewById(R.id.tv_room);
        tv_lesson = findViewById(R.id.tv_lesson);

        dbHelper = new DbHelper(this);
        Bundle bundle = getIntent().getExtras();
        id = bundle.getLong("id");
        subject = dbHelper.getSubject((int) id);

        d = h = m = s = 0;

        millis = subject.getTime() - Calendar.getInstance().getTime().getTime();

        if (millis > 0) {
            timer = new CountDownTimer(millis, 1000) {
                @Override
                public void onTick(long l) {
                    getTime(l);
                }

                @Override
                public void onFinish() {
                    cancel();
                }
            }.start();
        }

        full_date.setText(subject.getFullDate());
        tv_className.setText(subject.getClassName());
        tv_creditClassName.setText(subject.getCreditClassName());
        tv_room.setText(subject.getRoom());
        tv_lesson.setText(String.valueOf(subject.getLesson()));
    }

    private void getTime(long time) {
        long l = time;
        l /= 1000;
        s = l % 60;
        l /= 60;
        m = l % 60;
        l /= 60;
        h = l % 24;
        d = l / 24;

        tv_days.setText(formatNumber(d));
        tv_hours.setText(formatNumber(h));
        tv_minutes.setText(formatNumber(m));
        tv_seconds.setText(formatNumber(s));
    }
}