package com.zebra.scannercontrol.app.viewmodels;

import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_BEEPER_VOLUME;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_FREQ_HIGH;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_FREQ_LOW;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_FREQ_MEDIUM;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_VOLUME_HIGH;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_VOLUME_LOW;
import static com.zebra.scannercontrol.RMDAttributes.RMD_ATTR_VALUE_BEEPER_VOLUME_MEDIUM;
import static com.zebra.scannercontrol.app.helpers.Constants.INVALID_SCANNER_ID;

import android.content.Intent;
import android.util.Log;
import android.util.Xml;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.zebra.scannercontrol.RMDAttributes;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.BeeperSettingsUiState;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;

public class BeeperSettingsViewModel extends ViewModel {
	private static final String TAG = BeeperSettingsViewModel.class.getSimpleName();
	private static final int UNSELECTED_ATTRIBUTE_VALUE = -1;

	@NonNull
	private BeeperSettingsUiState uiState = new BeeperSettingsUiState(INVALID_SCANNER_ID, false, UNSELECTED_ATTRIBUTE_VALUE, UNSELECTED_ATTRIBUTE_VALUE);

	public void loadScannerInfo(@Nullable Intent intent) {
		if (intent == null) {
			return;
		}
		uiState = getUiState().withScannerId(intent.getIntExtra(Constants.SCANNER_ID, INVALID_SCANNER_ID));
	}

	@NonNull
	public BeeperSettingsUiState getUiState() {
        return uiState;
	}

	public int getScannerId() {
		return getUiState().getScannerId();
	}

	@NonNull
	public String createFetchInXml() {
		return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list>"
				+ RMD_ATTR_BEEPER_VOLUME + "," + RMDAttributes.RMD_ATTR_BEEPER_FREQUENCY
				+ "</attrib_list></arg-xml></cmdArgs></inArgs>";
	}

	@NonNull
	public String createSetInXml(int attribId, int attribValue) {
		return "<inArgs><scannerID>" + getScannerId() + "</scannerID><cmdArgs><arg-xml><attrib_list><attribute><id>"
				+ attribId + "</id><datatype>B</datatype><value>" + attribValue
				+ "</value></attribute></attrib_list></arg-xml></cmdArgs></inArgs>";
	}

	public boolean areSettingsFetched() {
		return getUiState().isSettingsFetched();
	}

	public boolean isSelectionAlreadyActive(int viewId) {
		BeeperSettingsUiState currentUiState = getUiState();
		if (viewId == R.id.lowVolume) {
			return currentUiState.getBeeperVolumeValue() == RMD_ATTR_VALUE_BEEPER_VOLUME_LOW;
		} else if (viewId == R.id.mediumVolume) {
			return currentUiState.getBeeperVolumeValue() == RMD_ATTR_VALUE_BEEPER_VOLUME_MEDIUM;
		} else if (viewId == R.id.highVolume) {
			return currentUiState.getBeeperVolumeValue() == RMD_ATTR_VALUE_BEEPER_VOLUME_HIGH;
		} else if (viewId == R.id.lowFrequency) {
			return currentUiState.getBeeperFrequencyValue() == RMD_ATTR_VALUE_BEEPER_FREQ_LOW;
		} else if (viewId == R.id.mediumFrequency) {
			return currentUiState.getBeeperFrequencyValue() == RMD_ATTR_VALUE_BEEPER_FREQ_MEDIUM;
		} else if (viewId == R.id.highFrequency) {
			return currentUiState.getBeeperFrequencyValue() == RMD_ATTR_VALUE_BEEPER_FREQ_HIGH;
		}
		return false;
	}

