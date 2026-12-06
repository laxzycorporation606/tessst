package com.archerx.ide.features.setup

import android.content.Context
import com.archerx.ide.features.library.DRFeatureManager
import com.archerx.ide.features.settings.DRSettings
import com.archerx.ide.core.blocks.IDBlockFirebase
import com.archerx.ide.core.blocks.IDBlockShizuku
import mod.hilal.saif.activities.tools.ConfigActivity
import com.archerx.ide.R

object DRSetup {
    @JvmStatic
    fun startUp(context : Context) {
        DRFeatureManager.forMinSDK = context.resources.getInteger(R.integer.for_min_sdk)
        DRFeatureManager.isAllowRelease = context.resources.getBoolean(R.bool.enable_relase_app)
        DRFeatureManager.isAllowR8 = context.resources.getBoolean(R.bool.enable_r8)
        runCatching {
            IDBlockShizuku.registerLabels(context)
            IDBlockFirebase.registerLabels(context)
        }
    }

    @JvmStatic
    fun startNow(context : Context) {
        DRSettings.getIsFirstSetup(context) { isFirst ->
            if (isFirst) {
                DRSettings.setIsFirstSetup(context, false)
                if (DRFeatureManager.forMinSDK >= 33) {
                    ConfigActivity.setSetting(ConfigActivity.SETTING_SHOW_BUILT_IN_BLOCKS, true)
                } else {
                    DRSettings.setAutoCleanUpAfterBuild(context, false)
                }
            }
        }
    }
}