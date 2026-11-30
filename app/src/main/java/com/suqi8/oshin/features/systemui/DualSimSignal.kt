package com.suqi8.oshin.features.systemui

import com.suqi8.oshin.R
import com.suqi8.oshin.models.CardDefinition
import com.suqi8.oshin.models.PageDefinition
import com.suqi8.oshin.models.StringResource
import com.suqi8.oshin.models.Switch

object DualSimSignal {
    val definition = PageDefinition(
        category = "systemui\\status_bar\\dual_sim_signal",
        appList = listOf("com.android.systemui"),
        title = StringResource(R.string.dual_sim_signal_stack_title),
        items = listOf(
            CardDefinition(
                items = listOf(
                    Switch(
                        title = StringResource(R.string.dual_sim_signal_stack_enable),
                        summary = R.string.dual_sim_signal_stack_summary,
                        key = "enable_dual_sim_signal_stack",
                        defaultValue = false
                    )
                )
            )
        )
    )
}
