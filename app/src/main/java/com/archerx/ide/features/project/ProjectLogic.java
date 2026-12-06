package com.archerx.ide.features.project;

import android.util.Log;

import com.archerx.ide.features.configs.Configs;
import com.archerx.ide.features.file.FileUtils;
import com.archerx.ide.features.tools.ToolCore;

public class ProjectLogic {

    public static String TAG = Configs.universalTAG + "ProjectLogic";

    public static boolean isThisActivityHaveOnBackPressed(String projectID, String activityName) {
        Log.i(TAG, "isThisActivityHaveOnBackPressed: " + projectID + activityName);
        //activityName format: MainActivity
        String result = readActivityData(projectID, ProjectUtils.convertXMLNameToJavaName(activityName, false));
        if (result == null) return false;
        return result.contains("onBackPressed");

    }

    public static String readActivityData(String projectID, String activityName) {
        Log.i(TAG, "readActivityData: " + projectID + activityName);
        return ProjectData.readFullDataWithDataType(activityName, read(projectID));
    }

    public static String read(String projectID) {
        Log.i(TAG, "read: " + projectID);
        ToolCore.copyToTemp(FileUtils.getInternalStorageDir() + Configs.projectDataFolderDir + projectID + "/logic");
        return ProjectDecryptor.decryptProjectFile(ToolCore.getTempFilePath("logic"));
    }
}
