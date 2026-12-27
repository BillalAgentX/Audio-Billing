package com.bextorstudio.audiobilling

import android.app.Application
import com.bextorstudio.audiobilling.data.billing.ProductRepository

class BillingApplication : Application() {
    lateinit var productRepository: ProductRepository
        private set

    override fun onCreate() {
        super.onCreate()
        productRepository = ProductRepository(this)
    }
}
