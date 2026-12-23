package com.cumifork.moondevicespoof

import android.content.ContentResolver
import android.media.MediaDrm
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XSharedPreferences
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.util.TimeZone

class MainHook : IXposedHookLoadPackage {

    private fun hexToBytes(hex: String): ByteArray {
        val clean = if (hex.length % 2 == 0) hex else "0$hex"
        return ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.whatsapp" && lpparam.packageName != "com.whatsapp.w4b") return

        val prefs = XSharedPreferences("com.cumifork.moondevicespoof", "spoof_prefs")
        prefs.makeWorldReadable()
        prefs.reload()

        val androidId = prefs.getString("android_id", null) ?: return
        val widevineHex = prefs.getString("widevine_id", null)
        val operatorName = prefs.getString("operator_name", null)
        val mccMnc = prefs.getString("mcc_mnc", null)
        val iso = prefs.getString("iso", null)
        val timezone = prefs.getString("timezone", null)
        val serial = prefs.getString("serial", null)
        val imsi = prefs.getString("imsi", null)
        val iccid = prefs.getString("iccid", null)

        val brand = prefs.getString("dev_brand", null)
        val manufacturer = prefs.getString("dev_manufacturer", null)
        val model = prefs.getString("dev_model", null)
        val device = prefs.getString("dev_device", null)
        val product = prefs.getString("dev_product", null)
        val board = prefs.getString("dev_board", null)
        val hardware = prefs.getString("dev_hardware", null)
        val fingerprint = prefs.getString("dev_fingerprint", null)
        val buildId = prefs.getString("dev_build_id", null)

        // 1. Hook SSAID (ANDROID_ID)
        val ssaidHook = object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                if (param.args.size >= 2 && param.args[1] == Settings.Secure.ANDROID_ID) {
                    param.result = androidId
                }
            }
        }
        XposedHelpers.findAndHookMethod(
            Settings.Secure::class.java, "getString",
            ContentResolver::class.java, String::class.java, ssaidHook
        )
        XposedHelpers.findAndHookMethod(
            Settings.System::class.java, "getString",
            ContentResolver::class.java, String::class.java, ssaidHook
        )

        // 2. Hook Widevine DRM Device Unique ID
        if (!widevineHex.isNullOrEmpty()) {
            val drmBytes = hexToBytes(widevineHex)
            XposedHelpers.findAndHookMethod(
                MediaDrm::class.java, "getPropertyByteArray",
                String::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        if (param.args[0] == MediaDrm.PROPERTY_DEVICE_UNIQUE_ID) {
                            param.result = drmBytes.clone()
                        }
                    }
                }
            )
        }

        // 3. Hook Build.* & Serial
        if (!brand.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "BRAND", brand)
        if (!manufacturer.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "MANUFACTURER", manufacturer)
        if (!model.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "MODEL", model)
        if (!device.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "DEVICE", device)
        if (!product.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "PRODUCT", product)
        if (!board.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "BOARD", board)
        if (!hardware.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "HARDWARE", hardware)
        if (!fingerprint.isNullOrEmpty()) XposedHelpers.setStaticObjectField(Build::class.java, "FINGERPRINT", fingerprint)
        if (!buildId.isNullOrEmpty()) {
            XposedHelpers.setStaticObjectField(Build::class.java, "ID", buildId)
            XposedHelpers.setStaticObjectField(Build::class.java, "DISPLAY", buildId)
        }
        if (!serial.isNullOrEmpty()) {
            XposedHelpers.setStaticObjectField(Build::class.java, "SERIAL", serial)
            XposedHelpers.findAndHookMethod(Build::class.java, "getSerial", constantHook(serial))
        }

        // 4. Hook android.os.SystemProperties khusus di proses WhatsApp agar konsisten dengan Build & SIM
        val propMap = mutableMapOf<String, String>()
        if (!brand.isNullOrEmpty()) {
            propMap["ro.product.brand"] = brand
            propMap["ro.product.system.brand"] = brand
            propMap["ro.product.vendor.brand"] = brand
        }
        if (!manufacturer.isNullOrEmpty()) {
            propMap["ro.product.manufacturer"] = manufacturer
            propMap["ro.product.system.manufacturer"] = manufacturer
            propMap["ro.product.vendor.manufacturer"] = manufacturer
        }
        if (!model.isNullOrEmpty()) {
            propMap["ro.product.model"] = model
            propMap["ro.product.system.model"] = model
            propMap["ro.product.vendor.model"] = model
        }
        if (!device.isNullOrEmpty()) {
            propMap["ro.product.device"] = device
            propMap["ro.product.system.device"] = device
            propMap["ro.product.vendor.device"] = device
        }
        if (!product.isNullOrEmpty()) {
            propMap["ro.product.name"] = product
            propMap["ro.build.product"] = product
        }
        if (!fingerprint.isNullOrEmpty()) {
            propMap["ro.build.fingerprint"] = fingerprint
            propMap["ro.system.build.fingerprint"] = fingerprint
            propMap["ro.vendor.build.fingerprint"] = fingerprint
        }
        if (!serial.isNullOrEmpty()) {
            propMap["ro.serialno"] = serial
            propMap["ro.boot.serialno"] = serial
        }
        if (!mccMnc.isNullOrEmpty()) {
            propMap["gsm.sim.operator.numeric"] = mccMnc
            propMap["gsm.operator.numeric"] = mccMnc
        }
        if (!operatorName.isNullOrEmpty()) {
            propMap["gsm.sim.operator.alpha"] = operatorName
            propMap["gsm.operator.alpha"] = operatorName
        }
        if (!iso.isNullOrEmpty()) {
            propMap["gsm.sim.operator.iso-country"] = iso
            propMap["gsm.operator.iso-country"] = iso
        }

        val sysPropCls = XposedHelpers.findClassIfExists("android.os.SystemProperties", lpparam.classLoader)
        if (sysPropCls != null && propMap.isNotEmpty()) {
            XposedBridge.hookAllMethods(sysPropCls, "get", object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (param.args.isNotEmpty()) {
                        val key = param.args[0] as? String ?: return
                        val spoofed = propMap[key]
                        if (spoofed != null) {
                            param.result = spoofed
                        }
                    }
                }
            })
        }

        // 5. Hook TelephonyManager (SIM & Operator)
        val tm = TelephonyManager::class.java
        if (!operatorName.isNullOrEmpty()) {
            XposedBridge.hookAllMethods(tm, "getSimOperatorName", constantHook(operatorName))
            XposedBridge.hookAllMethods(tm, "getNetworkOperatorName", constantHook(operatorName))
        }
        if (!mccMnc.isNullOrEmpty()) {
            XposedBridge.hookAllMethods(tm, "getSimOperator", constantHook(mccMnc))
            XposedBridge.hookAllMethods(tm, "getNetworkOperator", constantHook(mccMnc))
        }
        if (!iso.isNullOrEmpty()) {
            XposedBridge.hookAllMethods(tm, "getSimCountryIso", constantHook(iso))
            XposedBridge.hookAllMethods(tm, "getNetworkCountryIso", constantHook(iso))
        }
        if (!imsi.isNullOrEmpty()) {
            XposedBridge.hookAllMethods(tm, "getSubscriberId", constantHook(imsi))
        }
        if (!iccid.isNullOrEmpty()) {
            XposedBridge.hookAllMethods(tm, "getSimSerialNumber", constantHook(iccid))
        }
        XposedBridge.hookAllMethods(tm, "getLine1Number", constantHook(""))
        XposedBridge.hookAllMethods(tm, "getSimState", intHook(TelephonyManager.SIM_STATE_READY))
        XposedBridge.hookAllMethods(tm, "getPhoneType", intHook(TelephonyManager.PHONE_TYPE_GSM))

        // 6. Hook Java TimeZone di proses WhatsApp
        if (!timezone.isNullOrEmpty()) {
            val tzObj = TimeZone.getTimeZone(timezone)
            XposedHelpers.findAndHookMethod(TimeZone::class.java, "getDefault", object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    param.result = tzObj.clone()
                }
            })
        }
    }

    private fun constantHook(value: String): XC_MethodHook = object : XC_MethodHook() {
        override fun afterHookedMethod(param: MethodHookParam) {
            param.result = value
        }
    }

    private fun intHook(value: Int): XC_MethodHook = object : XC_MethodHook() {
        override fun afterHookedMethod(param: MethodHookParam) {
            param.result = value
        }
    }
}
