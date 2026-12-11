package com.zebra.scannercontrol.app.ui.activities;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Xml;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityBatteryStatisticsBinding;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.helpers.ui.CustomProgressDialog;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.viewmodels.BatteryStatisticsViewModel;

import org.xmlpull.v1.XmlPullParser;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BatteryStatistics extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener,ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate {
    private NavigationView navigationView;
    Menu menu;
    MenuItem pairNewScannerMenu;
    int scannerID;
    static ArrayList<String> attrs = new ArrayList<String>();

    static BatteryStatisticsTask cmdExecTask = null;

    private static final ExecutorService BATTERY_EXECUTOR = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private BatteryStatisticsViewModel viewModel;
    private ActivityBatteryStatisticsBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBatteryStatisticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(BatteryStatisticsViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if(actionBar!=null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(R.string.title_activity_battery_statistics);
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        navigationView.setNavigationItemSelectedListener(this);
        scannerID = getIntent().getIntExtra(Constants.SCANNER_ID, -1);
        menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
    }

    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        addDevConnectionsDelegate(this);
        boolean isBatteryAvailable = getIntent().getBooleanExtra(Constants.BATTERY_STATUS, false);
        if(isBatteryAvailable){
            binding.appBar.contentBatteryStatistics.layoutBatteryStatistics.setVisibility(View.VISIBLE);
            binding.appBar.contentBatteryStatistics.txtNoBatteryStatistics.setVisibility(View.GONE);
            fetchBatteryStats();
        }else{
            binding.appBar.contentBatteryStatistics.txtNoBatteryStatistics.setVisibility(View.VISIBLE);
            binding.appBar.contentBatteryStatistics.layoutBatteryStatistics.setVisibility(View.GONE);
        }
    }

    private void fetchBatteryStats() {
        int scannerID = viewModel.getScannerId();

        if (scannerID != -1) {
            String in_xml = viewModel.buildBatteryStatsRequestXml();
            new BatteryStatisticsTask(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET, in_xml).execute();
        } else {
            Toast.makeText(this, Constants.INVALID_SCANNER_ID_MSG, Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isBatteryAvailable() {
        boolean isFound = false;
        String in_xml = "<inArgs><scannerID>" + scannerID + "</scannerID></inArgs>";
        cmdExecTask = new BatteryStatisticsTask(scannerID, DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GETALL, in_xml);
        cmdExecTask.execute();
        try {
            cmdExecTask.get();
            Log.i("Battery","Array length = "+attrs.size());
            for(int i=0;i<attrs.size();i++){
                Log.i("Battery","i = "+i);
                if(attrs.get(i).equals("30018")){
                    isFound = true;
                    break;
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return isFound;
    }


    private class BatteryStatisticsTask {
        private final int scannerId;
        private final DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode;
        private final String inXml;
        private CustomProgressDialog progressDialog;
        private Future<Boolean> future;

        public BatteryStatisticsTask(int scannerId, DCSSDKDefs.DCSSDK_COMMAND_OPCODE opcode, String inXml) {
            this.scannerId = scannerId;
            this.opcode = opcode;
            this.inXml = inXml;
        }

        public void execute() {
            progressDialog = new CustomProgressDialog(BatteryStatistics.this, "Please wait...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            future = BATTERY_EXECUTOR.submit(() -> {
                final Boolean result = parseBatteryStatisticsXML(inXml);
                mainThreadHandler.post(() -> {
                    if (progressDialog != null && progressDialog.isShowing())
                        progressDialog.dismiss();
                });
                return result;
            });
        }

        public Boolean get() throws InterruptedException, ExecutionException {
            return future != null ? future.get() : Boolean.FALSE;
        }

        private Boolean parseBatteryStatisticsXML(String... strings) {
            StringBuilder sb = new StringBuilder();
            boolean result = executeCommand(opcode, strings[0], sb, scannerId);
            if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GET) {
                if (result) {
                    Log.i(TAG, sb.toString());
                    viewModel.parseBatteryStats(sb.toString());
                    runOnUiThread(BatteryStatistics.this::renderBatteryStats);
                }
            } else if (opcode == DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_GETALL) {
                if (result) {
                    // Keep the inline parse for 'attrs' since it is consumed by
                    // ScanSpeedAnalyticsActivity via static import. The ViewModel
                    // also parses the same response so its availability state stays in sync.
                    try {
                        int i = 0;
                        XmlPullParser parser = Xml.newPullParser();

                        parser.setInput(new StringReader(sb.toString()));
                        int event = parser.getEventType();
                        String text = null;
                        while (event != XmlPullParser.END_DOCUMENT) {
                            String name = parser.getName();
                            switch (event) {
                                case XmlPullParser.TEXT:
                                    text = parser.getText();
                                    break;

                                case XmlPullParser.END_TAG:
                                    if (name.equals("attribute")) {
                                        attrs.add(text != null ? text.trim() : null);
                                    }
                                    break;
                                default: break; //XmlPullParser.START_TAG
                            }
                            event = parser.next();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, e.toString());
                    }
                    viewModel.parseBatteryAvailability(sb.toString());
                }
            }
            return result;
        }

    }

    /**
     * Pushes the ViewModel's parsed battery values into the UI.
     */
    private void renderBatteryStats() {
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatManufactureDate, viewModel.getManufactureDate());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatSerial, viewModel.getSerialNumber());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatModel, viewModel.getModelNumber());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatDesignCap, viewModel.getDesignCapacity());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatStateOfHealth, viewModel.getStateOfHealth());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatChargeCyclesConsumed, viewModel.getChargeCyclesConsumed());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatFullChargeCap, viewModel.getFullChargeCapacity());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatStateOfCharge, viewModel.getStateOfCharge());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatRemainingCap, viewModel.getRemainingCapacity());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatPresent, viewModel.getPresentTemperature());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatHighest, viewModel.getHighestTemperature());
        setBatteryText(binding.appBar.contentBatteryStatistics.txtBatLowest, viewModel.getLowestTemperature());
    }

    private void setBatteryText(TextView view, String value) {
        if (value == null) {
            return;
        }
        view.setText(value);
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
            intent = new Intent(BatteryStatistics.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder dlg = new  AlertDialog.Builder(this);
            dlg.setTitle("This will disconnect your current scanner");
            //dlg.setIcon(android.R.drawable.ic_dialog_alert);
            dlg.setPositiveButton("Continue", (dialog, arg) -> {

                disconnect(scannerID);
                appStateManager.getScannerState().getBarcodeDataList().clear();
                appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
                finish();
                Intent intent_battery = new Intent(BatteryStatistics.this, FindCabledScannerActivity.class);
                startActivity(intent_battery);
            });

            dlg.setNegativeButton("Cancel", (dialog, arg) -> {

            });
            dlg.show();
        }else if (id == R.id.nav_connection_help) {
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
