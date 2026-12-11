package com.zebra.scannercontrol.app.ui.activities;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.navigation.NavigationView;
import com.zebra.barcode.sdk.sms.ConfigurationUpdateEvent;
import com.zebra.scannercontrol.DCSSDKDefs;
import com.zebra.scannercontrol.FirmwareUpdateEvent;
import com.zebra.scannercontrol.app.R;
import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.databinding.ActivityImageBinding;
import com.zebra.scannercontrol.app.core.ScannerAppEngine;
import com.zebra.scannercontrol.app.helpers.ui.UIEnhancer;
import com.zebra.scannercontrol.app.models.ImageUiState;
import com.zebra.scannercontrol.app.viewmodels.ImageViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_IMAGE_MODE;
import static com.zebra.scannercontrol.DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_DEVICE_VIDEO_MODE;

public class ImageActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, ScannerAppEngine.IScannerAppEngineDevConnectionsDelegate, ScannerAppEngine.IScannerAppEngineDevEventsDelegate {

    private static final int MY_PERMISSIONS_REQUEST_READ_CONTACTS = 0;
    private int scannerID;
    private int scannerType;

    private static final String LOG_TAG = ImageActivity.class.getSimpleName();

    public static Bitmap retrievedDecodeImage = null;

    RadioGroup radioButtonGroup;
    RadioButton imageType;
    TextView imageTypeTextView;
    Menu menu;
    MenuItem pairNewScannerMenu;
    private ImageView SnapiImageView;
    Button saveImageButton, videoMode;

    private final ExecutorService commandExecutor = Executors.newSingleThreadExecutor();
    private ImageViewModel viewModel;
    private ActivityImageBinding binding;
    private final AppStateManager appStateManager = AppStateManager.getInstance();
    /**
     * Initializes the image/video screen, toolbar, drawer, and scanner UI state.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityImageBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        UIEnhancer.configureOrientation(this);
        viewModel = new ViewModelProvider(this).get(ImageViewModel.class);
        viewModel.loadScannerInfo(getIntent());

        Toolbar toolbar = binding.appBar.toolbar;
        setSupportActionBar(toolbar);
        Toolbar subActionBar = binding.appBar.subActionbar;
        setSupportActionBar(subActionBar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
            actionBar.setTitle(R.string.title_activity_image_video);
        }

        DrawerLayout drawer = binding.drawerLayout;
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        setupUI();
        renderUiState();
    }

    /**
     * Shuts down the background executor when the activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        commandExecutor.shutdown();
    }

    /**
     * Unregisters scanner delegates while the screen is paused.
     */
    @Override
    protected void onPause() {
        super.onPause();
        removeDevConnectiosDelegate(this);
        removeDevEventsDelegate(this);
    }

