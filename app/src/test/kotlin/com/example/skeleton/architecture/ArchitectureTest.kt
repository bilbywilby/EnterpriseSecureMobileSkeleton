package com.example.skeleton.architecture

import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.Test

class ArchitectureTest {
    private val classes = ClassFileImporter().importPackages("com.example.skeleton.core.domain")

    @Test
    fun domainLayerHasNoAndroidOrOuterLayerDependencies() {
        noClasses()
            .that().resideInAPackage("com.example.skeleton.core.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "android..",
                "androidx..",
                "com.example.skeleton.core.data..",
                "com.example.skeleton.core.database..",
                "com.example.skeleton.core.security..",
            )
            .check(classes)
    }
}
