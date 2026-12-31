package com.mpdacey.android.agesignal

import com.google.android.play.agesignals.*
import com.google.android.play.agesignals.model.AgeRangeSource
import com.google.android.play.agesignals.model.AgeSignalsErrorCode
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature
import com.google.android.play.agesignals.model.SignificantChangeStatus
import com.google.android.play.agesignals.testing.FakeAgeSignalsManager
import com.mpdacey.android.agesignal.signals.AgeSignals
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot
import com.mpdacey.android.agesignal.signals.getSignals
import org.godotengine.godot.GodotActivity
import java.util.Date

class GodotAndroidPlugin(godot: Godot): GodotPlugin(godot) {

    override fun getPluginName() = BuildConfig.GODOT_PLUGIN_NAME
    override fun getPluginSignals(): Set<SignalInfo?> {
        return getSignals()
    }

    @UsedByGodot
    fun requestAgeSignal() {
        val currentActivity = activity!!
        val manager = AgeSignalsManagerFactory.create(currentActivity.applicationContext)

        manager.getApplicableAgeFeatures(ApplicableAgeFeaturesRequest.builder().build())
            .addOnSuccessListener { featuresResult ->
                handleSignal(featuresResult, manager, (currentActivity as GodotActivity))
            }
            .addOnFailureListener {
                emitFailedSignal()
            }
    }

    @UsedByGodot
    fun requestTestAgeSignal(case: Int) {
        val currentActivity = (activity!! as GodotActivity)
        // Test cases from: https://developer.android.com/google/play/age-signals/test-age-signals-api
        when (case) {
            // Check applicable age features (mandatory sharing)
            0 -> {
                emitSignal(
                    AgeSignals.printInfo,
                    "Expects error message: In handleSignal - requestAgeSignalsAccess failed"
                )

                val fakeFeaturesResult = ApplicableAgeFeaturesResult.builder()
                    .setFeatures(setOf(ApplicableAgeFeature.MANDATORY_SHARING)) // or emptySet()
                    .build()

                val manager = FakeAgeSignalsManager()
                manager.setNextApplicableAgeFeaturesResult(fakeFeaturesResult)
                manager.getApplicableAgeFeatures(ApplicableAgeFeaturesRequest.builder().build())
                    .addOnSuccessListener { featuresResult ->
                        handleSignal(featuresResult, manager, currentActivity)
                    }
            }
            // Request access (user shared age)
            1 -> {
                emitSignal(
                    AgeSignals.printInfo,
                    "Expects error message: In handleAgeAccessResult - checkAgeSignals failed"
                )

                val fakeAccessResult = AgeSignalsAccessResult.builder()
                    .setAgeSignalsStatus(AgeSignalsStatus.SHARED) // or NOT_SHARED
                    .build()

                val manager = FakeAgeSignalsManager()
                manager.setNextAgeSignalsAccessResult(fakeAccessResult)
                manager.requestAgeSignalsAccess(
                    AgeSignalsAccessRequest.builder()
                        .setActivity(currentActivity)
                        .build()
                )
                    .addOnSuccessListener { accessResult ->
                        handleAgeAccessResult(manager, accessResult)
                    }
            }
            // Request access (user didn't share age)
            2 -> {
                val fakeAccessResult = AgeSignalsAccessResult.builder()
                    .setAgeSignalsStatus(AgeSignalsStatus.NOT_SHARED)
                    .build()

                val manager = FakeAgeSignalsManager()
                manager.setNextAgeSignalsAccessResult(fakeAccessResult)
                manager.requestAgeSignalsAccess(
                    AgeSignalsAccessRequest.builder()
                        .setActivity(currentActivity)
                        .build()
                )
                    .addOnSuccessListener { accessResult ->
                        handleAgeAccessResult(manager, accessResult)
                    }
            }
            // Verified adult (18+ years)
            3 -> {
                val fakeVerifiedUser = AgeSignalsResult.builder()
                    .setAgeRangeSource(AgeRangeSource.TIER_D)
                    .setAgeLower(18)
                    .build()

                val manager = FakeAgeSignalsManager()
                manager.setNextAgeSignalsResult(fakeVerifiedUser)
                manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                    .addOnSuccessListener{ result ->
                        handleAgeSignalsResult(result)
                    }
            }
            // Supervised minor (13-15 years old)
            4 -> {
                val fakeSupervisedUser = AgeSignalsResult.builder()
                    .setAgeRangeSource(AgeRangeSource.TIER_B)
                    .setAgeLower(13)
                    .setAgeUpper(15)
                    .setInstallId("fake_install_id_123")
                    .build()

                val manager = FakeAgeSignalsManager()
                manager.setNextAgeSignalsResult(fakeSupervisedUser)
                manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                    .addOnSuccessListener{ result ->
                        handleAgeSignalsResult(result)
                    }
            }
            // Supervised minor with pending significant change
            5 -> {
                val fakePendingChangeUser = AgeSignalsResult.builder()
                    .setAgeRangeSource(AgeRangeSource.TIER_B)
                    .setAgeLower(13)
                    .setAgeUpper(15)
                    .setSignificantChangeStatus(SignificantChangeStatus.PENDING)
                    .setInstallId("fake_install_id_123")
                    .build()

                val manager = FakeAgeSignalsManager()
                manager.setNextAgeSignalsResult(fakePendingChangeUser)
                manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                    .addOnSuccessListener{ result ->
                        handleAgeSignalsResult(result)
                    }
            }
            // Supervised minor with approved significant change
            6 -> {
                val fakeApprovedChangeUser = AgeSignalsResult.builder()
                    .setAgeRangeSource(AgeRangeSource.TIER_B)
                    .setAgeLower(13)
                    .setAgeUpper(15)
                    .setSignificantChangeStatus(SignificantChangeStatus.APPROVED)
                    .setSignificantChangeApprovalDate(Date(1777939200000L)) // e.g., 2026-05-01
                    .setInstallId("fake_install_id_123")
                    .build()

                val manager = FakeAgeSignalsManager()
                manager.setNextAgeSignalsResult(fakeApprovedChangeUser)
                manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                    .addOnSuccessListener{ result ->
                        handleAgeSignalsResult(result)
                    }
            }
            // Simulating API exceptions
            7 -> {
                val manager = FakeAgeSignalsManager()
                manager.setNextAgeSignalsException(AgeSignalsException(AgeSignalsErrorCode.NETWORK_ERROR))
                manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                    .addOnFailureListener {
                        emitFailedSignal()
                    }
            }
        }
    }

