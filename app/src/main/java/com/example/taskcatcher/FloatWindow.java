package com.example.taskcatcher;

import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.Toast;

/**
 * 简易悬浮窗：右中间出现一个可点击的抢单按钮
 */
public final class FloatWindow {

    private static View sView;

    public static void show(Context ctx) {
        if (sView != null) return; // 已显示

        WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        int flag = (Build.VERSION.SDK_INT >= 26)
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                flag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        lp.y = 0;

        sView = LayoutInflater.from(ctx).inflate(R.layout.float_button, null);
        ImageView btn = sView.findViewById(R.id.btn_float);
        btn.setOnClickListener(v -> {
            launchTarget(ctx);
            dismiss(ctx);
        });

        wm.addView(sView, lp);
    }

    public static void dismiss(Context ctx) {
        if (sView == null) return;
        WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        wm.removeView(sView);
        sView = null;
    }

    private static void launchTarget(Context ctx) {
        Intent launch = ctx.getPackageManager()
                .getLaunchIntentForPackage(Const.TARGET_PKG);
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(launch);
        } else {
            Toast.makeText(ctx, "未安装目标 App，已返回通知栏", Toast.LENGTH_LONG).show();
            // 打开通知栏给用户自己点
            ctx.sendBroadcast(new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)); // 先收起
            ctx.sendBroadcast(new Intent("android.intent.action.OPEN_NOTIFICATION_SHADE"));
        }
    }
}
