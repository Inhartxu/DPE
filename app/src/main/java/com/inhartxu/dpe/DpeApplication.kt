package com.inhartxu.dpe

import android.app.Application
import com.inhartxu.dpe.log.AppLog

// Se ejecuta antes que cualquier pantalla: así los errores de arranque también quedan registrados.
class DpeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppLog.init(this)
    }
}
