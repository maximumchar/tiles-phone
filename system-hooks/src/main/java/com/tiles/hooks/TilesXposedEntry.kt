package com.tiles.hooks

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Camera
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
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
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.pow

/**
 * LSPosed / Vector Xposed entry point for system-wide Windows Phone 8.1 look & motion.
 * Every hook is guarded with try/catch so a class mismatch on Android 16/17 or OEM skins
 * logs cleanly instead of crashing SystemUI, Launcher/Taskbar, or system_server.
 */
class TilesXposedEntry : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        when (lpparam.packageName) {
            "android" -> {
                if (!frameworkHooked.compareAndSet(false, true)) return
                XposedBridge.log("$TAG: attached to system_server (android)")
                hookFrameworkResources()
            }
            "com.android.systemui" -> {
                if (!systemUiHooked.compareAndSet(false, true)) return
                XposedBridge.log("$TAG: attached to com.android.systemui")
                hookZeroRadiusChrome(lpparam, "SystemUI")
                hookWp81Colors("SystemUI", remapDarkSurfaces = true)
                hookSystemUiVolumeWhiteIcons(lpparam)
                hookSystemUiWp81LockScreen(lpparam)
                hookSystemUiCompactWp81ActionCenter(lpparam)
                hookSystemUiMetroNotificationShade(lpparam)
                hookSystemUiWp81NavBar(lpparam)
            }
            "com.google.android.apps.nexuslauncher" -> {
                if (!taskbarHooked.compareAndSet(false, true)) return
                XposedBridge.log("$TAG: attached to com.google.android.apps.nexuslauncher (Taskbar NavBar)")
                hookNexusTaskbarWp81NavBar(lpparam)
            }
            "com.android.settings" -> {
                if (!settingsHooked.compareAndSet(false, true)) return
                XposedBridge.log("$TAG: attached to com.android.settings")
                hookZeroRadiusChrome(lpparam, "Settings")
                hookWp81Colors("Settings", remapDarkSurfaces = true)
                hookGlobalTurnstileTransitions(lpparam)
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
     * Flattens rounded GradientDrawable and MaterialShapeDrawable corners to 0dp
     * inside SystemUI (QS tiles, notifications, volume dialog, pills) and Settings cards.
     */
    private fun hookZeroRadiusChrome(lpparam: XC_LoadPackage.LoadPackageParam, label: String) {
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
            XposedBridge.log("$TAG: zero-radius GradientDrawable hook active in $label")
        }.onFailure {
            XposedBridge.log("$TAG: $label zero-radius GradientDrawable hook skipped: ${it.message}")
        }

        // Also flatten Material Components rounded cards (used by Android 16 Settings & dialogs).
        runCatching {
            val msdClass = XposedHelpers.findClassIfExists(
                "com.google.android.material.shape.MaterialShapeDrawable",
                lpparam.classLoader,
            )
            if (msdClass != null) {
                XposedBridge.hookAllMethods(
                    msdClass,
                    "setCornerSize",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            if (param.args.isNotEmpty() && param.args[0] is Float) {
                                param.args[0] = 0f
                            }
                        }
                    },
                )
            }
            val samBuilder = XposedHelpers.findClassIfExists(
                "com.google.android.material.shape.ShapeAppearanceModel\$Builder",
                lpparam.classLoader,
            )
            if (samBuilder != null) {
                for (method in listOf(
                    "setAllCornerSizes",
                    "setTopLeftCornerSize",
                    "setTopRightCornerSize",
                    "setBottomLeftCornerSize",
                    "setBottomRightCornerSize",
                )) {
                    XposedBridge.hookAllMethods(
                        samBuilder,
                        method,
                        object : XC_MethodHook() {
                            override fun beforeHookedMethod(param: MethodHookParam) {
                                if (param.args.isNotEmpty() && param.args[0] is Float) {
                                    param.args[0] = 0f
                                }
                            }
                        },
                    )
                }
                XposedBridge.log("$TAG: zero-radius Material ShapeAppearance hook active in $label")
            }
        }.onFailure {
            XposedBridge.log("$TAG: $label Material shape hook skipped: ${it.message}")
        }
    }

    /**
     * Overrides Android 16 runtime Monet pastel colors (com.android.systemui:dynamic)
     * with solid WP 8.1 Cobalt (#0050EF), crisp white icons/text (#FFFFFF),
     * and optional pure AMOLED dark surfaces (#000000 / #141414).
     */
    private fun hookWp81Colors(label: String, remapDarkSurfaces: Boolean) {
        val colorIdMap = buildAndroidColorIdMap(remapDarkSurfaces)

        runCatching {
            XposedHelpers.findAndHookMethod(
                Resources::class.java,
                "getColor",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val id = param.args[0] as Int
                        colorIdMap[id]?.let { param.result = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                Resources::class.java,
                "getColor",
                Int::class.javaPrimitiveType,
                Resources.Theme::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val id = param.args[0] as Int
                        val mapped = colorIdMap[id] ?: return
                        param.result = mapped
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                Resources::class.java,
                "getColorStateList",
                Int::class.javaPrimitiveType,
                Resources.Theme::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val id = param.args[0] as Int
                        val mapped = colorIdMap[id] ?: return
                        param.result = ColorStateList.valueOf(mapped)
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                android.content.res.TypedArray::class.java,
                "getColor",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val orig = param.result as? Int ?: return
                        remapColorInt(orig, remapDarkSurfaces)?.let { param.result = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                android.content.res.TypedArray::class.java,
                "getColorStateList",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val csl = param.result as? ColorStateList ?: return
                        val mapped = remapColorInt(csl.defaultColor, remapDarkSurfaces) ?: return
                        param.result = ColorStateList.valueOf(mapped)
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                android.widget.TextView::class.java,
                "setTextColor",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args[0] as Int
                        remapTextOrIconColor(orig)?.let { param.args[0] = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                android.widget.TextView::class.java,
                "setTextColor",
                ColorStateList::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val csl = param.args[0] as? ColorStateList ?: return
                        val mapped = remapTextOrIconColor(csl.defaultColor) ?: return
                        param.args[0] = ColorStateList.valueOf(mapped)
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                ImageView::class.java,
                "setImageTintList",
                ColorStateList::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val csl = param.args[0] as? ColorStateList ?: return
                        val mapped = remapTextOrIconColor(csl.defaultColor) ?: return
                        param.args[0] = ColorStateList.valueOf(mapped)
                    }
                },
            )
            XposedBridge.log("$TAG: WP 8.1 Cobalt color hook active in $label (${colorIdMap.size} tokens)")
        }.onFailure {
            XposedBridge.log("$TAG: $label Resources color hook skipped: ${it.message}")
        }

        // Catch drawables, tints, and window/panel backgrounds receiving resolved Monet hex ints.
        // Keep dark-surface remapping strictly on BACKGROUNDS so foreground icons never turn black on Cobalt.
        runCatching {
            XposedHelpers.findAndHookMethod(
                GradientDrawable::class.java,
                "setColor",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args[0] as Int
                        remapColorInt(orig, remapDarkSurfaces)?.let { param.args[0] = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                GradientDrawable::class.java,
                "setColor",
                ColorStateList::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val csl = param.args[0] as? ColorStateList ?: return
                        val defaultMapped = remapColorInt(csl.defaultColor, remapDarkSurfaces) ?: return
                        param.args[0] = ColorStateList.valueOf(defaultMapped)
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                ColorDrawable::class.java,
                "setColor",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args[0] as Int
                        remapColorInt(orig, remapDarkSurfaces)?.let { param.args[0] = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                android.graphics.drawable.Drawable::class.java,
                "setTint",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args[0] as Int
                        remapIconOrAccentColor(orig)?.let { param.args[0] = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                android.graphics.drawable.Drawable::class.java,
                "setTintList",
                ColorStateList::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val csl = param.args[0] as? ColorStateList ?: return
                        val defaultMapped = remapIconOrAccentColor(csl.defaultColor) ?: return
                        param.args[0] = ColorStateList.valueOf(defaultMapped)
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                ImageView::class.java,
                "setColorFilter",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args[0] as Int
                        remapIconOrAccentColor(orig)?.let { param.args[0] = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                ImageView::class.java,
                "setColorFilter",
                Int::class.javaPrimitiveType,
                android.graphics.PorterDuff.Mode::class.java,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args[0] as Int
                        remapIconOrAccentColor(orig)?.let { param.args[0] = it }
                    }
                },
            )
            XposedHelpers.findAndHookMethod(
                View::class.java,
                "setBackgroundColor",
                Int::class.javaPrimitiveType,
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args[0] as Int
                        remapColorInt(orig, remapDarkSurfaces)?.let { param.args[0] = it }
                    }
                },
            )
        }.onFailure {
            XposedBridge.log("$TAG: $label drawable/tint hook skipped: ${it.message}")
        }
    }

    private fun buildAndroidColorIdMap(remapDarkSurfaces: Boolean): Map<Int, Int> {
        val sys = Resources.getSystem()
        val entries = mutableListOf(
            // Verified directly from Android 16 com.android.systemui:dynamic overlay dump
            "system_shade_active_dark" to WP81_COBALT,
            "system_shade_active_light" to WP81_COBALT,
            "system_on_shade_active_dark" to Color.WHITE,
            "system_on_shade_active_light" to Color.WHITE,
            "system_on_shade_active_variant_dark" to Color.WHITE,
            "system_on_shade_active_variant_light" to Color.WHITE,
            "system_shade_disabled_dark" to Color.parseColor("#0A0A0A"),
            "system_shade_inactive_dark" to Color.parseColor("#141414"),
            "system_primary_fixed" to WP81_COBALT,
            "system_primary_fixed_dim" to WP81_COBALT_DIM,
            "system_on_primary_fixed" to Color.WHITE,
            "system_on_primary_fixed_variant" to Color.WHITE,
            "system_primary_dark" to WP81_COBALT,
            "system_on_primary_dark" to Color.WHITE,
            "system_primary_container_dark" to WP81_COBALT,
            "system_on_primary_container_dark" to Color.WHITE,
        )
        if (remapDarkSurfaces) {
            entries.addAll(
                listOf(
                    "system_background_dark" to Color.BLACK,
                    "system_surface_dark" to Color.BLACK,
                    "system_surface_dim_dark" to Color.BLACK,
                    "system_surface_container_lowest_dark" to Color.BLACK,
                    "system_surface_container_low_dark" to Color.parseColor("#0D0D0D"),
                    "system_surface_container_dark" to Color.parseColor("#121212"),
                    "system_surface_container_high_dark" to Color.parseColor("#141414"),
                    "system_surface_container_highest_dark" to Color.parseColor("#1C1C1C"),
                    "system_surface_variant_dark" to Color.parseColor("#222222"),
                    "system_neutral1_800" to Color.parseColor("#141414"),
                ),
            )
        }
        val map = HashMap<Int, Int>(entries.size)
        for ((name, color) in entries) {
            val id = sys.getIdentifier(name, "color", "android")
            if (id != 0) map[id] = color
        }
        return map
    }

    private fun remapTextOrIconColor(color: Int): Int? {
        return when (color) {
            0xFF001550.toInt(), 0xFF002780.toInt(), 0xFF003AB3.toInt() -> Color.WHITE
            else -> null
        }
    }

    /**
     * Remaps icon/accent tints without turning dark-surface icons pure black on Cobalt fills.
     */
    private fun remapIconOrAccentColor(color: Int): Int? {
        return when (color) {
            0xFFDCE1FF.toInt(), 0xFFB6C4FF.toInt(), 0xFFA6B4F7.toInt() -> WP81_COBALT
            0xFF001550.toInt(), 0xFF002780.toInt(), 0xFF003AB3.toInt() -> Color.WHITE
            0xFF11131C.toInt(), 0xFF191B25.toInt(), 0xFF1D1F29.toInt() -> Color.WHITE
            else -> null
        }
    }

    private fun remapColorInt(color: Int, remapDarkSurfaces: Boolean): Int? {
        return when (color) {
            0xFFDCE1FF.toInt(), 0xFFB6C4FF.toInt(), 0xFFA6B4F7.toInt() -> WP81_COBALT
            0xFF001550.toInt(), 0xFF002780.toInt(), 0xFF003AB3.toInt() -> Color.WHITE
            else -> if (remapDarkSurfaces) {
                when (color) {
                    0xFF1D1F29.toInt(), 0xFF191B25.toInt(), 0xFF11131C.toInt(), 0xFF0C0E17.toInt() -> Color.BLACK
                    0xFF272934.toInt(), 0xFF2B2D38.toInt(), 0xFF303341.toInt(),
                    0xFF32343F.toInt(), 0xFF373943.toInt(), 0xFF2E303A.toInt() -> 0xFF141414.toInt()
                    0xFF434654.toInt(), 0xFF444651.toInt() -> 0xFF222222.toInt()
                    else -> null
                }
            } else {
                null
            }
        }
    }

    /**
     * Replaces Android 16 Pixel/google_apis Taskbar 3-button NavigationBar icons AND functions
     * inside com.google.android.apps.nexuslauncher with WP 8.1:
     * - BUTTON_BACK (1): <- arrow, tap = Back, long-press = Overview / Recents (WP 8.1!)
     * - BUTTON_HOME (2): WP 8.1 perspective 4-pane Start mark, tap = Home / Start
     * - BUTTON_RECENTS (4): Search glass, tap = Search (Tiles AllApps), long-press = Recents backup
     * Verified directly against NexusLauncherRelease.apk DEX bytecode.
     */
    private fun hookNexusTaskbarWp81NavBar(lpparam: XC_LoadPackage.LoadPackageParam) {
        val navBtnCtrlCls = XposedHelpers.findClassIfExists(
            "com.android.launcher3.taskbar.NavbarButtonsViewController",
            lpparam.classLoader,
        )
        if (navBtnCtrlCls != null) {
            runCatching {
                XposedBridge.hookAllMethods(
                    navBtnCtrlCls,
                    "init",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val controller = param.thisObject
                            applyWp81ToTaskbarController(controller)
                            Handler(Looper.getMainLooper()).postDelayed({
                                applyWp81ToTaskbarController(controller)
                            }, 250L)
                            XposedBridge.log("$TAG: hooked NexusLauncher Taskbar NavbarButtonsViewController.init")
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    navBtnCtrlCls,
                    "updateNavButtonColor",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            applyWp81ToTaskbarController(param.thisObject)
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    navBtnCtrlCls,
                    "updateButtonsBackground",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            applyWp81ToTaskbarController(param.thisObject)
                        }
                    },
                )
                XposedBridge.log("$TAG: NexusLauncher WP 8.1 Taskbar icon hooks registered")
            }.onFailure {
                XposedBridge.log("$TAG: NavbarButtonsViewController hook failed: ${it.message}")
            }
        } else {
            XposedBridge.log("$TAG: NavbarButtonsViewController not found in NexusLauncher")
        }

        val actionCtrlCls = XposedHelpers.findClassIfExists(
            "com.android.launcher3.taskbar.TaskbarNavButtonController",
            lpparam.classLoader,
        )
        if (actionCtrlCls != null) {
            runCatching {
                XposedHelpers.findAndHookMethod(
                    actionCtrlCls,
                    "onButtonClick",
                    Int::class.javaPrimitiveType,
                    View::class.java,
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val btnType = param.args[0] as Int
                            val view = param.args[1] as? View ?: return
                            if (btnType == BUTTON_RECENTS) {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                launchWp81Search(view.context)
                                param.result = null
                            }
                        }
                    },
                )
                XposedHelpers.findAndHookMethod(
                    actionCtrlCls,
                    "onButtonLongClick",
                    Int::class.javaPrimitiveType,
                    View::class.java,
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val btnType = param.args[0] as Int
                            val view = param.args[1] as? View ?: return
                            if (btnType == BUTTON_BACK || btnType == BUTTON_RECENTS) {
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                runCatching {
                                    XposedHelpers.callMethod(param.thisObject, "navigateToOverview")
                                }.onFailure {
                                    triggerRecents(view.context)
                                }
                                param.result = true
                            }
                        }
                    },
                )
                XposedBridge.log("$TAG: NexusLauncher WP 8.1 NavBar action hooks registered (Back long=Recents, Right=Search)")
            }.onFailure {
                XposedBridge.log("$TAG: TaskbarNavButtonController hook failed: ${it.message}")
            }
        } else {
            XposedBridge.log("$TAG: TaskbarNavButtonController not found in NexusLauncher")
        }
    }

    private fun applyWp81ToTaskbarController(controller: Any) {
        runCatching {
            val navButtonsView = XposedHelpers.getObjectField(controller, "mNavButtonsView") as? View
            val density = navButtonsView?.resources?.displayMetrics?.density ?: 2.625f
            val iconPx = (26f * density).toInt().coerceAtLeast(56)

            // Paint the full NavBar strip pure WP 8.1 AMOLED black.
            navButtonsView?.background = ColorDrawable(Color.BLACK)
            (navButtonsView?.parent as? View)?.background = ColorDrawable(Color.BLACK)

            val backBtn = XposedHelpers.getObjectField(controller, "mBackButton") as? ImageView
            val homeBtn = XposedHelpers.getObjectField(controller, "mHomeButton") as? ImageView
            val recentsBtn = XposedHelpers.getObjectField(controller, "mRecentsButton") as? ImageView

            styleWp81NavButton(backBtn, Wp81BackDrawable(Color.WHITE, iconPx), longClickable = true)
            styleWp81NavButton(homeBtn, Wp81StartDrawable(Color.WHITE, iconPx), longClickable = true)
            styleWp81NavButton(recentsBtn, Wp81SearchDrawable(Color.WHITE, iconPx), longClickable = true)
        }.onFailure {
            XposedBridge.log("$TAG: applyWp81ToTaskbarController error: ${it.message}")
        }
    }

    private fun styleWp81NavButton(btn: ImageView?, drawable: android.graphics.drawable.Drawable, longClickable: Boolean) {
        btn ?: return
        btn.scaleType = ImageView.ScaleType.CENTER_INSIDE
        btn.imageTintList = null
        btn.clearColorFilter()
        btn.setImageDrawable(drawable)
        btn.background = null
        btn.isLongClickable = longClickable
    }

    /**
     * Fixes dark/black icons inside Android 16's Compose VolumeDialogSliderTrack and ringer button
     * so speaker & music glyphs render crisp pure white (#FFFFFF) on Cobalt (#0050EF).
     * Verified directly against SystemUIGoogle.apk classes2.dex bytecode.
     */
    private fun hookSystemUiVolumeWhiteIcons(lpparam: XC_LoadPackage.LoadPackageParam) {
        val whiteComposeColor = 0xFFFFFFFFL shl 32 // androidx.compose.ui.graphics.Color.White (sRGB)
        runCatching {
            val trackCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.volume.dialog.sliders.ui.compose.VolumeDialogSliderTrackKt",
                lpparam.classLoader,
            )
            if (trackCls != null) {
                XposedBridge.hookAllMethods(
                    trackCls,
                    "TrackIcon",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            // arg 4 is androidx.compose.material3.SliderColors
                            val colors = param.args.getOrNull(4) ?: return
                            runCatching {
                                XposedHelpers.setLongField(colors, "activeTickColor", whiteComposeColor)
                                XposedHelpers.setLongField(colors, "inactiveTickColor", whiteComposeColor)
                                XposedHelpers.setLongField(colors, "disabledActiveTickColor", whiteComposeColor)
                                XposedHelpers.setLongField(colors, "disabledInactiveTickColor", whiteComposeColor)
                            }.onFailure {
                                XposedBridge.log("$TAG: TrackIcon field error: ${it.message}")
                            }
                        }
                    },
                )
                XposedBridge.log("$TAG: WP 8.1 white VolumeDialog slider icon hook active")
            }
        }.onFailure {
            XposedBridge.log("$TAG: VolumeDialog slider icon hook skipped: ${it.message}")
        }
        runCatching {
            val ringerCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.volume.dialog.ringer.ui.binder.VolumeDialogRingerViewBinder",
                lpparam.classLoader,
            )
            if (ringerCls != null) {
                XposedBridge.hookAllMethods(
                    ringerCls,
                    "bindDrawerButton",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            for (arg in param.args) {
                                if (arg is ImageView) {
                                    arg.setColorFilter(Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN)
                                    arg.imageTintList = ColorStateList.valueOf(Color.WHITE)
                                }
                            }
                        }
                    },
                )
                XposedBridge.log("$TAG: WP 8.1 white VolumeDialog ringer icon hook active")
            }
        }
    }

    /**
     * Styles Android 16's Lock Screen / AOD clock in authentic WP 8.1 / Lumia Glance typography:
     * pure white ultra-light Selawik (system font), left-aligned clean proportions.
     * Verified directly against SystemUIGoogle.apk classes2.dex.
     */
    private fun hookSystemUiWp81LockScreen(lpparam: XC_LoadPackage.LoadPackageParam) {
        runCatching {
            val clockCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.shared.clocks.AnimatableClockView",
                lpparam.classLoader,
            )
            if (clockCls != null) {
                val styleClock: (Any) -> Unit = { clock ->
                    runCatching {
                        XposedHelpers.setIntField(clock, "lockScreenColor", Color.WHITE)
                        XposedHelpers.setIntField(clock, "dozingColor", 0xFFE6E6E6.toInt())
                        XposedHelpers.setIntField(clock, "lockScreenWeightInternal", 200)
                        XposedHelpers.setIntField(clock, "dozingWeightInternal", 200)
                        if (clock is android.widget.TextView) {
                            clock.setTextColor(Color.WHITE)
                            clock.gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
                            clock.setTypeface(
                                android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL),
                            )
                        }
                    }
                }
                XposedBridge.hookAllConstructors(
                    clockCls,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) = styleClock(param.thisObject)
                    },
                )
                XposedBridge.hookAllMethods(
                    clockCls,
                    "onFinishInflate",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) = styleClock(param.thisObject)
                    },
                )
                XposedBridge.hookAllMethods(
                    clockCls,
                    "setColors",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            if (param.args.size >= 2) {
                                param.args[0] = 0xFFE6E6E6.toInt() // dozingColor
                                param.args[1] = Color.WHITE        // lockScreenColor
                            }
                        }
                    },
                )
                XposedBridge.log("$TAG: WP 8.1 Lock Screen / Glance AnimatableClockView hook active")
            }
        }.onFailure {
            XposedBridge.log("$TAG: Lock Screen clock hook skipped: ${it.message}")
        }
    }

    /**
     * Converts Android 16's default 2-wide Quick Settings tiles into compact 1x1 squares
     * so the top row renders as 4 WP 8.1 Action Center quick actions across.
     * Verified directly against SystemUIGoogle.apk classes2.dex.
     */
    private fun hookSystemUiCompactWp81ActionCenter(lpparam: XC_LoadPackage.LoadPackageParam) {
        runCatching {
            val cls = XposedHelpers.findClassIfExists(
                "com.android.systemui.qs.panels.data.repository.DefaultLargeTilesRepositoryImpl",
                lpparam.classLoader,
            )
            if (cls != null) {
                XposedBridge.hookAllConstructors(
                    cls,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            runCatching {
                                XposedHelpers.setObjectField(
                                    param.thisObject,
                                    "defaultLargeTiles",
                                    java.util.Collections.emptySet<Any>(),
                                )
                            }
                        }
                    },
                )
                XposedBridge.log("$TAG: WP 8.1 compact 4-across Action Center hook active in SystemUI")
            } else {
                XposedBridge.log("$TAG: DefaultLargeTilesRepositoryImpl not found (using RRO columns only)")
            }
        }.onFailure {
            XposedBridge.log("$TAG: Compact Action Center hook skipped: ${it.message}")
        }

        // Convert legacy View-based Quick Settings tiles (QSTileViewImpl) into pure centered
        // icon-only WP 8.1 Action Center squares (zero truncated "Fl.." labels or cramped chevrons).
        runCatching {
            val tileCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.qs.tileimpl.QSTileViewImpl",
                lpparam.classLoader,
            )
            if (tileCls != null) {
                XposedBridge.hookAllConstructors(
                    tileCls,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            applyWp81QsTileStyle(param.thisObject)
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    tileCls,
                    "handleStateChanged",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            applyWp81QsTileStyle(param.thisObject)
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    tileCls,
                    "onConfigurationChanged",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            applyWp81QsTileStyle(param.thisObject)
                        }
                    },
                )
                XposedBridge.log("$TAG: WP 8.1 icon-only QSTileViewImpl hook active in SystemUI")
            }
        }.onFailure {
            XposedBridge.log("$TAG: QSTileViewImpl hook skipped: ${it.message}")
        }
    }

    private fun applyWp81QsTileStyle(tileObj: Any) {
        runCatching {
            XposedHelpers.setIntField(tileObj, "colorActive", WP81_COBALT)
            XposedHelpers.setIntField(tileObj, "colorInactive", 0xFF222222.toInt())
            XposedHelpers.setIntField(tileObj, "colorUnavailable", 0xFF121212.toInt())
            XposedHelpers.setIntField(tileObj, "colorLabelActive", Color.WHITE)
            XposedHelpers.setIntField(tileObj, "colorLabelInactive", Color.WHITE)

            (XposedHelpers.getObjectField(tileObj, "labelContainer") as? View)?.visibility = View.GONE
            (XposedHelpers.getObjectField(tileObj, "sideView") as? View)?.visibility = View.GONE
            (XposedHelpers.getObjectField(tileObj, "chevronView") as? View)?.visibility = View.GONE

            if (tileObj is android.widget.LinearLayout) {
                tileObj.gravity = android.view.Gravity.CENTER
                tileObj.setPadding(0, 0, 0, 0)
            }
            val icon = XposedHelpers.getObjectField(tileObj, "icon") as? View
            val lp = icon?.layoutParams
            if (lp is android.widget.LinearLayout.LayoutParams) {
                lp.marginStart = 0
                lp.marginEnd = 0
                lp.gravity = android.view.Gravity.CENTER
                icon.layoutParams = lp
            }
        }
    }

    /**
     * Transforms Android 16's rounded/card-based notification shade into an authentic
     * Windows Phone 8.1 / Metro Action Center:
     * - Pure AMOLED #000000 scrim & row backgrounds (no floating Material cards, no blue-grey tint)
     * - Crisp 1px #2A2A2A horizontal hairline divider at the bottom of each notification row
     * - Removes boxy expand-chevron pill frames & pastel #B6C4FF circular icon backgrounds
     * - Converts bulky footer "Manage" / "Clear all" boxes into flat WP 8.1 lowercase text links
     * Verified directly against Android 16 SystemUIGoogle.apk classes2.dex.
     */
    private fun hookSystemUiMetroNotificationShade(lpparam: XC_LoadPackage.LoadPackageParam) {
        val hairlinePaint = android.graphics.Paint().apply {
            color = 0xFF2B2B2B.toInt()
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 2f
            isAntiAlias = false
        }

        // 1. Force ScrimView & shade containers to pure AMOLED #000000 (kills #11131C blue-grey frame!).
        runCatching {
            val scrimCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.scrim.ScrimView",
                lpparam.classLoader,
            )
            if (scrimCls != null) {
                XposedBridge.hookAllMethods(
                    scrimCls,
                    "setTint",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val color = param.args.getOrNull(0) as? Int ?: return
                            val alpha = color ushr 24
                            param.args[0] = alpha shl 24 // pure #000000 RGB
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    scrimCls,
                    "setDrawable",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            (param.thisObject as? View)?.setBackgroundColor(Color.BLACK)
                        }
                    },
                )
                XposedBridge.log("$TAG: Metro AMOLED ScrimView hook active")
            }
        }
        runCatching {
            for (clsName in listOf(
                "com.android.systemui.shade.NotificationShadeWindowView",
                "com.android.systemui.statusbar.notification.stack.NotificationStackScrollLayout",
            )) {
                val cls = XposedHelpers.findClassIfExists(clsName, lpparam.classLoader) ?: continue
                XposedBridge.hookAllMethods(
                    cls,
                    "onFinishInflate",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val v = param.thisObject as? View ?: return
                            if (clsName.endsWith("NotificationShadeWindowView")) {
                                v.setBackgroundColor(Color.BLACK)
                            } else {
                                // Keep NSSL transparent so top 4 WP 8.1 Quick Action tiles remain visible!
                                v.background = null
                                runCatching {
                                    XposedHelpers.setIntField(param.thisObject, "mSidePaddings", 0)
                                }
                            }
                        }
                    },
                )
            }
            // Strip #11131C blue-grey tint from ScrimDrawable/Paint even with alpha < 255
            val scrimDrawable = XposedHelpers.findClassIfExists(
                "com.android.systemui.scrim.ScrimDrawable",
                lpparam.classLoader,
            )
            if (scrimDrawable != null) {
                XposedBridge.hookAllMethods(
                    scrimDrawable,
                    "setColor",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val orig = param.args.getOrNull(0) as? Int ?: return
                            val rgb = orig and 0x00FFFFFF
                            if (rgb == 0x11131C || rgb == 0x191B25 || rgb == 0x1D1F29 || rgb == 0x0C0E17) {
                                param.args[0] = (orig ushr 24) shl 24 // pure #000000 keeping alpha
                            }
                        }
                    },
                )
            }
            // Catch View.setBackgroundColor with any alpha on #11131C shade overlays
            XposedBridge.hookAllMethods(
                android.graphics.drawable.GradientDrawable::class.java,
                "setColor",
                object : XC_MethodHook() {
                    override fun beforeHookedMethod(param: MethodHookParam) {
                        val orig = param.args.getOrNull(0) as? Int ?: return
                        val rgb = orig and 0x00FFFFFF
                        if (rgb == 0x11131C || rgb == 0x191B25 || rgb == 0x1D1F29) {
                            param.args[0] = (orig ushr 24) shl 24
                        }
                    }
                },
            )
            XposedBridge.log("$TAG: Metro edge-to-edge AMOLED shade container hook active")
        }

        // 2. Flatten NotificationBackgroundView: pure black + 1px bottom hairline divider (no card boxes!).
        runCatching {
            val nbvCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.statusbar.notification.row.NotificationBackgroundView",
                lpparam.classLoader,
            )
            if (nbvCls != null) {
                XposedBridge.hookAllMethods(
                    nbvCls,
                    "setTint",
                    object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            param.args[0] = Color.BLACK
                        }
                    },
                )
                XposedHelpers.findAndHookMethod(
                    nbvCls,
                    "onDraw",
                    android.graphics.Canvas::class.java,
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val view = param.thisObject as? View ?: return
                            val canvas = param.args[0] as? android.graphics.Canvas ?: return
                            val w = view.width.toFloat()
                            val h = runCatching {
                                XposedHelpers.getIntField(param.thisObject, "mActualHeight").toFloat()
                            }.getOrDefault(view.height.toFloat())
                            if (w > 0f && h > 4f) {
                                canvas.drawLine(0f, h - 1f, w, h - 1f, hairlinePaint)
                            }
                        }
                    },
                )
                XposedBridge.log("$TAG: Metro hairline NotificationBackgroundView hook active")
            }
        }.onFailure {
            XposedBridge.log("$TAG: NotificationBackgroundView hook skipped: ${it.message}")
        }

        // 3. Strip boxy expand chevron backgrounds & pastel circular icon fills inside notification rows.
        runCatching {
            val expandCls = XposedHelpers.findClassIfExists(
                "com.android.internal.widget.NotificationExpandButton",
                lpparam.classLoader,
            )
            if (expandCls != null) {
                XposedBridge.hookAllMethods(
                    expandCls,
                    "updateColors",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val v = param.thisObject as? View ?: return
                            v.background = null
                            v.elevation = 0f
                            stripMetroNotificationIconsAndChevron(v)
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    expandCls,
                    "onFinishInflate",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            val v = param.thisObject as? View ?: return
                            v.background = null
                            v.elevation = 0f
                            stripMetroNotificationIconsAndChevron(v)
                        }
                    },
                )
            }
            val rowCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.statusbar.notification.row.ExpandableNotificationRow",
                lpparam.classLoader,
            )
            if (rowCls != null) {
                val stripChrome: (View) -> Unit = { row ->
                    row.elevation = 0f
                    row.outlineProvider = null
                    stripMetroNotificationIconsAndChevron(row)
                }
                XposedBridge.hookAllMethods(
                    rowCls,
                    "onFinishInflate",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            (param.thisObject as? View)?.let(stripChrome)
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    rowCls,
                    "updateBackgroundColors",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            (param.thisObject as? View)?.let(stripChrome)
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    rowCls,
                    "onLayout",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            (param.thisObject as? View)?.let(::stripMetroNotificationIconsAndChevron)
                        }
                    },
                )
                XposedBridge.log("$TAG: Metro ExpandableNotificationRow chrome-strip hook active")
            }
        }

        // 4. Lowercase & flatten SectionHeaderView ("silent") with pure black background.
        runCatching {
            val hdrCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.statusbar.notification.stack.SectionHeaderView",
                lpparam.classLoader,
            )
            if (hdrCls != null) {
                val styleHeader: (View) -> Unit = { hdr ->
                    hdr.setBackgroundColor(Color.BLACK)
                    val res = hdr.resources
                    val labelId = res.getIdentifier("header_label", "id", "com.android.systemui")
                    val tv = if (labelId != 0) hdr.findViewById<android.widget.TextView>(labelId) else null
                    tv?.let {
                        it.text = it.text?.toString()?.lowercase() ?: "silent"
                        it.setTextColor(0xFF9A9A9A.toInt())
                    }
                }
                XposedBridge.hookAllMethods(
                    hdrCls,
                    "onFinishInflate",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            (param.thisObject as? View)?.let(styleHeader)
                        }
                    },
                )
                XposedBridge.hookAllMethods(
                    hdrCls,
                    "setForegroundColor",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            (param.thisObject as? View)?.let(styleHeader)
                        }
                    },
                )
                XposedBridge.log("$TAG: Metro SectionHeaderView hook active")
            }
        }

        // 5. Turn bulky Android footer "Manage" / "Clear all" boxes into flat WP 8.1 text links.
        runCatching {
            val footerCls = XposedHelpers.findClassIfExists(
                "com.android.systemui.statusbar.notification.footer.ui.view.FooterView",
                lpparam.classLoader,
            )
            if (footerCls != null) {
                val styleFooter: (Any) -> Unit = { footer ->
                    val apply = Runnable {
                        runCatching {
                            val clearBtn = XposedHelpers.getObjectField(footer, "mClearAllButton") as? android.widget.TextView
                            clearBtn?.let {
                                it.background = null
                                it.elevation = 0f
                                it.text = "clear all"
                                it.isAllCaps = false
                                it.setTextColor(Color.WHITE)
                                it.textSize = 18f
                            }
                            val manageBtn = XposedHelpers.getObjectField(footer, "mManageOrHistoryButton") as? android.widget.TextView
                            manageBtn?.let {
                                it.background = null
                                it.elevation = 0f
                                it.text = "manage"
                                it.isAllCaps = false
                                it.setTextColor(0xFF5C92FF.toInt())
                                it.textSize = 18f
                            }
                            (footer as? View)?.setBackgroundColor(Color.BLACK)
                        }
                    }
                    apply.run()
                    (footer as? View)?.post(apply)
                }
                XposedBridge.hookAllMethods(
                    footerCls,
                    "onFinishInflate",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) = styleFooter(param.thisObject)
                    },
                )
                XposedBridge.hookAllMethods(
                    footerCls,
                    "updateColors",
                    object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) = styleFooter(param.thisObject)
                    },
                )
                XposedBridge.log("$TAG: Metro flat text FooterView hook active")
            }
        }
    }

    private fun stripMetroNotificationIconsAndChevron(root: View) {
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                val child = root.getChildAt(i)
                val entryName = runCatching {
                    if (child.id != View.NO_ID) child.resources.getResourceEntryName(child.id) else ""
                }.getOrDefault("")

                when (entryName) {
                    "expand_button", "expand_button_pill", "expand_button_container" -> {
                        child.background = null
                        child.elevation = 0f
                    }
                    "expand_button_icon" -> {
                        child.background = null
                        (child as? ImageView)?.imageTintList = ColorStateList.valueOf(0xFF6A6A6A.toInt())
                    }
                    "icon" -> {
                        // Kill Android's pastel circular notification icon background; crisp white WP 8.1 glyph!
                        if (child is ImageView) {
                            child.background = null
                            child.setColorFilter(Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN)
                        }
                    }
                    "app_name_text" -> {
                        if (child is android.widget.TextView) {
                            child.setTextColor(0xFF9A9A9A.toInt())
                            child.isAllCaps = true
                        }
                    }
                }
                stripMetroNotificationIconsAndChevron(child)
            }
        }
    }

    /**
     * Fallback hook for OEMs (including Nothing OS on CMF Phone 1) where the 3-button NavBar
     * lives directly inside SystemUI's NavigationBarView rather than Launcher3 Taskbar.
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
                            Handler(Looper.getMainLooper()).postDelayed({
                                applyWp81NavBar(navView)
                            }, 350L)
                            XposedBridge.log("$TAG: hooked WP 8.1 NavBar icons & actions via $cls")
                        }
                    },
                )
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
        XposedBridge.log("$TAG: no NavigationBarView in SystemUI (expected when Taskbar owns NavBar)")
    }

    private fun applyWp81NavBar(navView: ViewGroup) {
        runCatching {
            val res = navView.resources
            val pkg = "com.android.systemui"
            val iconPx = (26f * res.displayMetrics.density).toInt().coerceAtLeast(56)
            navView.setBackgroundColor(Color.BLACK)

            val backBtn = findId(navView, res, "back", pkg) as? ImageView
            val homeBtn = findId(navView, res, "home", pkg) as? ImageView
            val recentsBtn = findId(navView, res, "recent_apps", pkg) as? ImageView

            if (backBtn != null) {
                styleWp81NavButton(backBtn, Wp81BackDrawable(Color.WHITE, iconPx), longClickable = true)
                backBtn.setOnLongClickListener { view ->
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    triggerRecents(view.context)
                    true
                }
            }
            styleWp81NavButton(homeBtn, Wp81StartDrawable(Color.WHITE, iconPx), longClickable = true)
            if (recentsBtn != null) {
                styleWp81NavButton(recentsBtn, Wp81SearchDrawable(Color.WHITE, iconPx), longClickable = true)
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

    private fun findId(root: ViewGroup, res: Resources, name: String, pkg: String): View? {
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
            pm.getLaunchIntentForPackage("com.tiles.app")?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("open_search", true)
            },
            Intent(Intent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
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
     * Injects WP 8.1 left-edge 3D Turnstile swing on Activity resume across apps
     * using exact ztOS constants (TURN_IN_DEG=68-80, APP_IN_MS=300, Log(10) settle).
     */
    private fun hookGlobalTurnstileTransitions(lpparam: XC_LoadPackage.LoadPackageParam) {
        runCatching {
            XposedHelpers.findAndHookMethod(
                Activity::class.java,
                "onResume",
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val activity = param.thisObject as? Activity ?: return
                        if (activity.packageName == "com.tiles.app") return
                        // Suppress Android's default horizontal slide so the 3D Turnstile swing reads cleanly.
                        runCatching {
                            if (android.os.Build.VERSION.SDK_INT >= 34) {
                                activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_OPEN, 0, 0)
                                activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0)
                            }
                        }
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
        const val BUTTON_BACK = 1
        const val BUTTON_HOME = 2
        const val BUTTON_RECENTS = 4
        val WP81_COBALT = Color.parseColor("#0050EF")
        val WP81_COBALT_DIM = Color.parseColor("#003CC2")
        val frameworkHooked = AtomicBoolean(false)
        val systemUiHooked = AtomicBoolean(false)
        val taskbarHooked = AtomicBoolean(false)
        val settingsHooked = AtomicBoolean(false)
    }
}
