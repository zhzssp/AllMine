package com.example.taskcatcher;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.Toast;

/**
 * 仅用于申请通知监听和悬浮窗权限
 */
public class MainActivity extends Activity {

    private static final int REQ_OVERLAY = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnPerm = findViewById(R.id.btn_permission);
        btnPerm.setOnClickListener(v -> requestPermissionsFlow());
    }

    private void requestPermissionsFlow() {
        // 1) 通知监听 – 引导到系统设置
        String enabledListeners = Settings.Secure.getString(getContentResolver(),
                "enabled_notification_listeners");
        if (enabledListeners == null || !enabledListeners.contains(getPackageName())) {
            startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            Toast.makeText(this, "请在列表中勾选本应用", Toast.LENGTH_LONG).show();
            return;
        }

        // 2) 悬浮窗
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_OVERLAY);
            return;
        }

        Toast.makeText(this, "所有关键权限已就绪！", Toast.LENGTH_SHORT).show();
    }
}
