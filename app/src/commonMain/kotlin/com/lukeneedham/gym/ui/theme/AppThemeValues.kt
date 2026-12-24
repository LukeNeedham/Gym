package com.lukeneedham.gym.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * What the theme holds, in groups: the [colors] and the [typefaces]. Read with `AppTheme.current`, so a colour is
 * `AppTheme.current.colors.background` and a typeface `AppTheme.current.typefaces.body`. No text styles: each composable sets its own size.
 */
@Immutable
data class AppThemeValues(
    val colors: Colors,
    val typefaces: Typefaces,
) {
    /**
     * Every colour the app uses, read as `AppTheme.current.colors`. A colour is named for what it is used for (`card`, `border`, `text`,
     * `accent.background`, `status.failed`), never for a Material slot (`surface`, `outline`, `onSurface`, `primary`, `error`): add a name
     * when a colour has a new meaning, and put two colours that belong together in a group (`accent.background` and `accent.text`).
     */
    @Immutable
    data class Colors(
        /** Behind every page. */
        val background: Color,
        /** Cards and sheets sitting on the [background]. */
        val card: Color,
        /** Outlines of cards and buttons, and dividers. */
        val border: Color,
        val text: Text,
        val accent: Accent,
        val sheet: Sheet,
        val status: Status,
        val day: Day,
        /** The ring around the menu button that fills up as the workout goes on. */
        val progressRing: Color,
        /** The circle around the arrows that change the month of the history. */
        val arrowRing: Color,
        /** The strip of the card that sets up a new workout: it has no colour of its own yet. */
        val newWorkout: Color,
    ) {
        /** The text on the [background] and on a [card]. */
        @Immutable
        data class Text(
            val primary: Color,
            /** Hints, labels and everything that should not compete with the [primary] text. */
            val secondary: Color,
        )

        @Immutable
        data class Accent(
            /** The brand colour: selected things and the main button. */
            val background: Color,
            /** Text and icons on the [Accent.background]. */
            val text: Color,
            /** The quiet version of the brand colour: tonal buttons and the selected chips. */
            val container: Color,
            /** Text and icons on the [Accent.container]. */
            val containerText: Color,
        )

        /** The workout sheet that sits at the bottom of every page. */
        @Immutable
        data class Sheet(
            val background: Color,
            /** The small bar at the top of the sheet that shows it can be dragged. */
            val handle: Color,
        )

        /** The colours a day of the plan can have in the calendar, and the text on top of them. */
        @Immutable
        data class Day(
            val red: Color,
            val orange: Color,
            val yellow: Color,
            val green: Color,
            val teal: Color,
            val blue: Color,
            val purple: Color,
            val pink: Color,
            /** Text on any of the day colours. */
            val text: Color,
        )

        @Immutable
        data class Status(
            /** Broken, and error text. */
            val failed: Color,
            /** Needs attention, but nothing is broken. */
            val warning: Color,
        )
    }

    /**
     * Every typeface the app uses, read as `AppTheme.current.typefaces`. A typeface is named for what it is used for (`body`, `title`, `poem`),
     * without `font` or `family` in the name. An app with one typeface has one field, `body`: add a field when a text gets its own typeface.
     */
    @Immutable
    data class Typefaces(
        /** All text. */
        val body: FontFamily,
    )
}
