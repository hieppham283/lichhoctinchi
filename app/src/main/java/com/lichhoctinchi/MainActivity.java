package com.lichhoctinchi;

import static com.lichhoctinchi.GlobalLibrary.ADD_SUBJECT;
import static com.lichhoctinchi.GlobalLibrary.EDIT_SUBJECT;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.lichhoctinchi.Adapter.ListSubjectAdapter;
import com.lichhoctinchi.Model.Subject;
import com.lichhoctinchi.SQLite.DbHelper;
import com.lichhoctinchi.Service.NotifyService;

public class MainActivity extends AppCompatActivity {

    EditText editTextSearch;
    ListView listView;
    Switch switchViewAll;
    Button buttonDeleteAll;

    DbHelper dbHelper;
    ListSubjectAdapter adapter;

    long selectedID;
    boolean isNotify;

    SharedPreferences setting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DbHelper(this);

        editTextSearch = findViewById(R.id.editTextSearchSubject);
        listView = findViewById(R.id.listViewListSubject);
        switchViewAll = findViewById(R.id.switchViewAll);
        buttonDeleteAll = findViewById(R.id.buttonDeleteAll);

        setting = getSharedPreferences("Setting", MODE_PRIVATE);

        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                adapter.getFilter().filter(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        adapter = new ListSubjectAdapter(this, dbHelper.getAllSubject());
        listView.setAdapter(adapter);
        registerForContextMenu(listView);
        listView.setOnItemClickListener((adapterView, view, i, l) -> {
            Intent intent = new Intent(this, DetailSubjectActivity.class);
            Bundle bundle = new Bundle();
            Subject subject = (Subject) listView.getItemAtPosition(i);
            bundle.putLong("id", subject.getId());
            intent.putExtras(bundle);
            startActivity(intent);
        });

        listView.setOnItemLongClickListener((adapterView, view, i, l) -> {
            selectedID = ((Subject) listView.getItemAtPosition(i)).getId();
            return false;
        });

        switchViewAll.setOnCheckedChangeListener((compoundButton, b) -> {
            adapter.viewAll(b);
            adapter.getFilter().filter(editTextSearch.getText().toString());
        });

        buttonDeleteAll.setOnClickListener(view -> {
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
            alertDialogBuilder.setMessage(R.string.delete_all_subject).setCancelable(false)
                    .setPositiveButton(R.string.yes, (dialogInterface, i) -> {
                        dbHelper.deleteAllSubject();
                        adapter.setNewData(dbHelper.getAllSubject());
                        adapter.getFilter().filter(editTextSearch.getText().toString());

                        isNotify = setting.getBoolean("isNotify", false);
                        if (isNotify)
                            startService(new Intent(this, NotifyService.class));
                    })
                    .setNegativeButton(R.string.no, (dialogInterface, i) -> dialogInterface.cancel());

            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.setTitle(R.string.notification);
            alertDialog.show();
        });

        isNotify = setting.getBoolean("isNotify", false);
        if (isNotify)
            startService(new Intent(this, NotifyService.class));
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        adapter.setNewData(dbHelper.getAllSubject());
        adapter.getFilter().filter(editTextSearch.getText().toString());

        isNotify = setting.getBoolean("isNotify", false);
        if (isNotify)
            startService(new Intent(this, NotifyService.class));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = new MenuInflater(this);
        inflater.inflate(R.menu.menu_main, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menuItemAddSubject:
                Intent intent = new Intent(this, AddSubjectActivity.class);
                startActivityForResult(intent, ADD_SUBJECT);
                break;
            case R.id.menuItemImportSubject:
                intent = new Intent(this, ImportSubjectActivity.class);
                startActivity(intent);
                break;
            case R.id.menuItemSetting:
                intent = new Intent(this, SettingActivity.class);
                startActivity(intent);
                break;
            default:
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        MenuInflater inflater = new MenuInflater(this);
        inflater.inflate(R.menu.menu_item, menu);
        super.onCreateContextMenu(menu, v, menuInfo);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menuItemEdit:
                Intent intent = new Intent(this, AddSubjectActivity.class);
                intent.putExtra("Edit", selectedID);
                startActivityForResult(intent, EDIT_SUBJECT);
                break;
            case R.id.menuItemDelete:
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(MainActivity.this);
                alertDialogBuilder.setMessage(R.string.delete_subject).setCancelable(false)
                        .setPositiveButton(R.string.yes, (dialogInterface, i) -> {
                            dbHelper.deleteSubject((int) selectedID);
                            adapter.setNewData(dbHelper.getAllSubject());
                            adapter.getFilter().filter(editTextSearch.getText().toString());

                            isNotify = setting.getBoolean("isNotify", false);
                            if (isNotify)
                                startService(new Intent(this, NotifyService.class));
                        })
                        .setNegativeButton(R.string.no, (dialogInterface, i) -> dialogInterface.cancel());

                AlertDialog alertDialog = alertDialogBuilder.create();
                alertDialog.setTitle(R.string.notification);
                alertDialog.show();
                break;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == 0) {
            return;
        }

        Bundle bundle = data.getExtras();
        String className = bundle.getString("className");
        String creditClassName = bundle.getString("creditClassName");
        String room = bundle.getString("room");
        int dOW = bundle.getInt("dOW");
        int lesson = bundle.getInt("lesson");
        String[] date1 = bundle.getString("date1").split("/");
        String[] date2 = bundle.getString("date2").split("/");

        if (requestCode == EDIT_SUBJECT && resultCode == EDIT_SUBJECT) {
            dbHelper.deleteSubject((int) selectedID);
        }

        dbHelper.addSubjects(className, creditClassName, room, dOW, lesson, date1, date2);
        adapter.setNewData(dbHelper.getAllSubject());
        adapter.getFilter().filter(editTextSearch.getText().toString());

        isNotify = setting.getBoolean("isNotify", false);
        if (isNotify)
            startService(new Intent(this, NotifyService.class));
    }
}