    /**
     * Restores scanner delegates when the screen resumes.
     */
    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadScannerInfo(getIntent());
        addDevConnectionsDelegate(this);
    }

    /**
     * Finds and initializes the main views and scanner-related state for this screen.
     */
    private void setupUI() {
        SnapiImageView = binding.appBar.contentImage.imgViewSnapiImage;
        imageTypeTextView = binding.appBar.contentImage.imageTypeTextView;
        saveImageButton = binding.appBar.contentImage.saveImageButton;
        radioButtonGroup = binding.appBar.contentImage.radioButtonGroup;
        NavigationView navigationView = binding.navView;
        UIEnhancer.enableEdgeForNavigationDrawer(navigationView, this);
        videoMode = binding.appBar.contentImage.videoMode;
        navigationView.setNavigationItemSelectedListener(this);
        menu = navigationView.getMenu();
        pairNewScannerMenu = menu.findItem(R.id.nav_pair_device);
        pairNewScannerMenu.setTitle(R.string.menu_item_device_disconnect);
        scannerID = viewModel.getScannerId();
        scannerType = viewModel.getScannerType();
        addDevConnectionsDelegate(this);
        addDevEventsDelegate(this);
    }

    private void renderUiState() {
        ImageUiState uiState = viewModel.getUiState();
        videoMode.setEnabled(uiState.isVideoModeEnabled());
        setEnableViewFinder(uiState.isViewFinderEnabled());
        setEnableImageFormat(uiState.isImageFormatEnabled());
        saveImageButton.setEnabled(uiState.isSaveImageEnabled());
    }

    /**
     * Sends the scanner command to capture an image.
     */
    public void imageAction(View view) {
        String inXML = viewModel.buildScannerActionXml(scannerID);
        StringBuilder sb = new StringBuilder();
        AppStateManager.sdkHandler.dcssdkExecuteCommandOpCodeInXMLForScanner(DCSSDK_DEVICE_IMAGE_MODE, inXML, sb, scannerID);
        viewModel.onImageModeStarted();
        renderUiState();
    }

    /**
     * Handles navigation drawer actions for image and video related flows.
     */
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent;
        if (id == R.id.nav_pair_device) {
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            intent = new Intent(ImageActivity.this, HomeActivity.class);
            startActivity(intent);

        } else if (id == R.id.nav_devices) {
            intent = new Intent(this, ScannersActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_find_cabled_scanner) {
            AlertDialog.Builder alertDialog = getAlertDialog();
            alertDialog.setNegativeButton(R.string.cancel, (dialog, arg) -> {
            });
            alertDialog.show();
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

    private AlertDialog.Builder getAlertDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        alertDialog.setTitle(R.string.disconnect_current_scanner);
        alertDialog.setPositiveButton(R.string.continue_txt, (dialog, arg) -> {
            disconnect(scannerID);
            appStateManager.getScannerState().getBarcodeDataList().clear();
            appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
            finish();
            Intent intent12 = new Intent(ImageActivity.this, FindCabledScannerActivity.class);
            startActivity(intent12);
        });
        return alertDialog;
    }

    /**
     * Toggles the scanner view finder based on the checkbox state.
     */
    public void onCheckboxViewFinder(View view) {
        if (view.getId() != R.id.checkBoxViewFinder) {
            return;
        }

        boolean checked = ((CheckBox) view).isChecked();
        String inXML = viewModel.buildViewFinderAttributeXml(scannerID, checked);
        executeViewFinderCommandAsync(inXML);
    }

    /**
     * Executes the view finder attribute command on a background thread.
     */
    private void executeViewFinderCommandAsync(String inXML) {
        commandExecutor.execute(() -> executeCommand(DCSSDKDefs.DCSSDK_COMMAND_OPCODE.DCSSDK_RSM_ATTR_SET, inXML, new StringBuilder(), scannerID));
    }

    /**
     * Receives scanner appearance callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasAppeared(int scannerID) {
        return false;
    }

    /**
     * Receives scanner disappearance callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasDisappeared(int scannerID) {
        return false;
    }

    /**
     * Receives scanner connection callbacks required by the delegate.
     */
    @Override
    public boolean scannerHasConnected(int scannerID) {
        return false;
    }

    /**
     * Clears scanner state and closes the screen when the scanner disconnects.
     */
    @Override
    public boolean scannerHasDisconnected(int scannerID) {
        appStateManager.getScannerState().getBarcodeDataList().clear();
        this.finish();
        appStateManager.getScannerState().setCurrentScannerId(AppStateManager.SCANNER_ID_NONE);
        return true;
    }

    /**
     * Updates the image preview with the latest decoded image or video frame.
     */
    private void displayDecodedImage(byte[] imageBytes, boolean enableSaveButton) {
        viewModel.onDecodedImageDisplayed(enableSaveButton);
        saveImageButton.setEnabled(viewModel.getUiState().isSaveImageEnabled());
        SnapiImageView.setImageDrawable(null);
        SnapiImageView.setPadding(0, 0, 0, 0);
        retrievedDecodeImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
        SnapiImageView.setImageBitmap(retrievedDecodeImage);
    }

    /**
     * Saves the currently displayed image using scoped or legacy storage.
     */
    public void saveImage(View view) {
        if (retrievedDecodeImage != null && viewModel.shouldUseScopedStorage()) {
            try {
                String imageTypeText = getSelectedImageType();
                String mimeType = viewModel.getMimeType(imageTypeText);
                String fileExtension = viewModel.getFileExtension(imageTypeText);
                if (mimeType != null && fileExtension != null) {
                    String fileName = viewModel.createImageFileName(fileExtension);
                    saveBitmap(this, retrievedDecodeImage, mimeType, "scannerImage" + fileName);
                    alertShow(false);
                } else {
                    alertShow(true);
                }
            } catch (IOException e) {
                Log.e(LOG_TAG, "Failed to save image using scoped storage", e);
            }
        } else if (retrievedDecodeImage != null) {
            try {
                if (ContextCompat.checkSelfPermission(ImageActivity.this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {

                    if (!ActivityCompat.shouldShowRequestPermissionRationale(ImageActivity.this,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                        ActivityCompat.requestPermissions(ImageActivity.this,
                                new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                MY_PERMISSIONS_REQUEST_READ_CONTACTS);
                    }
                } else {
                    saveImageLegacy();
                }
            } catch (Exception e) {
                Log.e(LOG_TAG, "Failed to save image using legacy storage", e);
            }
        } else {
            alertShow(true);
        }
    }

    /**
     * Returns the currently selected image format label.
     */
    private String getSelectedImageType() {
        int selectedId = radioButtonGroup.getCheckedRadioButtonId();
        imageType = radioButtonGroup.findViewById(selectedId);
        return imageType != null ? imageType.getText().toString() : null;
    }

    /**
     * Enables or disables the view finder checkbox state and styling.
     */
    private void setEnableViewFinder(boolean enable){
        CheckBox checkBox = binding.appBar.contentImage.checkBoxViewFinder;
        checkBox.setEnabled(enable);
        if(enable) {
            checkBox.setTextColor(getApplication().getResources().getColor(R.color.font_color));
        }else {
            checkBox.setTextColor(getApplication().getResources().getColor(R.color.inactive_text));
        }
    }

    /**
     * Enables or disables image format selection controls.
     */
    private void setEnableImageFormat(boolean enable) {
        for (int i = 0; i < radioButtonGroup.getChildCount(); i++) {
            radioButtonGroup.getChildAt(i).setEnabled(enable);
        }
        if(enable) {
            imageTypeTextView.setTextColor(getApplication().getResources().getColor(R.color.font_color));
        }else {
            imageTypeTextView.setTextColor(getApplication().getResources().getColor(R.color.inactive_text));
        }
    }

    /**
     * Saves the current image using the legacy Pictures directory flow.
     */
    private void saveImageLegacy() {
        String imageTypeText = getSelectedImageType();
        String fileExtension = viewModel.getFileExtension(imageTypeText);
        if (fileExtension == null) {
            alertShow(true);
            return;
        }

        File directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);

        try {
            File outFile = new File(directory, viewModel.createImageFileName(fileExtension));
            try (FileOutputStream outStream = new FileOutputStream(outFile)) {
                retrievedDecodeImage.compress(Bitmap.CompressFormat.JPEG, 100, outStream);
                outStream.flush();
            }
            alertShow(false);
            Intent intent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            intent.setData(Uri.fromFile(outFile));
            sendBroadcast(intent);
        } catch (IOException e) {
            Log.e(LOG_TAG, "Failed to save image to Pictures directory", e);
        }
    }

    /**
     * Handles storage permission results needed for legacy image saving.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_PERMISSIONS_REQUEST_READ_CONTACTS) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveImageLegacy();
            } else {
                alertShow(true);
            }
        }
    }

    /**
     * Shows a success or failure message after an image save attempt.
     */
    private void alertShow(boolean error) {
        if (!error) {
            Toast.makeText(this, "Image saved to 'Pictures' folder successfully!", Toast.LENGTH_SHORT).show();
            saveImageButton.setEnabled(false);
        } else {
            Toast.makeText(this, "Image Saved Failed!", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Saves a bitmap into MediaStore using scoped storage.
     */
    private void saveBitmap(@NonNull final Context context, @NonNull final Bitmap bitmap,
                            @NonNull final String mimeType,
                            @NonNull final String displayName) throws IOException {
        final String relativeLocation = Environment.DIRECTORY_PICTURES;

        final ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, relativeLocation);

        final ContentResolver resolver = context.getContentResolver();

        OutputStream stream = null;
        Uri uri = null;

        try {
            final Uri contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            uri = resolver.insert(contentUri, contentValues);

            if (uri == null) {
                throw new IOException("Failed to create new MediaStore record.");
            }
            stream = resolver.openOutputStream(uri);
            if (stream == null) {
                throw new IOException("Failed to open output stream.");
            }
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)) {
                throw new IOException("Failed to save bitmap.");
            }
            alertShow(false);
        } catch (Exception e) {
            if (uri != null) {
                resolver.delete(uri, null, null);
            }

            throw new IOException(e.getMessage());
        } finally {
            if (stream != null) {
                stream.close();
            }
        }
    }

    /**
     * Sends the scanner command to start video mode.
     */
    public void videoAction(View view) {
        String inXML = viewModel.buildScannerActionXml(scannerID);
        StringBuilder sb = new StringBuilder();
        executeCommand(DCSSDK_DEVICE_VIDEO_MODE, inXML, sb, scannerID);
        viewModel.onVideoModeStarted();
        renderUiState();
    }


    @Override
    public void scannerBarcodeEvent(@NonNull byte[] barcodeData, int barcodeType, int scannerID) {

    }

    @Override
    public void scannerFirmwareUpdateEvent(@NonNull FirmwareUpdateEvent firmwareUpdateEvent) {

    }

    @Override
    public void scannerImageEvent(@NonNull byte[] imageData) {
        displayDecodedImage(imageData, true);
    }

    @Override
    public void scannerVideoEvent(@NonNull byte[] videoData) {
        displayDecodedImage(videoData, false);
    }

    @Override
    public void scannerConfigurationUpdateEvent(@NonNull ConfigurationUpdateEvent configurationUpdateEvent) {

    }
}
