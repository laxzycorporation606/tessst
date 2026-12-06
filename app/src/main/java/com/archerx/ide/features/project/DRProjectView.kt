package com.archerx.ide.features.project

import android.util.Log
import com.archerx.ide.features.configs.Configs
import com.archerx.ide.features.file.FileUtils
import com.archerx.ide.features.project.DRProjectTracker.currentprojectID
import com.archerx.ide.features.project.DRProjectTracker.viewData
import com.archerx.ide.features.project.ProjectInjection.getActivityLauncher
import com.archerx.ide.features.tools.ToolCore

object DRProjectView {
    var TAG: String = Configs.universalTAG + "ProjectView"

    @JvmStatic
    fun isActivityLauncher(projectID: String, viewName: String?): Boolean {
        Log.i(TAG, "isActivityLauncher: $projectID, $viewName")
        if (isViewExist(projectID, viewName)) {
            return getActivityLauncher(projectID) == viewName
        }
        return false
    }

    @JvmStatic
    fun isViewExist(projectID: String?, viewName: String?): Boolean {
        Log.i(TAG, "isViewExist: $projectID")
        return readViewData(projectID).contains("@$viewName.xml")
    }

    @JvmStatic
    fun readViewData(projectID: String?): String {
        Log.i(TAG, "readViewData: $projectID")
        if (!viewData.isEmpty() && currentprojectID == projectID) {
            Log.i(TAG, "readViewData: Data retrieved from DRProjectTracker.")
            return viewData
        }
        return read(projectID)
    }

    @JvmStatic
    fun read(projectID: String?): String {
        Log.i(TAG, "read: $projectID")
        ToolCore.copyToTemp(FileUtils.getInternalStorageDir() + Configs.projectDataFolderDir + projectID + "/view")
        return ProjectDecryptor.decryptProjectFile(ToolCore.getTempFilePath("view"))
    }
}
