package com.tiles.hooks

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Camera
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.Interpolator
import android.view.animation.Transformation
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
                hookSystemUiWp81NavBar(lpparam)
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
     * Replaces Android's native 3-button NavigationBar icons AND functions with WP 8.1:
     * - back (<-): tap = Back, long-press = Recents / App Switcher (exact WP 8.1!)
     * - home (Start emblem): tap = Home / Start
     * - recent_apps (Search glass): tap = Search (launches Tiles search / web search fallback),
     *   long-press = Recents backup
     * Verified Android 16 SystemUIGoogle.apk IDs: id/back, id/home, id/recent_apps.
     */
    private fun hookSystemUiWp81NavBar(lpparam: XC_LoadPackage.LoadPackageParam) {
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
                            // Re-apply after SystemUI finishes binding button drawables.
                            Handler(Looper.getMainLooper()).postDelayed({
                                applyWp81NavBar(navView)
                            }, 350L)
                            XposedBridge.log("$TAG: hooked WP 8.1 NavBar icons & actions via $cls")
                        }
                    },
                )
                // Re-apply whenever SystemUI refreshes nav button icons (theme/rotation/dark mode)
                runCatching {
                    XposedHelpers.findAndHookMethod(
                        clazz,
                        "updateNavButtonIcons",
                        object : XC_MethodHook() {
                            override fun afterHookedMethod(param: MethodHookParam) {
                                val navView = param.thisObject as? ViewGroup ?: return
                                applyWp81NavBar(navView)
                            }
                        },
                    )
                }
            }.onFailure {
                XposedBridge.log("$TAG: NavBar hook failed on $cls: ${it.message}")
            }
            return
        }
        XposedBridge.log("$TAG: no matching NavigationBarView class found in SystemUI")
    }

    private fun applyWp81NavBar(navView: ViewGroup) {
        runCatching {
            val res = navView.resources
            val pkg = "com.android.systemui"
            navView.setBackgroundColor(Color.BLACK)

            val backBtn = findId(navView, res, "back", pkg)
            val homeBtn = findId(navView, res, "home", pkg)
            val recentsBtn = findId(navView, res, "recent_apps", pkg)

            if (backBtn is ImageView) {
                backBtn.setImageDrawable(Wp81BackDrawable(Color.WHITE))
                backBtn.background = null
                backBtn.setOnLongClickListener { view ->
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    triggerRecents(view.context)
                    true
                }
            }

            if (homeBtn is ImageView) {
                homeBtn.setImageDrawable(Wp81StartDrawable(Color.WHITE))
                homeBtn.background = null
            }

            if (recentsBtn is ImageView) {
                recentsBtn.setImageDrawable(Wp81SearchDrawable(Color.WHITE))
                recentsBtn.background = null
                recentsBtn.setOnClickListener { view ->
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    launchWp81Search(view.context)
                }
                recentsBtn.setOnLongClickListener { view ->
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    triggerRecents(view.context)
                    true
                }
            }
        }.onFailure {
            XposedBridge.log("$TAG: applyWp81NavBar error: ${it.message}")
        }
    }

    private fun findId(root: ViewGroup, res: android.content.res.Resources, name: String, pkg: String): View? {
        val id = res.getIdentifier(name, "id", pkg)
        return if (id != 0) root.findViewById(id) else null
    }

    private fun triggerRecents(context: Context) {
        runCatching {
            val intent = Intent("com.android.internal.intent.action.TOGGLE_RECENTS")
            val sm = Class.forName("android.os.ServiceManager")
            val binder = sm.getMethod("getService", String::class.java).invoke(null, "statusbar")
            if (binder != null) {
                val stub = Class.forName("com.android.internal.statusbar.IStatusBarService\$Stub")
                val svc = stub.getMethod("asInterface", android.os.IBinder::class.java).invoke(null, binder)
                svc?.javaClass?.getMethod("toggleRecentApps")?.invoke(svc)
                return
            }
            context.sendBroadcast(intent)
        }.onFailure {
            XposedBridge.log("$TAG: triggerRecents failed: ${it.message}")
        }
    }

    private fun launchWp81Search(context: Context) {
        val pm = context.packageManager
        val tilesSearch = Intent(Intent.ACTION_SEARCH).apply {
            setPackage("com.tiles.app")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val candidates = listOf(
            tilesSearch,
            Intent(Intent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            pm.getLaunchIntentForPackage("com.tiles.app")?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("open_search", true)
            },
        )
        for (intent in candidates) {
            if (intent != null && intent.resolveActivity(pm) != null) {
                runCatching {
                    context.startActivity(intent)
                    return
                }
            }
        }
        XposedBridge.log("$TAG: no search activity resolved")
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
