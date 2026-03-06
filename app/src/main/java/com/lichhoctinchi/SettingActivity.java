package com.lichhoctinchi;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.lichhoctinchi.SQLite.DbHelper;
import com.lichhoctinchi.Service.NotifyService;

public class SettingActivity extends AppCompatActivity {

    CheckBox checkBoxNotify;
    TextView textViewHelp, textViewAbout;
    DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        checkBoxNotify = findViewById(R.id.checkBoxNotify);
        textViewHelp = findViewById(R.id.buttonHelp);
        textViewAbout = findViewById(R.id.buttonAbout);

        dbHelper = new DbHelper(this);

        SharedPreferences setting = getSharedPreferences("Setting", MODE_PRIVATE);
        boolean b = setting.getBoolean("isNotify", false);
        checkBoxNotify.setChecked(b);

        checkBoxNotify.setOnCheckedChangeListener((compoundButton, b1) -> {
            if (b1) {
                clickStartService();
            } else {
                clickStopService();
            }
            setting.edit().putBoolean("isNotify", b1).commit();
        });
        textViewHelp.setOnClickListener(view -> {
            startActivity(new Intent(this, TutorialActivity.class));
        });

        textViewAbout.setOnClickListener(view -> {
            startActivity(new Intent(this, AboutActivity.class));
        });
    }

    private void clickStartService() {
        Intent intent = new Intent(this, NotifyService.class);
        startService(intent);
    }

    private void clickStopService() {
        Intent intent = new Intent(this, NotifyService.class);
        stopService(intent);
    }
}