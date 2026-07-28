package com.nobby.dashboard.data.pref

import android.content.Context
import android.content.SharedPreferences

object AuthPref {

    private const val PREF_NAME = "nobby_auth_pref"
    private const val KEY_KODE_AKUN = "kode_akun"
    private const val KEY_LOGIN_TIME = "login_time"
    private const val KEY_DEPARTEMEN = "departemen"

    private fun pref(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveLogin(context: Context, kodeAkun: String, departemen: String) {
        pref(context).edit()
            .putString(KEY_KODE_AKUN, kodeAkun)
            .putString(KEY_DEPARTEMEN, departemen)
            .putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
            .apply()
    }

    fun getKodeAkun(context: Context): String? {
        return pref(context).getString(KEY_KODE_AKUN, null)
    }

    fun getNama(context: Context): String? {
        val pref = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
        return pref.getString("nama", null)
    }

    fun getDepartemen(context: Context): String? {
        return pref(context).getString(KEY_DEPARTEMEN, null)
    }

    fun isLoginExpired(context: Context): Boolean {
        val loginTime = pref(context).getLong(KEY_LOGIN_TIME, 0L)

        // contoh: expired setelah 24 jam
        val expiredTime = 24 * 60 * 60 * 1000L
        return System.currentTimeMillis() - loginTime > expiredTime
    }

    fun logout(context: Context) {
        pref(context).edit().clear().apply()
    }
}
