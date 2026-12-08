package com.studybloom.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONObject;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent == null ||
            !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        android.content.SharedPreferences prefs =
            context.getSharedPreferences("studybloom", Context.MODE_PRIVATE);

        try {
            JSONArray tasks = new JSONArray(
                prefs.getString("tasks", "[]")
            );

            for (int i = 0; i < tasks.length(); i++) {

                JSONObject task = tasks.optJSONObject(i);

                if (task == null || task.optBoolean("done")) {
                    continue;
                }

                int id = task.optInt("id", -1);
                long reminderTime = task.optLong("reminderTime", 0);
                String title = task.optString("title");

                if (id != -1 &&
                    reminderTime > System.currentTimeMillis()) {

                    AlarmScheduler.schedule(
                        context,
                        id,
                        reminderTime,
                        title
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
