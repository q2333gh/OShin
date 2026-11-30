package com.suqi8.oshin.hook.systemui.StatusBar

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import com.highcapable.yukihookapi.hook.entity.YukiBaseHooker
import com.highcapable.yukihookapi.hook.factory.method
import com.highcapable.yukihookapi.hook.type.android.BundleClass
import com.highcapable.yukihookapi.hook.type.android.ViewClass

/**
 * Minimal dual-SIM signal stacking: when enabled, find a LinearLayout that holds
 * two+ mobile/signal/sim/cell icons and stack them vertically (default-off).
 */
class DualSimSignalStack : YukiBaseHooker() {

    private companion object {
        private val INCLUDE = listOf("mobile", "signal", "sim", "cell")
        private val EXCLUDE = listOf("wifi", "airplane", "vpn")
    }

    override fun onHook() {
        if (!prefs("systemui\\status_bar\\dual_sim_signal")
                .getBoolean("enable_dual_sim_signal_stack", false)
        ) return

        loadApp(name = "com.android.systemui") {
            "com.android.systemui.statusbar.phone.fragment.CollapsedStatusBarFragment".toClass().apply {
                method {
                    name = "onViewCreated"
                    param(ViewClass, BundleClass)
                }.hook {
                    after {
                        val root = args[0] as? View ?: return@after
                        applyStack(root)
                        root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                            applyStack(root)
                        }
                    }
                }
            }
        }
    }

    private fun applyStack(root: View) {
        findSignalContainers(root).forEach { container ->
            if (container.orientation != LinearLayout.VERTICAL) {
                container.orientation = LinearLayout.VERTICAL
            }
            container.gravity = Gravity.CENTER
            for (i in 0 until container.childCount) {
                val child = container.getChildAt(i)
                val lp = child.layoutParams
                if (lp is ViewGroup.MarginLayoutParams) {
                    if (lp.topMargin != 0 || lp.bottomMargin != 0) {
                        lp.topMargin = 0
                        lp.bottomMargin = 0
                        child.layoutParams = lp
                    }
                }
            }
        }
    }

    private fun findSignalContainers(root: View): List<LinearLayout> {
        val result = mutableListOf<LinearLayout>()
        fun walk(view: View) {
            if (view is LinearLayout && view.childCount >= 2) {
                var matchCount = 0
                for (i in 0 until view.childCount) {
                    if (isMobileSignalChild(view.getChildAt(i))) matchCount++
                }
                if (matchCount >= 2) result.add(view)
            }
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) walk(view.getChildAt(i))
            }
        }
        walk(root)
        return result
    }

    private fun isMobileSignalChild(view: View): Boolean {
        val name = entryName(view)?.lowercase() ?: return false
        if (EXCLUDE.any { name.contains(it) }) return false
        return INCLUDE.any { name.contains(it) }
    }

    private fun entryName(view: View): String? {
        val id = view.id
        if (id == View.NO_ID) return null
        return try {
            view.resources.getResourceEntryName(id)
        } catch (_: Exception) {
            null
        }
    }
}
