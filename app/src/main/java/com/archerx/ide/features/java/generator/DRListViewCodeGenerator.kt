package com.archerx.ide.features.java.generator

import com.archerx.ide.features.java.generator.DRJavaCodeGenerator.castToIntIfNeeded

object DRListViewCodeGenerator {
    @JvmStatic
    fun listSmoothScrollTo(targetId: String, position: String): String {
        return "${targetId}.smoothScrollToPosition(${castToIntIfNeeded(position)});"
    }
}