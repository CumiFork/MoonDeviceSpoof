package com.cumifork.moondevicespoof

import android.content.Context
import android.content.SharedPreferences
import java.security.SecureRandom

data class CountryPreset(
    val code: String,
    val label: String,
    val operatorName: String,
    val mccMnc: String,
    val iso: String,
    val timezone: String,
    val localeTag: String
)

data class DeviceProfile(
    val brand: String,
    val manufacturer: String,
    val model: String,
    val device: String,
    val product: String,
    val board: String,
    val hardware: String,
    val fingerprint: String,
    val buildId: String
)

object PresetManager {
    val PRESETS = mapOf(
        "ml" to CountryPreset("ml", "Mali (+223)", "Orange ML", "61002", "ml", "Africa/Bamako", "fr-ML"),
        "gr" to CountryPreset("gr", "Yunani (+30)", "COSMOTE", "20201", "gr", "Europe/Athens", "el-GR"),
        "ps" to CountryPreset("ps", "Palestina (+970)", "Jawwal", "42505", "ps", "Asia/Gaza", "ar-PS"),
        "iq" to CountryPreset("iq", "Irak (+964)", "Zain IQ", "41820", "iq", "Asia/Baghdad", "ar-IQ"),
        "gh" to CountryPreset("gh", "Ghana (+233)", "MTN Ghana", "62001", "gh", "Africa/Accra", "en-GH"),
        "ci" to CountryPreset("ci", "Pantai Gading (+225)", "Orange CI", "61203", "ci", "Africa/Abidjan", "fr-CI"),
        "gn" to CountryPreset("gn", "Guinea (+224)", "Orange GN", "61101", "gn", "Africa/Conakry", "fr-GN"),
        "sl" to CountryPreset("sl", "Sierra Leone (+232)", "Orange SL", "61901", "sl", "Africa/Freetown", "en-SL"),
        "ye" to CountryPreset("ye", "Yaman (+967)", "Yemen Mobile", "42103", "ye", "Asia/Aden", "ar-YE"),
        "sd" to CountryPreset("sd", "Sudan (+249)", "Zain SD", "63401", "sd", "Africa/Khartoum", "ar-SD"),
        "gt" to CountryPreset("gt", "Guatemala (+502)", "Tigo GT", "70401", "gt", "America/Guatemala", "es-GT"),
        "dj" to CountryPreset("dj", "Djibouti (+253)", "Evatis", "63801", "dj", "Africa/Djibouti", "fr-DJ"),
        "sv" to CountryPreset("sv", "El Salvador (+503)", "Tigo SV", "70603", "sv", "America/El_Salvador", "es-SV"),
        "sr" to CountryPreset("sr", "Suriname (+597)", "Telesur", "74602", "sr", "America/Paramaribo", "nl-SR"),
        "la" to CountryPreset("la", "Laos (+856)", "Unitel", "45701", "la", "Asia/Vientiane", "en-US"),
        "tw" to CountryPreset("tw", "Taiwan (+886)", "Chunghwa Telecom", "46692", "tw", "Asia/Taipei", "zh-TW"),
        "pk" to CountryPreset("pk", "Pakistan (+92)", "Jazz", "41001", "pk", "Asia/Karachi", "en-PK"),
        "id" to CountryPreset("id", "Indonesia (+62)", "Telkomsel", "51010", "id", "Asia/Jakarta", "id-ID")
    )

