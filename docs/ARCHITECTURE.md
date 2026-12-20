# Architecture

Lumen is one `AppWidgetProvider` and a small Compose screen. The widget is a bitmap Lumen draws itself, placed in
an `ImageView` through `RemoteViews`.

| File | Responsibility |
|---|---|
| `ClockWidget.kt` | Word clock lines, the provider, the minute alarm |
| `Slot.kt` | `inSlot` sizes art to the slot, `ink` is the white text paint, `shadeOf` the dark cloud under it |
| `MainActivity.kt` | The clock full screen, with how to add the widget |

## Why a bitmap

`RemoteViews` can't load custom fonts into a `TextView`, can't blur a text shadow wide enough, and Samsung's lock
screen restyles text widgets with its own font and size. Drawing to a bitmap gives the exact type, the cloud
behind it, and the same result on every host.

## One size, any slot

`inSlot` reads the slot's size from `getAppWidgetOptions` and draws into a bitmap exactly that size, so the host
shows it 1:1. The text starts `PAD` (20 dp) from the slot's left edge and sits at the bottom of the slot.

## The dark cloud

`shadeOf` copies the text paint, strokes it 6 dp thick and blurs it 12 dp, at 55% black. On dark wallpapers it
disappears; on light ones it is what makes the white readable.

## The clock tick

An exact `RTC` alarm (not `RTC_WAKEUP`) fires at the next minute. While the screen is off it waits, then fires as
soon as the phone wakes, so the lock screen is right when you look and the phone is never woken for it.
`MY_PACKAGE_REPLACED` restarts the chain because an app update cancels alarms.

Samsung holds non-waking alarms for frozen apps, which left the clock minutes stale; the companion launcher
[Fluid](https://github.com/aaryann123/fluid-launcher) broadcasts `app.lumen.TICK` on screen-on to redraw it.
