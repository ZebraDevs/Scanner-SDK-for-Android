package com.zebra.scannercontrol.app.models;

public class BeeperSettingsUiState {
    private final int scannerId;
    private final boolean settingsFetched;
    private final int beeperVolumeValue;
    private final int beeperFrequencyValue;

    public BeeperSettingsUiState(int scannerId,
                                 boolean settingsFetched,
                                 int beeperVolumeValue,
                                 int beeperFrequencyValue) {
        this.scannerId = scannerId;
        this.settingsFetched = settingsFetched;
        this.beeperVolumeValue = beeperVolumeValue;
        this.beeperFrequencyValue = beeperFrequencyValue;
    }

    public int getScannerId() {
        return scannerId;
    }

    public boolean isSettingsFetched() {
        return settingsFetched;
    }

    public int getBeeperVolumeValue() {
        return beeperVolumeValue;
    }

    public int getBeeperFrequencyValue() {
        return beeperFrequencyValue;
    }

    public BeeperSettingsUiState withScannerId(int scannerId) {
        return new BeeperSettingsUiState(scannerId, settingsFetched, beeperVolumeValue, beeperFrequencyValue);
    }

    public BeeperSettingsUiState withSettingsFetched(boolean settingsFetched) {
        return new BeeperSettingsUiState(scannerId, settingsFetched, beeperVolumeValue, beeperFrequencyValue);
    }

    public BeeperSettingsUiState withBeeperVolumeValue(int beeperVolumeValue) {
        return new BeeperSettingsUiState(scannerId, settingsFetched, beeperVolumeValue, beeperFrequencyValue);
    }

    public BeeperSettingsUiState withBeeperFrequencyValue(int beeperFrequencyValue) {
        return new BeeperSettingsUiState(scannerId, settingsFetched, beeperVolumeValue, beeperFrequencyValue);
    }
}

