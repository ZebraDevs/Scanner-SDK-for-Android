package com.zebra.scannercontrol.app.helpers.io;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.multidex.BuildConfig;

import com.zebra.scannercontrol.app.core.AppStateManager;
import com.zebra.scannercontrol.app.helpers.Constants;
import com.zebra.scannercontrol.app.models.UiEvent;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 *LogFile Class to save log events in Xml/Txt format from Sms Package Execution
 */
public class LogFile {
    private static final String TAG = LogFile.class.getSimpleName();
    private static final String SMS_DIR = "/ZebraSMS";
    private static final String SMS_LOG_DIR = "/logs/";

    public static Context context;
    public static int iLogFormat = 0;
    public static File logFilePath;
    private static final MutableLiveData<UiEvent<String>> logFileEvent = new MutableLiveData<>();
    private static SharedPreferences preferences;
    public static final String DATE_FORMAT = "yyyy_MM_dd_HH_mm_ss";

    public LogFile(Context context){
        LogFile.context = context.getApplicationContext();
        preferences = LogFile.context.getSharedPreferences(Constants.PREFS_NAME, 0);
        iLogFormat = preferences.getInt(Constants.LOG_FORMAT,0);
    }

    public static LiveData<UiEvent<String>> getLogFileEvent() {
        return logFileEvent;
    }

    private static void postLogEvent(@NonNull String message) {
        logFileEvent.postValue(new UiEvent<>(message));
    }

    @Nullable
    private static Context getInitializedContext() {
        if (context == null) {
            Log.e(TAG, "LogFile is not initialized");
            postLogEvent("Log file helper is not initialized");
            return null;
        }
        return context;
    }

    @Nullable
    private static String getRootPath(@NonNull Context appContext) {
        if (preferences == null) {
            preferences = appContext.getSharedPreferences(Constants.PREFS_NAME, 0);
        }
        String customSmsDir = preferences.getString(Constants.CUSTOM_SMS_DIR, "0");
        if (customSmsDir == null) {
            postLogEvent("Failed to resolve SMS log directory");
            return null;
        }
        if ("0".equals(customSmsDir)) {
            return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath()
                    + SMS_DIR + SMS_LOG_DIR;
        }
        return Environment.getExternalStorageDirectory().getPath() + customSmsDir + SMS_DIR + SMS_LOG_DIR;
    }

