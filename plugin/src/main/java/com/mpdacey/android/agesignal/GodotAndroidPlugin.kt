package com.mpdacey.android.agesignal

import com.google.android.play.agesignals.*
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature
import com.google.android.play.agesignals.testing.FakeAgeSignalsManager
import com.mpdacey.android.agesignal.signals.AgeSignals
import org.godotengine.godot.Godot
import org.godotengine.godot.plugin.GodotPlugin
import org.godotengine.godot.plugin.SignalInfo
import org.godotengine.godot.plugin.UsedByGodot
import com.mpdacey.android.agesignal.signals.getSignals
import org.godotengine.godot.GodotActivity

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
                emitFailedSignal()
            }
    }

    fun handleAgeAccessResult(manager: AgeSignalsManager, accessResult: AgeSignalsAccessResult?){
        if (accessResult == null){
            emitFailedSignal()
            return
        }

        if (accessResult?.ageSignalsStatus() == AgeSignalsStatus.SHARED) {
            manager.checkAgeSignals(AgeSignalsRequest.builder().build())
                .addOnSuccessListener{ result ->
                    handleAgeSignalsResult(result)
                }
                .addOnFailureListener {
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
        if (result == null){
            emitFailedSignal()
            return
        }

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