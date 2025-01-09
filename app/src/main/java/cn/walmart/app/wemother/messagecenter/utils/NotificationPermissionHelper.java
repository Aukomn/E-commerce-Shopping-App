package cn.walmart.app.wemother.messagecenter.utils;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import androidx.core.app.NotificationManagerCompat;

/**
 * @author j0d0pdy
 */
public class NotificationPermissionHelper {
    private final Context context;

    public NotificationPermissionHelper(Context context) {
        this.context = context;
    }

    /**
     * Check if the app has notification permission
     * @return true if notification permission is granted, false otherwise
     */
    public boolean hasNotificationPermission() {
        // For Android 13 (API 33) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            NotificationManager notificationManager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            return notificationManager.areNotificationsEnabled();
        }
        // For Android 4.4 (API 19) through Android 12.1 (API 32)
        else {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
            return notificationManager.areNotificationsEnabled();
        }
    }

    /**
     * Open notification settings for the app
     */
    public void openNotificationSettings() {
        try {
            // For Android 8 (API 26) and above
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.getPackageName());
                context.startActivity(intent);
            }
            // For Android 5-7 (API 21-25)
            else {
                Intent intent = new Intent()
                        .setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                        .addCategory(Intent.CATEGORY_DEFAULT)
                        .setData(android.net.Uri.parse("package:" + context.getPackageName()));
                context.startActivity(intent);
            }
        } catch (Exception e) {
            // Fallback for any unexpected issues
            Intent intent = new Intent(Settings.ACTION_SETTINGS);
            context.startActivity(intent);
        }
    }

    /**
     * Request notification permission for Android 13 and above
     * @param activity Current activity
     */
    public void requestNotificationPermission(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.requestPermissions(
                    new String[]{"android.permission.POST_NOTIFICATIONS"},
                    100  // Use your own request code
            );
        }
    }
}