	@NonNull
	public SelectionResult selectOption(int viewId) {
		int attribId = INVALID_SCANNER_ID;
		int attribValue = INVALID_SCANNER_ID;
		BeeperSettingsUiState currentUiState = getUiState();
		if (viewId == R.id.lowVolume) {
			uiState = currentUiState.withBeeperVolumeValue(RMD_ATTR_VALUE_BEEPER_VOLUME_LOW);
			attribId = RMD_ATTR_BEEPER_VOLUME;
			attribValue = RMD_ATTR_VALUE_BEEPER_VOLUME_LOW;
		} else if (viewId == R.id.mediumVolume) {
			uiState = currentUiState.withBeeperVolumeValue(RMD_ATTR_VALUE_BEEPER_VOLUME_MEDIUM);
			attribId = RMD_ATTR_BEEPER_VOLUME;
			attribValue = RMD_ATTR_VALUE_BEEPER_VOLUME_MEDIUM;
		} else if (viewId == R.id.highVolume) {
			uiState = currentUiState.withBeeperVolumeValue(RMD_ATTR_VALUE_BEEPER_VOLUME_HIGH);
			attribId = RMD_ATTR_BEEPER_VOLUME;
			attribValue = RMD_ATTR_VALUE_BEEPER_VOLUME_HIGH;
		} else if (viewId == R.id.lowFrequency) {
			uiState = currentUiState.withBeeperFrequencyValue(RMD_ATTR_VALUE_BEEPER_FREQ_LOW);
			attribId = RMDAttributes.RMD_ATTR_BEEPER_FREQUENCY;
			attribValue = RMD_ATTR_VALUE_BEEPER_FREQ_LOW;
		} else if (viewId == R.id.mediumFrequency) {
			uiState = currentUiState.withBeeperFrequencyValue(RMD_ATTR_VALUE_BEEPER_FREQ_MEDIUM);
			attribId = RMDAttributes.RMD_ATTR_BEEPER_FREQUENCY;
			attribValue = RMD_ATTR_VALUE_BEEPER_FREQ_MEDIUM;
		} else if (viewId == R.id.highFrequency) {
			uiState = currentUiState.withBeeperFrequencyValue(RMD_ATTR_VALUE_BEEPER_FREQ_HIGH);
			attribId = RMDAttributes.RMD_ATTR_BEEPER_FREQUENCY;
			attribValue = RMD_ATTR_VALUE_BEEPER_FREQ_HIGH;
		}
		return new SelectionResult(attribId, attribValue);
	}

	public void parseBeeperSettings(@NonNull String responseXml) {
		try {
			Log.i(TAG, responseXml);
			int attrId = INVALID_SCANNER_ID;
			XmlPullParser parser = Xml.newPullParser();
			parser.setInput(new StringReader(responseXml));

			int event = parser.getEventType();
			String text = null;
			while (event != XmlPullParser.END_DOCUMENT) {
				String name = parser.getName();
				switch (event) {
					case XmlPullParser.TEXT:
						text = parser.getText();
						break;
					case XmlPullParser.END_TAG:
						Log.i(TAG, "Name of the end tag: " + name);
						if ("id".equals(name)) {
							attrId = Integer.parseInt(getParserText(text));
							Log.i(TAG, "ID tag found: ID: " + attrId);
						} else if ("value".equals(name)) {
							int attrValue = Integer.parseInt(getParserText(text));
							Log.i(TAG, "Value tag found: Value: " + attrValue);
							applyFetchedAttribute(attrId, attrValue);
						}
						break;
					default:
						break;
				}
				event = parser.next();
			}
		} catch (Exception e) {
			Log.e(TAG, e.toString());
		}
	}

	private void applyFetchedAttribute(int attrId, int attrValue) {
		BeeperSettingsUiState currentUiState = getUiState();
		if (RMD_ATTR_BEEPER_VOLUME == attrId) {
			uiState = currentUiState.withBeeperVolumeValue(attrValue).withSettingsFetched(true);
		} else if (RMDAttributes.RMD_ATTR_BEEPER_FREQUENCY == attrId) {
			uiState = currentUiState.withBeeperFrequencyValue(attrValue).withSettingsFetched(true);
		}
	}

	@NonNull
	private String getParserText(@Nullable String text) {
		return text != null ? text.trim() : "";
	}

	public static class SelectionResult {
		private final int attribId;
		private final int attribValue;

		public SelectionResult(int attribId, int attribValue) {
			this.attribId = attribId;
			this.attribValue = attribValue;
		}

		public int getAttribId() {
			return attribId;
		}

		public int getAttribValue() {
			return attribValue;
		}

		public boolean isValid() {
			return attribId != INVALID_SCANNER_ID && attribValue != INVALID_SCANNER_ID;
		}
	}
}