    fun handleSignal(featuresResult: ApplicableAgeFeaturesResult, manager: AgeSignalsManager, currentActivity: GodotActivity) {
        if (!featuresResult.features().contains(ApplicableAgeFeature.MANDATORY_SHARING)) {
            emitSignal(
                AgeSignals.ageRequestResponded.name,
                "NOT_REQUIRED", -1, 1
            )
            return
        }

        val accessRequest = AgeSignalsAccessRequest.builder()
            .setActivity(currentActivity)
            .build()

        manager.requestAgeSignalsAccess(accessRequest)
            .addOnSuccessListener { accessResult ->
                handleAgeAccessResult(manager, accessResult)
            }
            .addOnFailureListener {
                emitSignal(
                    AgeSignals.printInfo,
                    "In handleSignal - requestAgeSignalsAccess failed"
                )
                emitFailedSignal()
            }
    }

    fun handleAgeAccessResult(manager: AgeSignalsManager, accessResult: AgeSignalsAccessResult?){
        if (accessResult == null){
            emitFailedSignal()
            return
        }

        if (accessResult.ageSignalsStatus() == AgeSignalsStatus.SHARED) {
            manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                .addOnSuccessListener{ result ->
                    handleAgeSignalsResult(result)
                }
                .addOnFailureListener {
                    emitSignal(
                        AgeSignals.printInfo,
                        "In handleAgeAccessResult - checkAgeSignals failed"
                    )
                    emitFailedSignal()
                }
        } else {
            emitSignal(
                AgeSignals.ageRequestResponded.name,
                "NOT_SHARED", -1, 1
            )
        }
    }

    fun handleAgeSignalsResult(result: AgeSignalsResult?){
        emitSignal(
            AgeSignals.ageRequestResponded.name,
            "SHARED",
            result?.ageLower() ?: -1,
            result?.ageUpper() ?: 1
        )
    }

    fun emitFailedSignal(){
        emitSignal(
            AgeSignals.ageRequestResponded.name,
            "FAILED", -1, 1
        )
    }
}