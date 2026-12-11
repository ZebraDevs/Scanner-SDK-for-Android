package com.zebra.scannercontrol.app.service.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;

import com.zebra.scannercontrol.app.viewmodels.NotificationsReceiverViewModel;

/**
 * BroadcastReceiver that handles Scanner events when the app is running in the background.
 * Posts a notification for each received scanner event and routes the user to the correct activity on tap.
 */
public class NotificationsReceiver extends BroadcastReceiver {

    public static final int DEFAULT_NOTIFICATION_ID = 1;

    private final NotificationsReceiverViewModel viewModel = new NotificationsReceiverViewModel();

    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        viewModel.handleNotification(context, intent);
    }
}