    @NonNull
    private static String createBaseXmlContent(@NonNull String message, @NonNull String payload) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return "<sms>\n<start>SMS Execution Started. (SDK Version:"
                + AppStateManager.sdkHandler.dcssdkGetVersion()
                + ", SCA Version: " + BuildConfig.VERSION_NAME + ")</start>\n"
                + "<sms_update>\n\n"
                + "\t<info>\n"
                + "\t\t<date>" + sdf.format(new Date()) + "</date>\n"
                + "\t\t<message>" + message + "</message>\n"
                + payload
                + "\t</info>\n";
    }

    @NonNull
    private static String createBaseTxtContent(@NonNull String message, @NonNull String payload) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        return sdf.format(new Date()) + " SMS Execution Started. (SDK Version: "
                + AppStateManager.sdkHandler.dcssdkGetVersion() + ", SCA Version: " + BuildConfig.VERSION_NAME + ")"
                + "\n" + sdf.format(new Date()) + " " + message + payload + "\n";
    }

    @Nullable
    private static File createLogFile(@NonNull String absolutePath, @NonNull String content) throws IOException {
        File file = new File(absolutePath);
        if (file.createNewFile()) {
            try (FileOutputStream outWriteFile = new FileOutputStream(file)) {
                outWriteFile.write(content.getBytes());
                outWriteFile.flush();
            }
        }
        return file;
    }

    /**
     * Creating log file based on user log format selection either xml or txt
     * initiateLogFile(...) will be triggered only from ExecuteSMSActivity
     * */
    public static void initiateLogFile(int iLogFormat, String sScannerID, String sModelNumber,
                                       String sSerialNumber, String sDOM, String sFirmware,
                                       String sConfigName, String sCommMode){
        File file = null;
        if(iLogFormat == 0){
            file = generateLogXmlFile(sScannerID, sModelNumber,
                    sSerialNumber, sDOM, sFirmware,
                    sConfigName, sCommMode);
        }else{
            file = generateLogTxtFile(sScannerID, sModelNumber,
                    sSerialNumber, sDOM, sFirmware,
                    sConfigName, sCommMode);
        }
        logFilePath = file;
    }

    /**
     * Creating xml log file
     * */
    public static File generateLogXmlFile(String sScannerID, String sModelNumber,
                                          String sSerialNumber, String sDOM, String sFirmware,
                                          String sConfigName, String sCommMode){
        Context appContext = getInitializedContext();
        if (appContext == null) {
            return null;
        }

        String rootPath = getRootPath(appContext);
        if (rootPath == null) {
            return null;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            String currentDateandTime = "SMS_"+sdf.format(new Date());
            String payload = "\t\t<id>"+sScannerID+"</id>\n"+
                    "\t\t<sn>"+sSerialNumber+"</sn>\n"+
                    "\t\t<model>"+sModelNumber+"</model>\n"+
                    "\t\t<dom>"+sDOM+"</dom>\n"+
                    "\t\t<firmware>"+sFirmware+"</firmware>\n"+
                    "\t\t<config_name>"+sConfigName+"</config_name>\n"+
                    "\t\t<protocol>"+sCommMode+"</protocol>\n";
            File f = createLogFile(
                    rootPath + currentDateandTime + ".xml",
                    createBaseXmlContent("Scanner Assets", "\n" + payload) + "\n");
            if (f != null) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(appContext, "Log File Created " + currentDateandTime + ".xml", Toast.LENGTH_SHORT).show();
                });
            }
            postLogEvent("Log File Created " + currentDateandTime + ".xml");
            return f;
        } catch (Exception e) {
            postLogEvent(e.getMessage() != null ? e.getMessage() : "Failed to create xml log file");
            e.printStackTrace();
            return null;
        }
    }
    /**
     * Creating Txt log file
     */
    public static File generateLogTxtFile(String sScannerID, String sModelNumber,
                                          String sSerialNumber, String sDOM, String sFirmware,
                                          String sConfigName, String sCommMode){
        Context appContext = getInitializedContext();
        if (appContext == null) {
            return null;
        }

        String rootPath = getRootPath(appContext);
        if (rootPath == null) {
            return null;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            String currentDateandTime = "SMS_"+sdf.format(new Date());
            String payload = " ID:"+sScannerID+"; Model:"+sModelNumber+"; SN:"+sSerialNumber
                    +"; DoM:"+sDOM+"; Firmware:"+sFirmware+"; Config name:"+sConfigName+"; Protocol:"+sCommMode;
            File f = createLogFile(
                    rootPath + currentDateandTime + ".txt",
                    createBaseTxtContent("Scanner Assets", payload));
            if (f != null) {
                new Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(appContext, "Log File Created " + currentDateandTime + ".txt", Toast.LENGTH_SHORT).show());
            }
            postLogEvent("Log File Created " + currentDateandTime + ".txt");
            return f;
        } catch (Exception e) {
            postLogEvent(e.getMessage() != null ? e.getMessage() : "Failed to create txt log file");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Updating the log file with the sms package execution events and errors
     */
    public static void writeTxtOrXmlContentToFile(String contentMsg, File file) throws IOException {
        try (FileOutputStream outWriteFile = new FileOutputStream(file, true)) {
            outWriteFile.write(contentMsg.getBytes());
            outWriteFile.flush();
        } catch (IOException e) {
            postLogEvent(e.getMessage() != null ? e.getMessage() : "Failed to write log content");
            throw e;
        }
    }

}
