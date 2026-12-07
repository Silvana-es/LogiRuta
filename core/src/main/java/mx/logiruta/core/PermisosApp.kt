package mx.logiruta.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

/** Utilidades para consultar los permisos que la app declara en su manifiesto. */
object PermisosApp {

    @Suppress("DEPRECATION")
    fun declarados(context: Context): Set<String> {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= 33) {
            pm.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
            )
        } else {
            pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        }
        return info.requestedPermissions?.toSet() ?: emptySet()
    }
}
