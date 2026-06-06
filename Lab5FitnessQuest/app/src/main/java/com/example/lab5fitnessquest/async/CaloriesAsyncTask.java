package com.example.lab5fitnessquest.async;

import android.os.AsyncTask;
import android.util.Log;
import java.lang.ref.WeakReference;

/**
 * AsyncTask for calculating calories and points from steps.
 * Note: AsyncTask is deprecated, used here for educational purposes in Lab 5.
 */
public class CaloriesAsyncTask extends AsyncTask<Integer, Integer, CaloriesAsyncTask.Result> {
    private static final String TAG = "Lab5_AsyncTask";

    public interface OnResultListener {
        void onResult(Result result);
    }

    private final WeakReference<OnResultListener> listenerRef;

    public CaloriesAsyncTask(OnResultListener listener) {
        this.listenerRef = new WeakReference<>(listener);
    }

    public static class Result {
        public final double calories;
        public final int points;

        public Result(double calories, int points) {
            this.calories = calories;
            this.points = points;
        }
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        Log.d(TAG, "onPreExecute: Starting calorie calculation...");
    }

    @Override
    protected Result doInBackground(Integer... params) {
        int steps = params[0];
        Log.d(TAG, "doInBackground: Calculating for " + steps + " steps");
        
        // Simulate some background work
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        double calories = steps * 0.04;
        int points = steps / 100;

        publishProgress(50); // Just for demo

        return new Result(calories, points);
    }

    @Override
    protected void onProgressUpdate(Integer... values) {
        super.onProgressUpdate(values);
        Log.d(TAG, "onProgressUpdate: Progress " + values[0] + "%");
    }

    @Override
    protected void onPostExecute(Result result) {
        super.onPostExecute(result);
        Log.d(TAG, "onPostExecute: Calculation complete. Calories: " + result.calories + ", Points: " + result.points);
        OnResultListener listener = listenerRef.get();
        if (listener != null) {
            listener.onResult(result);
        }
    }
}
