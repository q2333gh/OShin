package com.suqi8.oshin.ui.mainscreen.about

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.suqi8.oshin.R
import com.suqi8.oshin.ui.activity.components.BasicComponent
import com.suqi8.oshin.ui.activity.components.BasicComponentColors
import com.suqi8.oshin.ui.activity.components.Card
import com.suqi8.oshin.ui.activity.components.CardDefaults
import com.suqi8.oshin.ui.activity.components.FunPage
import com.suqi8.oshin.ui.activity.components.addline
import com.suqi8.oshin.ui.mainscreen.home.ModernSectionTitle
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun about_contributors(
    navController: NavController,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

    FunPage(
        navController = navController,
        scrollBehavior = scrollBehavior,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        animationKey = "about_contributors"
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .overScrollVertical()
                .scrollEndHaptic()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = padding
        ) {
            item {
                ModernSectionTitle(
                    title = stringResource(id = R.string.contributors),
                    modifier = Modifier
                        .displayCutoutPadding()
                        .padding(top = padding.calculateTopPadding() + 72.dp, bottom = 8.dp)
                )
            }
            item {
                Card(colors = CardDefaults.defaultColors(color = MiuixTheme.colorScheme.primaryVariant.copy(alpha = 0.1f))) {
                    BasicComponent(
                        summary = stringResource(R.string.thanks_contributors),
                        summaryColor = BasicComponentColors(
                            enabledColor = MiuixTheme.colorScheme.primaryVariant,
                            disabledColor = MiuixTheme.colorScheme.primaryVariant
                        )
                    )
                }
            }
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 6.dp)
                ) {
                    ContributorRow(name = "YuKong_A", github = "YuKongA")
                    addline()
                    ContributorRow(name = "天伞桜", coolapk = "天伞桜")
                    addline()
                    ContributorRow(name = "shadow3", github = "shadow3aaa")
                    addline()
                    ContributorRow(name = "凌逸", coolapk = "网恋秀牛被骗")
                    addline()
                    ContributorRow(name = "psychosispy", github = "psychosispy")
                    addline()
                    ContributorRow(name = "咚踏取", coolapk = "咚踏取")
                    addline()
                    ContributorRow(name = "Mikusignal", coolapk = "Mikusignal")
                    addline()
                    ContributorRow(name = "hamjin", github = "hamjin")
                    addline()
                    ContributorRow(name = "kmiit", github = "kmiit")
                    addline()
                    ContributorRow(name = "Андрей", github = "fatal1101")
                    addline()
                    ContributorRow(name = "Jeong Seongpil", github = "jjhitel")
                    addline()
                    ContributorRow(name = "Pencil", coolapk = "已跑路_勿扰")
                    addline()
                    ContributorRow(name = "Liberation", github = "Liberations")
                }
            }
        }
    }
}

/**
 * Attribution-only contributor row: names / thanks text kept for AGPL spirit.
 * No CoolApk / GitHub / QQ deep-links, no remote avatars.
 */
@Composable
internal fun ContributorRow(
    name: String,
    coolapk: String? = null,
    github: String? = null,
    qq: Long? = null
) {
    val summaryText = buildString {
        coolapk?.let { append("${stringResource(R.string.coolapk)}@$it ") }
        github?.let { append("Github@$it ") }
        qq?.let { append("QQ@$it ") }
    }.trim().ifEmpty { null }

    BasicComponent(
        title = name,
        summary = summaryText
        // no onClick — attribution text only
    )
}
