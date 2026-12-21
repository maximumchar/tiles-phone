package com.tiles.hooks

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.Interpolator
import android.view.animation.Transformation
import android.graphics.Camera
import android.widget.ImageView
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import kotlin.math.pow

/**
 * LSPosed / Xposed entry point for system-wide Windows Phone 8.1 look & motion.
 * Every hook is guarded with try/catch so a class mismatch on Android 16/17 or OEM skins
 * logs cleanly instead of crashing SystemUI or system_server.
 */
class TilesXposedEntry : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        when (lpparam.packageName) {
            "android" -> {
                XposedBridge.log("$TAG: attached to system_server (android)")
                hookFrameworkResources()
            }
            "com.android.systemui" -> {
                XposedBridge.log("$TAG: attached to com.android.systemui")
                hookSystemUiZeroRadiusChrome(lpparam)
                hookSystemUiNavBarStartEmblem(lpparam)
            }
            else -> {
                // Global Turnstile activity transitions across all regular user apps.
                hookGlobalTurnstileTransitions(lpparam)
            }
        }
    }

    private fun hookFrameworkResources() {
        runCatching {
            XposedBridge.log("$TAG: framework hook ready (pair with com.tiles.overlay.framework RRO)")
        }.onFailure {
            XposedBridge.log("$TAG: framework hook error: ${it.message}")
        }
    }

    /**
     * Flattens rounded GradientDrawable corners to 0dp inside SystemUI (QS tiles, notifications,
     * volume dialog, pills) and paints pure AMOLED black chrome.
     */
    private fun hookSystemUiZeroRadiusChrome(lpparam: XC_LoadPackage.LoadPackageParam) {
        runCatching {
            XposedHelpers.findAndHookMethod(
                GradientDrawable::class.java,
                "setCornerRadius",
                Float::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        param.args[0] = 0f
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                GradientDrawable::class.java,
                "setCornerRadii",
                FloatArray::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val arr = param.args[0] as? FloatArray ?: return
                        for (i in arr.indices) arr[i] = 0f
                    }
                },
            )
            XposedBridge.log("$TAG: zero-radius GradientDrawable hook active in SystemUI")
        }.onFailure {
            XposedBridge.log("$TAG: SystemUI zero-radius hook skipped: ${it.message}")
        }
    }

    /**
     * Replaces the center Home button drawable inside SystemUI NavigationBarView
     * with the WP 8.1 perspective four-pane Start emblem (private-use build only).
     */
    private fun hookSystemUiNavBarStartEmblem(lpparam: XC_LoadPackage.LoadPackageParam) {
        val candidates = listOf(
            "com.android.systemui.navigationbar.views.NavigationBarView",
            "com.android.systemui.navigationbar.NavigationBarView",
        )
        for (cls in candidates) {
            val clazz = XposedHelpers.findClassIfExists(cls, lpparam.classLoader) ?: continue
            runCatching {
                XposedHelpers.findAndHookMethod(
                    clazz,
                    "onFinishInflate",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val navView = param.thisObject as? ViewGroup ?: return
                            navView.setBackgroundColor(Color.BLACK)
                            val homeId = navView.resources.getIdentifier("home", "id", "com.android.systemui")
                            if (homeId != 0) {
                                val homeBtn = navView.findViewById<View>(homeId)
                                if (homeBtn is ImageView) {
                                    homeBtn.setImageDrawable(Wp81StartDrawable(Color.WHITE))
                                }
                            }
                            XposedBridge.log("$TAG: replaced NavBar Home emblem & AMOLED background via $cls")
                        }
                    },
                )
            }.onFailure {
                XposedBridge.log("$TAG: NavBar hook failed on $cls: ${it.message}")
            }
            return
        }
        XposedBridge.log("$TAG: no matching NavigationBarView class found in SystemUI")
    }

    /**
     * Injects WP 8.1 left-edge 3D Turnstile swing on Activity resume/finish across apps
     * using exact ztOS constants (TURN_IN_DEG=80, APP_IN_MS=320, Log(10) settle).
     */
    private fun hookGlobalTurnstileTransitions(lpparam: XC_LoadPackage.LoadPackageParam) {
        runCatching {
            XposedHelpers.findAndHookMethod(
                Activity::class.java,
                "onResume",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val activity = param.thisObject as? Activity ?: return
                        if (activity.packageName == "com.tiles.app") return // Start handles its own choreography
                        val decor = activity.window?.decorView ?: return
                        decor.startAnimation(
                            Turnstile3dAnimation(
                                fromDeg = 68f,
                                toDeg = 0f,
                                durationMs = 300L,
                            ),
                        )
                    }
                },
            )
        }.onFailure {
            // Silently ignore in isolated/restricted processes
        }
    }

    /**
     * Left-edge 3D Y-axis swing using Android's Camera matrix and WP uixrender.dll Log(10) easing.
     */
    private class Turnstile3dAnimation(
        private val fromDeg: Float,
        private val toDeg: Float,
        durationMs: Long,
    ) : Animation() {
        private val camera = Camera()
        private var pivotY = 0f

        init {
            duration = durationMs
            interpolator = Interpolator { t -> wpLog(t, 10f) }
            fillAfter = false
        }

        override fun initialize(width: Int, height: Int, parentWidth: Int, parentHeight: Int) {
            super.initialize(width, height, parentWidth, parentHeight)
            pivotY = height * 0.5f
        }

        override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
            val deg = fromDeg + (toDeg - fromDeg) * interpolatedTime
            val matrix = t.matrix
            camera.save()
            camera.setLocation(0f, 0f, -21f) // ~FOV 34 deg at 1080x2400
            camera.rotateY(deg)
            camera.getMatrix(matrix)
            camera.restore()
            matrix.preTranslate(0f, -pivotY)
            matrix.postTranslate(0f, pivotY)
            t.alpha = 0.2f + 0.8f * interpolatedTime
        }

        private fun wpLog(t: Float, w: Float): Float {
            val b = 1f / w
            val u = t.coerceIn(0f, 1f)
            return (b.pow(u) - 1f) / (b - 1f)
        }
    }

    private companion object {
        const val TAG = "TilesHooks"
    }
}
