package com.zebra.scannercontrol.app.viewmodels;

import android.content.res.Configuration;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.DCSScannerInfo;
import com.zebra.scannercontrol.app.models.FindCabledScannerUiState;

import java.util.ArrayList;
import java.util.List;

public class FindCabledScannerViewModel extends ViewModel {
	@NonNull
	private FindCabledScannerUiState uiState = new FindCabledScannerUiState(new ArrayList<>());

	@NonNull
	public FindCabledScannerUiState getUiState() {
        return uiState;
	}

	public void refreshSnapiList(@NonNull List<DCSScannerInfo> scanners) {
		ArrayList<DCSScannerInfo> snapiScanners = new ArrayList<>();
		for (DCSScannerInfo device : scanners) {
			if (device.getConnectionType() == DCSSDKDefs.DCSSDK_CONN_TYPES.DCSSDK_CONNTYPE_USB_SNAPI) {
				snapiScanners.add(device);
			}
		}
		uiState = getUiState().withSnapiScanners(snapiScanners);
	}

	public boolean hasNoSnapiScanners() {
		return getUiState().getSnapiScanners().isEmpty();
	}

	public boolean hasMultipleSnapiScanners() {
		return getUiState().getSnapiScanners().size() > 1;
	}

	@Nullable
	public DCSScannerInfo getSingleSnapiScanner() {
		ArrayList<DCSScannerInfo> snapiScanners = getUiState().getSnapiScanners();
		return snapiScanners.size() == 1 ? snapiScanners.get(0) : null;
	}

	public boolean shouldNavigateToActiveScanner(@Nullable DCSScannerInfo scannerInfo) {
		return scannerInfo != null && scannerInfo.isActive();
	}

	@NonNull
	public BarcodeSize calculateBarcodeSize(int screenWidth, int orientation, double deviceScreenSize) {
		int width = screenWidth * 9 / 10;
		int height = width / 3;
		if (deviceScreenSize > 6) {
			if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
				width = screenWidth / 2;
			} else {
				width = screenWidth * 2 / 3;
			}
			height = width / 3;
		}
		return new BarcodeSize(width, height);
	}

	public boolean isConnectionSuccessful(@NonNull DCSSDKDefs.DCSSDK_RESULT result) {
		return result == DCSSDKDefs.DCSSDK_RESULT.DCSSDK_RESULT_SUCCESS;
	}

	public boolean shouldFinishWhenBackgrounded(boolean isInBackgroundMode) {
		return isInBackgroundMode;
	}

	public boolean shouldHandleNavigateUp(int menuItemId) {
		return menuItemId == android.R.id.home;
	}

	public boolean shouldOpenActiveScannerOnBack(boolean anyScannerConnectedStatus) {
		return anyScannerConnectedStatus;
	}

	public static class BarcodeSize {
		private final int width;
		private final int height;

		public BarcodeSize(int width, int height) {
			this.width = width;
			this.height = height;
		}

		public int getWidth() {
			return width;
		}

		public int getHeight() {
			return height;
		}
	}
}

