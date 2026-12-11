package com.zebra.scannercontrol.app.viewmodels;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;

import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.models.AboutUiState;

public class AboutViewModel extends AndroidViewModel {
	private static final String TAG = AboutViewModel.class.getSimpleName();

	@NonNull
	private AboutUiState aboutUiState = loadAboutUiState();

	public AboutViewModel(@NonNull android.app.Application application) {
		super(application);
	}

	@NonNull
	public AboutUiState getAboutUiState() {
        return aboutUiState;
	}

	@NonNull
	private AboutUiState loadAboutUiState() {
		try {
			PackageInfo packageInfo = getPackageInfo();
			return new AboutUiState(
					getApplication().getString(R.string.app_name),
					String.valueOf(packageInfo.versionName),
					AppStateManager.sdkHandler.dcssdkGetVersion());
		} catch (PackageManager.NameNotFoundException e) {
			Log.e(TAG, "Unable to read app version information", e);
			return null;
		}
	}

	@NonNull
	private PackageInfo getPackageInfo() throws PackageManager.NameNotFoundException {
		PackageManager packageManager = getApplication().getPackageManager();
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			return packageManager.getPackageInfo(getApplication().getPackageName(), PackageManager.PackageInfoFlags.of(0));
		}
		return packageManager.getPackageInfo(getApplication().getPackageName(), 0);
	}
}

