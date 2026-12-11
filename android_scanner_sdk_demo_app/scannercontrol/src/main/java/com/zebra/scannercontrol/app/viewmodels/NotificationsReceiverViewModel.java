package com.zebra.scannercontrol.app.viewmodels;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.ui.activities.ActiveScannerActivity;
import com.zebra.scannercontrol.app.ui.activities.HomeActivity;
import com.zebra.scannercontrol.app.ui.activities.ScannersActivity;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.service.receivers.NotificationsReceiver;

public class NotificationsReceiverViewModel extends ViewModel {

    public void handleNotification(@NonNull Context context, @NonNull Intent intent) {
        final NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager == null) return;

        final int notificationType = intent.getIntExtra(Constants.NOTIFICATIONS_TYPE, 0);
        final Intent resultIntent = buildResultIntent(context, notificationType);

        applyScannerExtras(resultIntent);
        resultIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        final PendingIntent resultPendingIntent = buildPendingIntent(context, resultIntent);

        // TODO: Add support for stacked notifications (multiple scanner events in background)
        final NotificationCompat.Builder notificationBuilder =
                new NotificationCompat.Builder(context)
                        .setSmallIcon(R.drawable.ic_app_white)
                        .setContentTitle("Scanner Control")
                        .setAutoCancel(true)
                        .setContentText(intent.getStringExtra(Constants.NOTIFICATIONS_TEXT))
                        .setContentIntent(resultPendingIntent);

        notificationManager.notify(
                intent.getIntExtra(Constants.NOTIFICATIONS_ID, NotificationsReceiver.DEFAULT_NOTIFICATION_ID),
                notificationBuilder.build());
    }

    @NonNull
    private Intent buildResultIntent(@NonNull Context context, int notificationType) {
        switch (notificationType) {
            case Constants.BARCODE_RECEIVED:
                return new Intent(context, ActiveScannerActivity.class)
                        .putExtra(Constants.SHOW_BARCODE_VIEW, true);

            case Constants.SESSION_ESTABLISHED:
                return new Intent(context, ActiveScannerActivity.class)
                        .putExtra(Constants.SHOW_BARCODE_VIEW, false);

            case Constants.SESSION_TERMINATED:
            case Constants.SCANNER_APPEARED:
            case Constants.SCANNER_DISAPPEARED:
                return new Intent(context, HomeActivity.class);

            default:
                return new Intent(context, ScannersActivity.class);
        }
    }

    private void applyScannerExtras(@NonNull Intent resultIntent) {
        resultIntent.putExtra(Constants.SCANNER_NAME, AppStateManager.getInstance().getScannerState().getCurrentScannerName());
        resultIntent.putExtra(Constants.SCANNER_ADDRESS, AppStateManager.getInstance().getScannerState().getCurrentScannerAddress());
        resultIntent.putExtra(Constants.SCANNER_ID, AppStateManager.getInstance().getScannerState().getCurrentScannerId());
        resultIntent.putExtra(Constants.AUTO_RECONNECTION, AppStateManager.getInstance().getScannerState().getCurrentAutoReconnectionState());
    }

    @NonNull
    private PendingIntent buildPendingIntent(@NonNull Context context, @NonNull Intent resultIntent) {
        final TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
        stackBuilder.addNextIntentWithParentStack(resultIntent);
        return stackBuilder.getPendingIntent(
                0, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}