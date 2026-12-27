package com.northfield.formantdeck

import android.app.Application
import com.google.firebase.FirebaseApp
import com.northfield.formantdeck.audio.ShadowingAudioController
import com.northfield.formantdeck.billing.EntitlementRepository
import com.northfield.formantdeck.billing.PlayBillingEntitlementRepository
import com.northfield.formantdeck.cloud.CloudSyncManager
import com.northfield.formantdeck.cloud.PhonemeAiCoach
import com.northfield.formantdeck.data.FormantDatabase
import com.northfield.formantdeck.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class FormantDeckApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    val database: FormantDatabase by lazy { FormantDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val audioController: ShadowingAudioController by lazy { ShadowingAudioController(this, applicationScope) }
    val entitlementRepository: EntitlementRepository by lazy {
        PlayBillingEntitlementRepository(this, preferencesRepository, applicationScope)
    }
    val phonemeAiCoach: PhonemeAiCoach by lazy { PhonemeAiCoach(this) }
    val cloudSyncManager: CloudSyncManager by lazy {
        CloudSyncManager(this, database.formantDao())
    }

    override fun onCreate() {
        super.onCreate()
        // Safe initialization when google-services.json is absent in PR CI.
        runCatching {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        }
    }
}
