package com.lichhoctinchi.Adapter;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.lichhoctinchi.R;
import com.lichhoctinchi.Model.Subject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;

public class ListSubjectAdapter extends BaseAdapter implements Filterable {

    private final Activity activity;
    private ArrayList<Subject> allSubject;
    private ArrayList<Subject> validSubject;
    private ArrayList<Subject> filterSubject;

    private boolean viewAll;

    public ListSubjectAdapter(Activity activity, ArrayList<Subject> arrayListSubject) {
        this.activity = activity;
        this.allSubject = arrayListSubject;
        sortListSubject();
        this.validSubject = getValidSubject();

        this.filterSubject = this.validSubject;
        viewAll = false;
    }

    @Override
    public int getCount() {
        return validSubject.size();
    }

    @Override
    public Object getItem(int i) {
        return validSubject.get(i);
    }

    @Override
    public long getItemId(int i) {
        return validSubject.get(i).getId();
    }

    @SuppressLint({"ViewHolder", "InflateParams"})
    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        LayoutInflater inflater = activity.getLayoutInflater();

        view = inflater.inflate(R.layout.list_subject, null);

        TextView date = view.findViewById(R.id.textViewDate);
        TextView time = view.findViewById(R.id.textViewTime);
        TextView className = view.findViewById(R.id.textViewClassName);
        TextView room = view.findViewById(R.id.textViewRoom);

        Subject subject = validSubject.get(i);

        date.setText(subject.getFullDate());
        time.setText(subject.getTimeWithHourAndMinute());
        className.setText(subject.getClassName());
        room.setText(subject.getRoom());
        view.setTag(subject.getId());

        return view;
    }

    public void setNewData(ArrayList<Subject> arrayListSubject) {
        this.allSubject = arrayListSubject;
        sortListSubject();
        validSubject = viewAll ? allSubject : getValidSubject();

        filterSubject = validSubject;
    }

    private ArrayList<Subject> getValidSubject() {
        ArrayList<Subject> arrayList = new ArrayList<>();
        for (Subject s : allSubject) {
            if (s.getTime() > Calendar.getInstance().getTime().getTime()) {
                arrayList.add(s);
            }
        }
        return arrayList;
    }

    private void sortListSubject() {
        Collections.sort(allSubject, (subject, t1) -> {
            if (subject.getTime() < t1.getTime()) {
                return -1;
            } else if (subject.getTime() > t1.getTime()) {
                return 1;
            }
            return 0;
        });
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                FilterResults fr = new FilterResults();

                if (charSequence == null || charSequence.length() == 0) {
                    fr.count = filterSubject.size();
                    fr.values = filterSubject;
                } else {
                    ArrayList<Subject> newData = new ArrayList<>();

                    for (Subject s : filterSubject) {
                        if (s.getClassName().toLowerCase().contains(charSequence.toString().toLowerCase())) {
                            newData.add(s);
                        }
                    }
                    fr.count = newData.size();
                    fr.values = newData;
                }
                return fr;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                validSubject = new ArrayList<>((ArrayList<Subject>) filterResults.values);
                notifyDataSetChanged();
            }
        };
    }

    public void viewAll(boolean b) {
        viewAll = b;
        if (b) {
            validSubject = allSubject;
        } else {
            this.validSubject = getValidSubject();
        }
        sortListSubject();
        filterSubject = validSubject;
    }
}
