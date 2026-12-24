package com.yahyasleem.oracle.app

import android.app.Application

/** Owns application-scoped dependencies for the lifetime of the process. */
class OracleApplication : Application() {
    lateinit var container: OracleAppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = OracleAppContainer.fromContext(this)
    }
}
