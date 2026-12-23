# Exercise list in the workout sheet

## Header (the tab at the top of the workout sheet)

While a workout is in progress, the header shows, instead of the current exercise:

1. The name of the day, e.g. "Push day".
2. Below it, the text "Exercise X of Y".

To the left of that text, the circle with a play icon becomes a **menu icon** (three horizontal lines, like a hamburger menu).

## Exercise list

Tapping the menu icon replaces the content of the workout sheet with a list of all the exercises of the day, each with an icon for its state:

- **Done**: a tick.
- **Current** (the selected one): an "ongoing" icon.
- **Not started**: a "not started" icon.

Tapping an exercise in the list jumps to it: the list closes and the sheet shows that exercise.

## Order: "up next" is the first exercise not yet completed

The user is not forced to follow the routine's order. Example: bench press is done and cable flies are next, but the cable machine is occupied. The user opens the list, picks another exercise, does it, and when it is finished the next exercise is the cable flies again.

So the next exercise after finishing one is always **the first exercise in the day's list that is not yet completed**, and not the exercise that follows the current one in the routine. This also applies to the "Up next: ..." text in the sheet.

## Notes

- The current exercise and the done exercises must survive closing the app, like the rest of the auto-saved workout.
- Skipping an exercise counts as finishing it.
- Add unit tests for the "first not completed" rule in `WorkoutSheetViewModelTest`, and a preview and a screenshot preview for the list.
