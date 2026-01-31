package com.example.taskcatcher;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

/**
 * 监听系统通知；发现目标后触发提醒 + 悬浮按钮
 */
public class TaskNotifListener extends NotificationListenerService {

    private static final String TAG = "TaskNotifListener";
    private static final String CH_ID = "alert";

    @Override
    public void onCreate() {
        super.onCreate();
        createAlertChannel(); // 创建高优先级通知渠道
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (!isTargetNotification(sbn)) return;

        // 1) 播放自定义超响提示音
        AlarmHelper.playAlarm(this);

        // 2) 显示悬浮窗按钮
        FloatWindow.show(this);
    }

    /* ---------------- 工具方法 ---------------- */

    private boolean isTargetNotification(StatusBarNotification sbn) {
        // 过滤包名
        if (!Const.TARGET_PKG.equals(sbn.getPackageName())) return false;
        // 过滤关键词
        Notification n = sbn.getNotification();
        CharSequence text = n.extras.getCharSequence(Notification.EXTRA_TEXT, "");
        for (String k : Const.KEYWORDS) {
            if (text != null && text.toString().contains(k)) {
                Log.d(TAG, "命中目标通知: " + text);
                return true;
            }
        }
        return false;
    }

    private void createAlertChannel() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm.getNotificationChannel(CH_ID) != null) return;

        NotificationChannel ch = new NotificationChannel(
                CH_ID, "任务提醒", NotificationManager.IMPORTANCE_HIGH);
        ch.enableVibration(true);
        nm.createNotificationChannel(ch);
    }
}
