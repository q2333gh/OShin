package com.suqi8.oshin.models

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes

/**
 * Declarative UI models for feature screens.
 * Reconstructed from usage sites; original sources were never published to git.
 */

// region Title

sealed interface Title

data class StringResource(@StringRes val id: Int) : Title

data class PlainText(val text: String) : Title

data class AppName(val packageName: String) : Title

// endregion

// region Conditions

enum class Operator {
    EQUALS,
    NOT_EQUALS,
}

sealed interface Condition

data class SimpleCondition(
    val dependencyKey: String,
    val operator: Operator = Operator.EQUALS,
    val requiredValue: Any = true,
) : Condition

data class AndCondition(
    val conditions: List<Condition>,
) : Condition

// endregion

// region Page items

sealed interface PageItem {
    val condition: Condition?
}

data class CardDefinition(
    val items: List<ScreenItem>,
    @StringRes val titleRes: Int? = null,
    override val condition: Condition? = null,
) : PageItem

data class RelatedLinks(
    val links: List<Link>,
    override val condition: Condition? = null,
) : PageItem {
    data class Link(
        @StringRes val titleRes: Int,
        val route: String,
    )
}

data class NoEnable(
    override val condition: Condition? = null,
) : PageItem

// endregion

// region Screen items

sealed interface ScreenItem {
    val condition: Condition?
}

sealed interface TitledScreenItem : ScreenItem {
    val title: Title
    val summary: Int?
    val key: String
}

data class Switch(
    override val title: Title,
    override val key: String,
    @StringRes override val summary: Int? = null,
    val defaultValue: Boolean = false,
    override val condition: Condition? = null,
) : TitledScreenItem

data class Slider(
    override val title: Title,
    override val key: String,
    @StringRes override val summary: Int? = null,
    val defaultValue: Float = 0f,
    val valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    val unit: String = "",
    val decimalPlaces: Int = 0,
    override val condition: Condition? = null,
) : TitledScreenItem

data class Dropdown(
    override val title: Title,
    override val key: String,
    @ArrayRes val optionsRes: Int,
    @StringRes override val summary: Int? = null,
    val defaultValue: Int = 0,
    override val condition: Condition? = null,
) : TitledScreenItem

data class StringInput(
    override val title: Title,
    override val key: String,
    @StringRes override val summary: Int? = null,
    val defaultValue: String = "",
    val nullable: Boolean = false,
    override val condition: Condition? = null,
) : TitledScreenItem

data class Picture(
    override val title: Title,
    override val key: String,
    val targetPath: String,
    @StringRes override val summary: Int? = null,
    override val condition: Condition? = null,
) : TitledScreenItem

data class AppSelection(
    override val title: Title,
    override val key: String,
    @StringRes override val summary: Int? = null,
    override val condition: Condition? = null,
) : TitledScreenItem

data class Action(
    val title: Title,
    val route: String,
    @StringRes val summary: Int? = null,
    override val condition: Condition? = null,
) : ScreenItem

data class UrlAction(
    val title: Title,
    val url: String,
    @StringRes val summary: Int? = null,
    override val condition: Condition? = null,
) : ScreenItem

// endregion

// region Page / module

data class PageDefinition(
    val title: Title,
    val category: String,
    val appList: List<String>,
    val items: List<PageItem>,
)

data class ModuleEntry(
    val packageName: String,
    val routeId: String,
)

// endregion
