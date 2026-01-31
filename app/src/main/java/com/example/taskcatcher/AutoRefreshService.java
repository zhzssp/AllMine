package com.example.taskcatcher;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

/**
 * 无障碍服务：定期在目标 App 主界面执行下拉手势以刷新任务列表
 */
public class AutoRefreshService extends AccessibilityService {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refresher = new Runnable() {
        @Override public void run() {
            performSwipeIfNeeded();
            handler.postDelayed(this, Const.REFRESH_INTERVAL_MS);
        }
    };

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        handler.postDelayed(refresher, Const.REFRESH_INTERVAL_MS);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // 不需要处理具体事件
    }

    @Override
    public void onInterrupt() {
        handler.removeCallbacks(refresher);
    }

    private void performSwipeIfNeeded() {
        if (getRootInActiveWindow() == null) return;
        // 仅在目标 App 前台时才下拉
        if (!Const.TARGET_PKG.equals(getRootInActiveWindow().getPackageName())) return;

        DisplayMetrics dm = new DisplayMetrics();
        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        wm.getDefaultDisplay().getRealMetrics(dm);
        int centerX = dm.widthPixels / 2;
        int startY = (int) (dm.heightPixels * 0.2f);
        int endY = (int) (dm.heightPixels * 0.8f);

        Path path = new Path();
        path.moveTo(centerX, startY);
        path.lineTo(centerX, endY);

        GestureDescription.StrokeDescription stroke = new GestureDescription.StrokeDescription(path, 0, 400);
        GestureDescription gesture = new GestureDescription.Builder().addStroke(stroke).build();
        dispatchGesture(gesture, null, null);
    }
}