package com.example.proyecto.utils;

import android.os.Handler;
import android.os.Looper;

public class SearchDebouncer {
    private static final long DEFAULT_DELAY = 500L;
    private Handler handler;
    private Runnable searchRunnable;
    private long delayMillis;

    public interface SearchListener {
        void onSearch(String query);
    }

    public SearchDebouncer(long delayMillis) {
        this.delayMillis = delayMillis;
        this.handler = new Handler(Looper.getMainLooper());
    }

    public SearchDebouncer() {
        this(DEFAULT_DELAY);
    }

    public void search(String query, SearchListener listener) {
        if (searchRunnable != null) {
            handler.removeCallbacks(searchRunnable);
        }

        searchRunnable = () -> listener.onSearch(query);
        handler.postDelayed(searchRunnable, delayMillis);
    }

    public void cancel() {
        if (searchRunnable != null) {
            handler.removeCallbacks(searchRunnable);
        }
    }
}
