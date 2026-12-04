package com.helpshift.liteyagami.storage

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager

class AppStorage(c: Context?) {
    private val storage: SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(c)

    fun storageGet(key: String?): String? {
        return storageGet(key, "")
    }

    fun storageGet(key: String?, defaultValue: String?): String? {
        return storage.getString(key, defaultValue)
    }

    fun storageGetBoolean(key: String?): Boolean {
        return storage.getBoolean(key, false)
    }

    fun storageGetBoolean(key: String?, defaultVal: Boolean): Boolean {
        return storage.getBoolean(key, defaultVal)
    }

    fun storageSet(key: String?, data: String?) {
        val editor = storage.edit()
        editor.putString(key, data)
        editor.commit()
    }

    fun storageSet(key: String?, data: Boolean) {
        val editor = storage.edit()
        editor.putBoolean(key, data)
        editor.commit()
    }

    fun clear(key: String?) {
        val editor = storage.edit()
        editor.remove(key)
        editor.commit()
    }
}
