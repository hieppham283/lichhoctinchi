package com.lichhoctinchi;

import static com.lichhoctinchi.GlobalLibrary.ADD_SUBJECT;
import static com.lichhoctinchi.GlobalLibrary.EDIT_SUBJECT;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.lichhoctinchi.Model.Subject;
import com.lichhoctinchi.SQLite.DbHelper;

import java.util.Calendar;
import java.util.Date;

public class AddSubjectActivity extends AppCompatActivity {

    TextInputEditText editTextClassName, editTextCreditClassName, editTextRoom;
    Spinner spinnerDOW, spinnerLesson;
    TextView btn_calendar1, btn_calendar2;
    Button buttonAddSubject;

    Calendar calendar;
    String date;
    int year, month, day, year2, month2, day2;

    long id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        editTextClassName = findViewById(R.id.editTextClassName);
        editTextCreditClassName = findViewById(R.id.editTextCreditClassName);
        editTextRoom = findViewById(R.id.editTextRoom);
        spinnerDOW = findViewById(R.id.spinnerDOW);
        spinnerLesson = findViewById(R.id.spinnerLesson);
        btn_calendar1 = findViewById(R.id.btn_calendar1);
        btn_calendar2 = findViewById(R.id.btn_calendar2);
        buttonAddSubject = findViewById(R.id.buttonAddSubject);

        calendar = Calendar.getInstance();
        id = 0;
        try {
            id = getIntent().getExtras().getLong("Edit");
            DbHelper dbHelper = new DbHelper(this);
            Subject subject = dbHelper.getSubject((int) id);

            Date d = new Date();
            d.setTime(subject.getTime());

            calendar.setTime(d);

            editTextClassName.setText(subject.getClassName());
            editTextCreditClassName.setText(subject.getCreditClassName());
            editTextRoom.setText(subject.getRoom());
            spinnerDOW.setSelection(d.getDay());
            spinnerLesson.setSelection(subject.getLesson() - 1);

            buttonAddSubject.setText(R.string.save);
        } catch (NullPointerException nPE) {
            Log.e(String.valueOf(R.string.error_add_subject), nPE.toString());
        }
        year = year2 = calendar.get(Calendar.YEAR);
        month = month2 = calendar.get(Calendar.MONTH);
        day = day2 = calendar.get(Calendar.DAY_OF_MONTH);
        date = day + "/" + (month + 1) + "/" + year;
        btn_calendar1.setText(date);
        btn_calendar2.setText(date);

        btn_calendar1.setOnClickListener(view -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (datePicker, i, i1, i2) -> {
                day = i2;
                month = i1;
                year = i;
                date = day + "/" + (month + 1) + "/" + year;
                btn_calendar1.setText(date);
            }, year, month, day);
            datePickerDialog.show();
        });

        btn_calendar2.setOnClickListener(view -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (datePicker, i, i1, i2) -> {
                day2 = i2;
                month2 = i1;
                year2 = i;
                date = day2 + "/" + (month2 + 1) + "/" + year2;
                btn_calendar2.setText(date);
            }, year2, month2, day2);
            datePickerDialog.show();
        });

        buttonAddSubject.setOnClickListener(view -> {
            if (editTextClassName.getText().toString().compareTo("") == 0) {
                Toast.makeText(getBaseContext(), R.string.validation_class_name, Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent();
                Bundle bundle = new Bundle();
                bundle.putString("className", editTextClassName.getText().toString());
                bundle.putString("creditClassName", editTextCreditClassName.getText().toString());
                bundle.putString("room", editTextRoom.getText().toString());
                bundle.putInt("dOW", spinnerDOW.getSelectedItemPosition());
                bundle.putInt("lesson", spinnerLesson.getSelectedItemPosition());
                bundle.putString("date1", btn_calendar1.getText().toString());
                bundle.putString("date2", btn_calendar2.getText().toString());
                intent.putExtras(bundle);
                if (id != 0) {
                    setResult(EDIT_SUBJECT, intent);
                } else {
                    setResult(ADD_SUBJECT, intent);
                }
                Back(view);
            }
        });
    }

    public void Back(View v) {
        finish();
    }
}