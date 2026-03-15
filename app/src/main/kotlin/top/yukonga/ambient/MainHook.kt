package top.yukonga.ambient

import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.callbacks.XC_LoadPackage
import io.github.kyuubiran.ezxhelper.android.logging.Logger
import io.github.kyuubiran.ezxhelper.core.finder.MethodFinder
import io.github.kyuubiran.ezxhelper.core.helper.ObjectHelper.`-Static`.objectHelper
import io.github.kyuubiran.ezxhelper.xposed.EzXposed
import io.github.kyuubiran.ezxhelper.xposed.dsl.HookFactory.`-Static`.createBeforeHook

class MainHook : IXposedHookLoadPackage {

    companion object {
        private const val REASON_SENSOR_PICKUP = 3
        private const val REASON_SENSOR_TAP = 9
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        EzXposed.initHandleLoadPackage(lpparam)
        Logger.tag = "AmbientHook"
        when (lpparam.packageName) {
            "com.android.systemui" -> {
                try {
                    Logger.i("Hook initialization")
                    hookGentleWakeUp()
                    Logger.i("Hook initialized successfully")
                } catch (t: Throwable) {
                    Logger.e("Failed to initialize hook", t)
                }
            }

            else -> return
        }
    }

    private fun hookGentleWakeUp() {
        MethodFinder.fromClass("com.android.systemui.doze.DozeTriggers")
            .filterByName("gentleWakeUp")
            .filterByParamTypes(Int::class.javaPrimitiveType)
            .first()
            .createBeforeHook { param ->
                val reason = param.args[0] as Int
                if (reason == REASON_SENSOR_PICKUP || reason == REASON_SENSOR_TAP) {
                    val reasonName = if (reason == REASON_SENSOR_PICKUP) "pickup" else "tap"
                    Logger.d("Intercepted gentleWakeUp, reason: $reasonName, requesting pulse instead")
                    try {
                        param.thisObject.objectHelper {
                            invokeMethodBestMatch("requestPulse", null, reason, true, null)
                        }
                    } catch (e: Exception) {
                        Logger.e("requestPulse failed", e)
                    }
                    param.result = null
                }
            }
    }
}
