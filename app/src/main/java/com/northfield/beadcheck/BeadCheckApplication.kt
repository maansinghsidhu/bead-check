package com.northfield.beadcheck

import android.app.Application
import com.northfield.beadcheck.data.billing.PlayBillingRepository

class BeadCheckApplication : Application() {
    val billingRepository: PlayBillingRepository by lazy {
        PlayBillingRepository(this)
    }

    override fun onCreate() {
        super.onCreate()
        billingRepository.start()
    }
}
