package com.zebra.scannercontrol.app.ui.activities;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import android.view.Menu;
import android.view.MenuItem;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivitySymbologiesBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.model.Symbology;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.SymbologiesUiState;
import com.zebra.scannercontrol.app.viewmodels.SymbologiesViewModel;


import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SymbologiesActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,
        CompoundButton.OnCheckedChangeListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {

    private MenuItem pairNewScannerMenu;
    private int scannerID;
    private CustomProgressDialog progressDialog;

    private ActivitySymbologiesBinding binding;
    private SymbologiesViewModel viewModel;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    /**
     * Ordered map from symbology display name → switch view. Used to push state
     * from the ViewModel into the UI and to look up the title view ID when the
     * user toggles a switch.
     */
    private final Map<String, SwitchCompat> symbologySwitches = new LinkedHashMap<>();
    private boolean updatingSwitchesFromState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySymbologiesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_symbologies);
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        Menu menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);

        scannerID = getIntent().getIntExtra(Constants.SCANNER_ID, -1);

        viewModel = new ViewModelProvider(this).get(SymbologiesViewModel.class);
        viewModel.setCommandExecutor(this::executeCommand);
        viewModel.initialize(scannerID, getIntent().getStringExtra(Constants.SCANNER_NAME));

        cacheSymbologySwitches();
        registerSymbologyCheckListeners();
        observeViewModel();
    }

    @Override
    protected void onResume() {
        super.onResume();
        addDevConnectionsDelegate(this);
        viewModel.loadSymbologiesConfiguration();
    }

    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dismissDialog();
        viewModel.setCommandExecutor(null);
    }

    /**
     * Builds the ordered map of switches in the same order as the ViewModel's
     * symbology list. The keys must match {@link Symbology#getSymbologyName()}.
     */
    private void cacheSymbologySwitches() {
        symbologySwitches.put("UPC-A", binding.appBar.contentSymbologies.upcA);
        symbologySwitches.put("UPC-E", binding.appBar.contentSymbologies.upcE);
        symbologySwitches.put("UPC-E1", binding.appBar.contentSymbologies.upcE1);
        symbologySwitches.put("EAN-8/JAN8", binding.appBar.contentSymbologies.ean8);
        symbologySwitches.put("EAN-13/JAN13", binding.appBar.contentSymbologies.ean13);
        symbologySwitches.put("Bookland EAN", binding.appBar.contentSymbologies.bookland);
        symbologySwitches.put("Code 128", binding.appBar.contentSymbologies.code128);
        symbologySwitches.put("GS1-128", binding.appBar.contentSymbologies.ean128);
        symbologySwitches.put("Code 39", binding.appBar.contentSymbologies.code39);
        symbologySwitches.put("Code 93", binding.appBar.contentSymbologies.code93);
        symbologySwitches.put("Code 11", binding.appBar.contentSymbologies.code11);
        symbologySwitches.put("Interleaved 2 of 5", binding.appBar.contentSymbologies.interleaved);
        symbologySwitches.put("Discrete 2 of 5", binding.appBar.contentSymbologies.discrete);
        symbologySwitches.put("Chinese 2 of 5", binding.appBar.contentSymbologies.chinese);
        symbologySwitches.put("Codabar", binding.appBar.contentSymbologies.codabar);
        symbologySwitches.put("MSI", binding.appBar.contentSymbologies.msi);
        symbologySwitches.put("Code 32", binding.appBar.contentSymbologies.code32);
        symbologySwitches.put("Data Matrix", binding.appBar.contentSymbologies.dataMatrix);
        symbologySwitches.put("PDF417", binding.appBar.contentSymbologies.pdf);
        symbologySwitches.put("ISBN", binding.appBar.contentSymbologies.isbn);
        symbologySwitches.put("UCC Coupon Extended Code", binding.appBar.contentSymbologies.uccCouponExtended);
        symbologySwitches.put("ISSN EAN", binding.appBar.contentSymbologies.issnEan);
        symbologySwitches.put("ISBT 128", binding.appBar.contentSymbologies.isbt128);
        symbologySwitches.put("Trioptic Code 39", binding.appBar.contentSymbologies.triopticCode39);
        symbologySwitches.put("Matrix 2 of 5", binding.appBar.contentSymbologies.matrix2o5);
        symbologySwitches.put("Korean 3 of 5", binding.appBar.contentSymbologies.korean3o5);
        symbologySwitches.put("GS1 DataBar-14", binding.appBar.contentSymbologies.gs1DataBar14);
        symbologySwitches.put("GS1 DataBar Limited", binding.appBar.contentSymbologies.gs1DatabarLimited);
        symbologySwitches.put("GS1 DataBar Expanded", binding.appBar.contentSymbologies.gs1DatabarExpanded);
        symbologySwitches.put("MicroPDF417", binding.appBar.contentSymbologies.micropdf417);
        symbologySwitches.put("Maxicode", binding.appBar.contentSymbologies.maxicode);
        symbologySwitches.put("QR Code", binding.appBar.contentSymbologies.qrCode);
        symbologySwitches.put("Aztec", binding.appBar.contentSymbologies.aztec);
        symbologySwitches.put("Han Xin Code", binding.appBar.contentSymbologies.hanXinCode);
        symbologySwitches.put("Australian Post", binding.appBar.contentSymbologies.aupost);
        symbologySwitches.put("US PLANET", binding.appBar.contentSymbologies.usPlanet);
        symbologySwitches.put("US POSTNET", binding.appBar.contentSymbologies.usPostnet);
        symbologySwitches.put("Netherlands KIX", binding.appBar.contentSymbologies.kixCode);
        symbologySwitches.put("USPS 4CB", binding.appBar.contentSymbologies.usps4CB);
        symbologySwitches.put("UK Postal", binding.appBar.contentSymbologies.ukPostal);
        symbologySwitches.put("Japan Post", binding.appBar.contentSymbologies.japanPostal);
        symbologySwitches.put("UPU FICS", binding.appBar.contentSymbologies.fics);
        symbologySwitches.put("MicroQR", binding.appBar.contentSymbologies.microQRCode);
    }

    private void registerSymbologyCheckListeners() {
        for (Map.Entry<String, SwitchCompat> entry : symbologySwitches.entrySet()) {
            SwitchCompat switchCompat = entry.getValue();
            if (switchCompat == null) {
                continue;
            }
            switchCompat.setTag(entry.getKey());
            switchCompat.setOnCheckedChangeListener(this);
        }
    }

    private void observeViewModel() {
        viewModel.getUiState().observe(this, this::renderState);
        viewModel.getToastEvent().observe(this, event -> {
            String message = event.getContentIfNotHandled();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.getFinishScreenEvent().observe(this, event -> {
            Boolean shouldFinish = event.getContentIfNotHandled();
            if (Boolean.TRUE.equals(shouldFinish)) {
                finish();
            }
        });
    }

    private void renderState(@NonNull SymbologiesUiState state) {
        updateLoadingDialog(state);
        applySymbologyStateToSwitches(state.getSymbologies());
    }

    private void updateLoadingDialog(@NonNull SymbologiesUiState state) {
        if (state.isFetchOperationInProgress()) {
            if (progressDialog == null || !progressDialog.isShowing()) {
                progressDialog = new CustomProgressDialog(SymbologiesActivity.this, "Please wait...");
                /*RHBJ36 12.15.2015
                 * Added Dialog box with cancel option while fetching symbologies. So that user can cancel the task
                 * and directly navigate to the Settings cancelling the current symbologies fetching task.
                 */
                progressDialog.setCancelable(false);
                progressDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "Cancel", (dialog, which) -> {
                    dismissDialog();
                    viewModel.cancelConfigurationFetch();
                    //RHBJ36 : finish Activity on cancle async task 12.15.2015
                    finish();
                });
                progressDialog.show();
            }
        } else if (!state.isLoading()) {
            dismissDialog();
        }
    }

    private void applySymbologyStateToSwitches(@NonNull List<Symbology> symbologies) {
        updatingSwitchesFromState = true;
        try {
            for (Symbology symbology : symbologies) {
                SwitchCompat switchCompat = symbologySwitches.get(symbology.getSymbologyName());
                if (switchCompat == null) {
                    continue;
                }
                switchCompat.setChecked(symbology.isEnabled());
                makeRowEnableDisable(switchCompat, symbology);
            }
        } finally {
            updatingSwitchesFromState = false;
        }
    }

    private void makeRowEnableDisable(@NonNull SwitchCompat switchCompat, @NonNull Symbology symbology) {
        switchCompat.setEnabled(symbology.isSupported());

        final TextView txtTitle = findViewById(getTitleTextID(symbology.getSymbologyName()));
        if (txtTitle == null) {
            return;
        }

        if (symbology.isSupported() && symbology.isEnabled()) {
            txtTitle.setTextColor(ContextCompat.getColor(SymbologiesActivity.this, R.color.font_color));
        } else {
            txtTitle.setTextColor(ContextCompat.getColor(SymbologiesActivity.this, R.color.inactive_text));
        }
    }

    /*RHBJ36:Issue reported from IOS.SSDK-3471.
     *Change for fix for crashing when scanning barcode while fetching Symbologies.
     *Dialog is dismisses after Activity finished. Added check to confirm if the activity is not in Finishing state
     *before dismissing the dialog.
     */
    private void dismissDialog() {
        if (progressDialog != null && progressDialog.isShowing() && !this.isFinishing()) {
            progressDialog.dismiss();
        }
        progressDialog = null;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            intent = new Intent(SymbologiesActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new AlertDialog.Builder(this);
            dlg.setTitle("This will disconnect your current scanner");
            dlg.setPositiveButton("Continue", (dialog, arg) -> {

                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                finish();
                Intent intent_symbol = new Intent(SymbologiesActivity.this, FindCabledScannerActivity.class);
                startActivity(intent_symbol);
            });

            dlg.setNegativeButton("Cancel", (dialog, arg) -> {

            });
            dlg.show();
        } else if (id == R.id.nav_connection_help) {
            intent = new Intent(this, ConnectionHelpActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_settings) {
            intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_about) {
            intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        }

        DrawerLayout drawer = binding.drawerLayout;
        drawer.closeDrawer(GravityCompat.START);
        drawer.setSelected(true);
        return true;
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        // Skip listener calls triggered by the ViewModel pushing state back into switches.
        if (updatingSwitchesFromState) {
            return;
        }

        Object tag = buttonView.getTag();
        if (!(tag instanceof String)) {
            return;
        }
        String symbologyName = (String) tag;

        boolean persistChanges = binding.appBar.contentSymbologies.checkBoxPermanant.isChecked();
        viewModel.onSymbologyToggled(symbologyName, isChecked, persistChanges);

        final TextView textView = findViewById(getTitleTextID(symbologyName));
        if (textView != null) {
            if (isChecked) {
                textView.setTextColor(ContextCompat.getColor(this, R.color.font_color));
            } else {
                textView.setTextColor(ContextCompat.getColor(this, R.color.inactive_text));
            }
        }
    }

    private int getTitleTextID(String tag) {
        if (tag == null) return 0;
        switch (tag) {
            case "UPC-A": return R.id.upcA_title;
            case "UPC-E": return R.id.upcETitle;
            case "UPC-E1": return R.id.upcE1Title;
            case "EAN-8/JAN8": return R.id.ean8Title;
            case "EAN-13/JAN13": return R.id.ean13Title;
            case "Bookland EAN": return R.id.booklandTitle;
            case "Code 128": return R.id.code128Title;
            case "GS1-128": return R.id.ean128Title;
            case "Code 39": return R.id.code39Title;
            case "Code 93": return R.id.code93Title;
            case "Code 11": return R.id.code11Title;
            case "Interleaved 2 of 5": return R.id.interleavedTitle;
            case "Discrete 2 of 5": return R.id.discreteTitle;
            case "Chinese 2 of 5": return R.id.chineseTitle;
            case "Codabar": return R.id.codabarTitle;
            case "MSI": return R.id.msiTitle;
            case "Code 32": return R.id.code32Title;
            case "Data Matrix": return R.id.dataMatrixTitle;
            case "PDF417": return R.id.pdfTitle;
            case "ISBN": return R.id.isbnTitle;
            case "UCC Coupon Extended Code": return R.id.ucc_coupon_extended_Title;
            case "ISSN EAN": return R.id.issn_ean_Title;
            case "ISBT 128": return R.id.isbt_128Title;
            case "Trioptic Code 39": return R.id.triopticCode39Title;
            case "Matrix 2 of 5": return R.id.matrix2o5Title;
            case "Korean 3 of 5": return R.id.korean3o5Title;
            case "GS1 DataBar-14": return R.id.gs1DataBar14Title;
            case "GS1 DataBar Limited": return R.id.gs1DatabarLimitedTitle;
            case "GS1 DataBar Expanded": return R.id.gs1DatabarExpandedTitle;
            case "MicroPDF417": return R.id.microPDF417Title;
            case "Maxicode": return R.id.maxicodeTitle;
            case "QR Code": return R.id.qrCodeTitle;
            case "Aztec": return R.id.aztecTitle;
            case "Han Xin Code": return R.id.hanXinCodeTitle;
            case "Australian Post": return R.id.aupostTitle;
            case "US PLANET": return R.id.us_planetTitle;
            case "US POSTNET": return R.id.us_postnetTitle;
            case "Netherlands KIX": return R.id.kixCodeTitle;
            case "USPS 4CB": return R.id.usps4CBTitle;
            case "UK Postal": return R.id.uk_postalTitle;
            case "Japan Post": return R.id.japanPostalTitle;
            case "UPU FICS": return R.id.ficsTitle;
            case "MicroQR": return R.id.microQrCodeTitle;
            default: return 0;
        }
    }

    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    @Override
    public boolean scannerHasConnected(int scannerID) {
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        return false;
    }

    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        pairNewScannerMenu.setTitle(R.string.menu_item_device_pair);
        this.finish();
        return true;
    }
}