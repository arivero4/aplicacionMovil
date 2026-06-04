package com.example.proyecto.utils;

import android.app.Activity;
import com.example.proyecto.R;

public class AnimationUtils {

    public static void slideInRightOut(Activity activity) {
        activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    public static void slideInLeftOut(Activity activity) {
        activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    public static void slideInRight(Activity activity) {
        activity.overridePendingTransition(R.anim.slide_in_right, android.R.anim.fade_out);
    }

    public static void slideOutLeft(Activity activity) {
        activity.overridePendingTransition(android.R.anim.fade_in, R.anim.slide_out_left);
    }

    public static void fadeInOut(Activity activity) {
        activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public static void fadeOut(Activity activity) {
        activity.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
