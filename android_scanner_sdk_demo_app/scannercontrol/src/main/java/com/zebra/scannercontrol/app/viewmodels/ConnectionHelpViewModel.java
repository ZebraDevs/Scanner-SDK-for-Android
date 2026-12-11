package com.zebra.scannercontrol.app.viewmodels;

import androidx.lifecycle.ViewModel;
import com.zebra.scannercontrol.app.core.LifecycleCallbacksInSca;

public class ConnectionHelpViewModel extends ViewModel {

    public boolean isInBackgroundMode() {
        LifecycleCallbacksInSca callbacks = LifecycleCallbacksInSca.get();
        return callbacks != null && callbacks.isBackground();
    }

    public HelpDestination getHelpDestinationForSupportedScanners() {
        return HelpDestination.SCANNER_LIST;
    }

    public HelpDestination getHelpDestinationForPairingAll() {
        return HelpDestination.PAIRING_ALL;
    }

    public HelpDestination getHelpDestinationForPairingRfd8500() {
        return HelpDestination.PAIRING_RFD8500;
    }
}