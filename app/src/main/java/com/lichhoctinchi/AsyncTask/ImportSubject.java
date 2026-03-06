package com.lichhoctinchi.AsyncTask;

import android.os.AsyncTask;

import com.lichhoctinchi.ImportSubjectActivity;
import com.lichhoctinchi.Model.Subject;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.HashMap;
import java.util.Map;

public class ImportSubject extends AsyncTask<String, Subject, Integer> {

    String className, creditClassName, room;
    int dOW, lesson;
    String[] date1, date2;

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }

    @Override
    protected Integer doInBackground(String... strings) {
        try {
            Element tBody = Jsoup.parse(strings[0]).select("#gridRegistered>tbody").first();
            if (tBody == null) {
                return -1;
            }

            Elements table = tBody.select("tr");
            for (int i = 1; i < table.size() - 1; i++) {
                Elements subject = table.get(i).select("td");
                className = subject.get(1).text().trim();
                creditClassName = subject.get(2).text().trim();
                String dateStr = subject.get(3).text().trim();
                String roomStr = subject.get(4).text().trim();

                if (!roomStr.equalsIgnoreCase("")) {
                    Map<String, String> mapRoom = new HashMap<>();
                    Elements elementsRoom;
                    if (roomStr.contains("(")) {
                        elementsRoom = subject.get(4).select("b");
                        String RoomNumber, Room;
                        for (int i2 = 0; i2 < elementsRoom.size(); i2++) {
                            Room = roomStr.split("\\(")[i2 + 1].split("\\)")[1].trim();
                            RoomNumber = elementsRoom.get(i2).text().trim();
                            if (RoomNumber.length() > 3) {
                                mapRoom.put("(" + RoomNumber.substring(1, 2) + ")", Room);
                                mapRoom.put("(" + RoomNumber.substring(3, 4) + ")", Room);
                            } else {
                                mapRoom.put(RoomNumber, Room);
                            }
                        }
                    }

                    String[] dateList = dateStr.split("Từ");
                    for (int j = 1; j < dateList.length; j++) {
                        String[] dateTime = dateList[j].split(":");
                        String[] date = dateTime[0].split("đến");
                        date1 = date[0].trim().split("/");
                        date2 = date[1].trim().split("/");
                        String[] time = dateTime[1].split("Thứ");
                        if (!time[0].contains(",")) {
                            room = roomStr;
                        }
                        for (String s : time) {
                            if (s.contains(",")) {
                                dOW = Integer.parseInt(s.trim().split(" ")[0]) - 1;
                                lesson = getLesson(s.trim().split(" ")[2].split(",")[0]);
                                ImportSubjectActivity.dbHelper.addSubjects(className, creditClassName, room, dOW, lesson, date1, date2);
                            } else {
                                if (roomStr.contains("(")) {
                                    String roomNumber = s.trim();
                                    room = mapRoom.get(roomNumber);
                                }
                            }
                        }
                    }
                }
            }
            return 1;
        } catch (NullPointerException e) {
            e.printStackTrace();
            return -1;
        } catch (NumberFormatException e2) {
            e2.printStackTrace();
            return 0;
        }
    }

    private int getLesson(String str) {
        int i = Integer.parseInt(str);
        switch (i) {
            case 1:
                return 0;
            case 4:
                return 1;
            case 7:
                return 2;
            case 10:
                return 3;
            default:
                return 4;
        }
    }

    @Override
    protected void onProgressUpdate(Subject... values) {
        super.onProgressUpdate(values);
    }

    @Override
    protected void onPostExecute(Integer integer) {
        super.onPostExecute(integer);
        ImportSubjectActivity.status = integer;
    }
}
