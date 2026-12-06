package com.archerx.ide.features.java.generator

import com.archerx.ide.features.java.generator.DRJavaCodeGenerator.castToIntIfNeeded

object DRObjectAnimatorCodeGenerator {
    @JvmStatic
    fun objectanimatorSetDuration(targetId: String, duration: String): String {
        return "${targetId}.setDuration(${castToIntIfNeeded(duration)});"
    }
}