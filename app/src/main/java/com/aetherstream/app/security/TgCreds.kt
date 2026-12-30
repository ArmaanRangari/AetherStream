package com.aetherstream.app.security

import com.aetherstream.app.BuildConfig

object TgCreds {
    fun apiId(): Int = BuildConfig.TG_A xor BuildConfig.TG_B

    fun apiHash(): String {
        val m = BuildConfig.TG_C
        val e = BuildConfig.TG_D
        if (e.isEmpty() || m.size != e.size) return ""
        val out = ByteArray(e.size) { i -> (e[i] xor m[i]).toByte() }
        return String(out, Charsets.UTF_8)
    }
}