    val DEVICES = listOf(
        DeviceProfile("samsung", "samsung", "SM-A546E", "a54x", "a54xnsxx", "s5e8835", "exynos1380",
            "samsung/a54xnsxx/a54x:14/UP1A.231005.007/A546EXXS7CXD1:user/release-keys", "UP1A.231005.007"),
        DeviceProfile("samsung", "samsung", "SM-A346E", "a34x", "a34xnsxx", "mt6877", "mt6877",
            "samsung/a34xnsxx/a34x:14/UP1A.231005.007/A346EXXS6CXC2:user/release-keys", "UP1A.231005.007"),
        DeviceProfile("samsung", "samsung", "SM-S911B", "dm1q", "dm1qxxx", "kalama", "qcom",
            "samsung/dm1qxxx/dm1q:14/UP1A.231005.007/S911BXXS5CXE1:user/release-keys", "UP1A.231005.007"),
        DeviceProfile("Redmi", "Xiaomi", "23129RAA4G", "sapphire", "sapphire_global", "bengal", "qcom",
            "Redmi/sapphire_global/sapphire:14/UKQ1.230917.001/V816.0.4.0.UNGMIXM:user/release-keys", "UKQ1.230917.001"),
        DeviceProfile("Redmi", "Xiaomi", "23021RAA2Y", "tapas", "tapas_global", "bengal", "qcom",
            "Redmi/tapas_global/tapas:14/UKQ1.230917.001/V816.0.5.0.UMTMIXM:user/release-keys", "UKQ1.230917.001"),
        DeviceProfile("POCO", "Xiaomi", "23122PCD1G", "garnet", "garnet_global", "parrot", "qcom",
            "POCO/garnet_global/garnet:14/UKQ1.231003.002/V816.0.7.0.UNRMIXM:user/release-keys", "UKQ1.231003.002"),
        DeviceProfile("google", "Google", "Pixel 8", "shiba", "shiba", "shiba", "shiba",
            "google/shiba/shiba:14/AP2A.240805.005/12025142:user/release-keys", "AP2A.240805.005"),
        DeviceProfile("google", "Google", "Pixel 7a", "lynx", "lynx", "lynx", "lynx",
            "google/lynx/lynx:14/AP2A.240805.005/12025142:user/release-keys", "AP2A.240805.005"),
        DeviceProfile("OPPO", "OPPO", "CPH2531", "OP594DL1", "CPH2531", "mt6877", "mt6877",
            "OPPO/CPH2531/OP594DL1:14/UP1A.231005.007/T.183e4a2-1:user/release-keys", "UP1A.231005.007"),
        DeviceProfile("realme", "realme", "RMX3771", "RE58B2L1", "RMX3771", "mt6877", "mt6877",
            "realme/RMX3771/RE58B2L1:14/UP1A.231005.007/T.17f2c11-1:user/release-keys", "UP1A.231005.007")
    )

    private val rng = SecureRandom()

    @Suppress("DEPRECATION")
    fun getPrefs(context: Context): SharedPreferences {
        return try {
            context.getSharedPreferences("spoof_prefs", Context.MODE_WORLD_READABLE)
        } catch (_: SecurityException) {
            context.getSharedPreferences("spoof_prefs", Context.MODE_PRIVATE)
        }
    }

    private fun randomHex(bytesLen: Int): String {
        val b = ByteArray(bytesLen)
        rng.nextBytes(b)
        return b.joinToString("") { "%02x".format(it) }
    }

    private fun randomDigits(len: Int): String =
        (1..len).map { rng.nextInt(10) }.joinToString("")

    private fun randomAlphaNum(len: Int): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..len).map { chars[rng.nextInt(chars.length)] }.joinToString("")
    }

    fun rotate(context: Context, countryCode: String): Map<String, String> {
        val preset = PRESETS[countryCode.lowercase()] ?: PRESETS["ml"]!!
        val dev = DEVICES[rng.nextInt(DEVICES.size)]
        val androidId = randomHex(8)
        val widevineId = randomHex(32)
        val serial = randomAlphaNum(10)
        val imsi = preset.mccMnc + randomDigits(15 - preset.mccMnc.length)
        val iccid = "89" + randomDigits(17)

        val prefs = getPrefs(context)
        prefs.edit()
            .putString("country", preset.code)
            .putString("operator_name", preset.operatorName)
            .putString("mcc_mnc", preset.mccMnc)
            .putString("iso", preset.iso)
            .putString("timezone", preset.timezone)
            .putString("locale_tag", preset.localeTag)
            .putString("android_id", androidId)
            .putString("widevine_id", widevineId)
            .putString("serial", serial)
            .putString("imsi", imsi)
            .putString("iccid", iccid)
            .putString("dev_brand", dev.brand)
            .putString("dev_manufacturer", dev.manufacturer)
            .putString("dev_model", dev.model)
            .putString("dev_device", dev.device)
            .putString("dev_product", dev.product)
            .putString("dev_board", dev.board)
            .putString("dev_hardware", dev.hardware)
            .putString("dev_fingerprint", dev.fingerprint)
            .putString("dev_build_id", dev.buildId)
            .commit()

        return mapOf(
            "country" to preset.label,
            "device" to "${dev.brand} ${dev.model}",
            "operator" to "${preset.operatorName} (${preset.mccMnc})",
            "timezone" to preset.timezone,
            "locale" to preset.localeTag,
            "android_id" to androidId,
            "widevine_id" to widevineId.take(16) + "...",
            "serial" to serial
        )
    }
}
