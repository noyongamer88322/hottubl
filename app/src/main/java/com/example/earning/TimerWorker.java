package com.example.earning;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.util.concurrent.ListenableFuture;


public class TimerWorker extends Worker {


    public TimerWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Override
    public Result doWork() {
        SharedPreferences prefs = getApplicationContext().getSharedPreferences("TimerPrefs", Context.MODE_PRIVATE);
        long endTime = prefs.getLong("endTime", 0);

        while (System.currentTimeMillis() < endTime) {
            try {
                Thread.sleep(10000);  // Wait for 1 second
            } catch (InterruptedException e) {
                e.printStackTrace();
                return Result.failure();
            }
        }

        // Timer finished, send a broadcast to notify UI
        Intent intent = new Intent("TIMER_FINISHED");
        getApplicationContext().sendBroadcast(intent);

        // Update SharedPreferences
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("isTimerRunning", false);
        editor.apply();

        return Result.success();
    }

}
