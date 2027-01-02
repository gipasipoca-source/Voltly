![Voltly](voltly-preview-640.jpg)
# Voltly
Voltly is a free and open source Android app to check your phone's battery.

[Download](https://github.com/gipasipoca-source/Voltly/releases) | [Donate with PayPal](https://www.paypal.me/SimonePola92) | [Ko-fi](https://ko-fi.com/simonepola)

## Features
- Battery level, temperature and charging information
- Resizable home screen widget, from 1x1 to 4x4
- Battery usage chart for the last 6, 24 or 48 hours
- Light, dark, AMOLED, Dynamic, Dieselpunk, Pixel, Sunset, Liquid Glass and Newspaper themes (Dieselpunk is Art Deco brass, copper and deep teal, with the battery on an analog gauge; Dynamic follows your wallpaper colors, Material You, on Android 12 or later; Newspaper is ivory paper with black ink by day and black paper with cream ink by night, and follows your device theme)
- Battery level of connected Bluetooth devices, such as earbuds and watches
- Optional advanced features with Shizuku, for example charge cycles on Samsung devices and per-app battery usage
- Charge limit on Samsung phones: choose a level from 50% to 100% and charging stops there (requires Shizuku)
- One-time bypass: charge to 100% just for one charge without changing your limit
- Quick Settings tile with battery percentage, charging state and temperature (tap it to open the app)
- Charge alert: a notification when, while charging, the battery reaches the level you choose (50% to 100%, in steps of 5; default 80%), once per charge, with optional sound and vibration, even with the app closed
- Update notification: a background check about every hour (WorkManager) alerts you once for each new version, respecting "Later" for 24 hours; tap it to open the update window
- Updates from GitHub: manual check from the Details tab or automatic (on by default, every hour, when you open the app and in the background), with download and install inside the app; the automatic check can be turned off in Details
- A what's new window after each update, and a reminder at the top of the app if you postpone an update or the news

## What's new in 4.0.1

- Removed the Liquid Glass theme. Anyone who had chosen it goes back to the Automatic theme

## What's new in 4.0.0

- New Liquid Glass theme: translucent glass, soft highlights and light gradients. It only uses colors and shadows, so it is as light as the Light theme
- Dieselpunk: the full-screen frame is gone
- Pixel: the drawn battery no longer appears small and shifts the Status page, and text no longer peeks out under the bottom bar

## What's new in 3.8.9

- Swiping between screens no longer shakes the page: the header grows back at once (no more double title), the incoming screen no longer widens the page, and the tab bar no longer moves the WebView view.

## What's new in 3.8.8

- Swiping between screens no longer pushes the frame, titles and tab bar upwards (the WebView's elastic overscroll is turned off).

## What's new in 3.8.7

- Same as 3.8.6: the Dieselpunk golden screen frame has rounded corners and is no longer cut off (3.8.6 was not published).

## What's new in 3.8.6

- Dieselpunk: the golden screen frame now has rounded corners, so the phone's rounded screen no longer cuts them off.

## What's new in 3.8.5

- Dieselpunk: the canvas gauge is gone (too slow to load). The battery card is now the regular one, with a brass bar, a 0-100 scale and a pointer. The page opens right away.

## What's new in 3.8.4

- Dieselpunk gauge reduced to the essentials: dial, ring and needle. No gears, raised plate, gems or percentage in the centre; the needle doesn't tremble and the gauge stops drawing when the needle is still. It starts right after the first screen.

## What's new in 3.8.3

- Dieselpunk gauge simplified: no pipes, steam, condensation, cracks, moving reflections or motion sensor; dial, needle, gears and still glass stay, at a higher resolution.

## What's new in 3.8.2

- Dieselpunk is lighter: frames are now plain CSS borders (no images), the full-screen frame canvas is gone, the gauge runs at a lower resolution and frame rate, and it starts a moment after the screen appears.

## What's new in 3.8.1
- Dieselpunk is lighter: no more generated metal grain texture and no drop shadow under the cards (they keep the brass frames, rivets, gauge and frame).

## What's new in 3.8.0
- New Sunset theme (Details > Appearance): a fixed violet-to-orange gradient with dark glass cards. Light on resources: only colors and gradients, no images or animations. It is always dark inside the app; the widget keeps following Android.

## What's new in 3.7.0
- Dieselpunk: the Wood background is removed (it was too heavy); the theme is back to metal only. The option in Details > Appearance is gone, and the saved wood images are cleaned up.

## What's new in 3.6.11
- Dieselpunk: at launch the whole page now appears at once (no more piece-by-piece loading); the gauge is uncovered last, with the right textures.

## What's new in 3.6.10
- Faster cold start: the web engine is now warmed up as soon as the app process starts, while Android is still preparing the window.

## What's new in 3.6.9
- Dieselpunk: the full-screen frame is also saved on the device and reused at the next launch, so it no longer has to be redrawn every time (the wood background and textures were already cached).

## What's new in 3.6.8
- Dieselpunk: the saved dial snapshot now shows up more reliably at launch (one per background, retried if the theme arrives late, refreshed after switching Metal/Wood).

## What's new in 3.6.7
- Dieselpunk: from the second launch the gauge plate and dial appear immediately (a snapshot of the still parts, drawn by the app and kept on the device), then the live gauge takes over.

## What's new in 3.6.6
- Dieselpunk: the gauge card no longer looks empty when the app opens; a light placeholder (dark plate with a brass ring) shows until the gauge is drawn.

## What's new in 3.6.5
- No more light flash when opening the app with the Dieselpunk, Pixel or AMOLED theme: the start screen now has the same dark color as the theme (Android 13 or later, from the second launch after choosing the theme).

## What's new in 3.6.4
- Faster start with the Dieselpunk theme: the textures are saved after the first time, and the gauge is drawn right after the first screen instead of blocking it.

## What's new in 3.6.3
- Dieselpunk Wood background: the status bar and the navigation bar are now dark brown instead of dark green.

## What's new in 3.6.2
- Dieselpunk Wood background: very dark, worn wood (knots, cracks, scratches) and no more green. Cards and the bottom bar are rough wrought iron with big black rivets; the gauge plate, the gems and the "applied" message use iron and amber.

## What's new in 3.6.1
- Dieselpunk theme: new Wood background option (Details > Appearance). Light oak planks for the background and header, with black iron cards with rivets. The gauge and the bottom bar stay the same.

## What's new in 3.6.0
- New languages: German, Spanish and French, besides Italian and English. Choose one in Details > Language, or leave Auto to follow the phone (any other phone language uses English). The app, the widget, the notifications and the phone information are translated; the update notes stay in Italian and English.
- Widget: current and power now update every second while the screen is on and the real-time update is on.

## What's new in 3.5.4
- Fix: the update window and the Release page now show the right news. Since 3.1.1 they repeated an old text about the Dieselpunk steam.
- Widget: choose what the third and fourth items show in Details > Widget (cycles, health, voltage, current, power or capacity), with a menu that follows the selected theme.

## What's new in 3.5.3
- Widget: in Details > Widget you can now choose what the third and fourth items show (they were Cycles and Health): cycles, health, voltage, current, power or capacity. Current, power and capacity are read from Android; if the phone does not provide them the widget shows a dash.

## What's new in 3.5.2
- Usage tab: if the phone does not record that the charger was unplugged (seen on some Xiaomi/Poco phones), the chart and the charge list no longer show a charge that lasts for hours: the charge ends when the level stops rising.

## What's new in 3.5.1
- Dieselpunk theme: the glass reflection with the tilt now slides along the rim of the glass like on a dome (it no longer detaches and floats over the dial); the lamp highlight still moves inside the glass.

## What's new in 3.5.0
- Dieselpunk theme: the reflection on the gauge glass now moves as you tilt the phone (the big reflection slowly, the lamp highlight a bit more). The motion sensor is read only while the gauge is on screen and the app is open; it needs no permission. With "Remove animations" on, or without a sensor, the reflection stays still and only the occasional light sweep remains.

## What's new in 3.4.3
- Widget: with the background opacity raised, text and icons no longer vanish (white on white); they always follow the same light or dark choice as the background.

## What's new in 3.4.2
- Pixel theme: while charging, only the next battery segment blinks; the bolt now stays lit.
- Details: the note on connected devices no longer mentions watches.

## What's new in 3.4.1
- Pixel theme: when you scroll, the maze behind the title now disappears completely (and stops) so the small title reads clearly; it comes back and restarts when you return to the top.

## What's new in 3.4.0
- Pixel theme: there is now a pixel-art maze behind the title. A spark eats the energy dots on its own and runs from three bugs; with the yellow bolts in the corners it can chase them for a few seconds. In Details, Appearance, you can pick 30 (default) or 60 frames per second. It stops when the app is in the background and with Android's "Remove animations".

## What's new in 3.3.1
- Pixel theme: the white edge at the top of the first window on each tab is no longer hidden under the header; the window now shows its full outline.

## What's new in 3.3.0
- New Pixel theme in the style of retro video games: a pixel font, windows with stepped borders, key-style buttons, a pixel-art battery with segments like hit points and a bolt that blinks while charging, and a starry night background. Pick it in Details, among the themes. Other themes and the widget are unchanged.
- The Futuristic theme has been removed: anyone using it goes back to Automatic.
- Dieselpunk: the pipes at the sides now rest on the plate, between the dial and the edge, with collars and a bolted base; they no longer cut across the edge and no longer look suspended. The turquoise gems moved to the top corners.
- Dieselpunk: the gears turn a bit faster when the charger is unplugged; while charging, the steam comes out of both pipes continuously, as a tall column rising straight up, instead of in puffs.
- Quick Settings tile: new One UI-style icon, with the level following the battery and a bolt when the charger is connected.

## What's new in 3.2.8
- Dieselpunk: the gears at the sides of the gauge are now whole (their teeth used to be cut off by the edge), mesh with a real gap between the teeth without overlapping, and the plate casts a shadow on them so they clearly sit behind it.

## What's new in 3.2.7
- Dieselpunk: aged dial with inner shadow and oxide stains, turquoise gems that pulse while charging, a glint of light that sweeps across the glass now and then, a needle with a metallic sheen, thicker glass and condensation droplets when it is hot, and cards with an inner shadow for more depth.

## What's new in 3.2.6
- Dieselpunk: the gauge glass has a more realistic reflection (curved glare, bright crescent on the rim and a highlight) and the steam from the pipes is larger, denser and easier to see, and it lingers in the air for a moment before fading.

## What's new in 3.2.5
- Dieselpunk: the gauge now shows brass and copper gears turning inside the medallion, the glass has a more realistic reflection, and the pipes and side gears have more realistic light and materials.

## What's new in 3.2.4
- Dieselpunk: the status text under the medallion (for example "Charging · AC charger") is larger and runs on two lines, with the indicator on the first. Other themes and the widget are unchanged.

## What's new in 3.2.3
- Usage: in place of "Time before recharge" (it repeated the line above the chart) there is now "Overnight drain": the average %/h between midnight and 7 am in the chosen period, handy to spot hidden drain while the phone sits idle. With less than 30 minutes of battery use at night in the period it shows n.d. Phone: tapping the "Sensors" row opens the full list of every sensor in the phone, with name and vendor. Usage: below "Since last charge" two new cards, "Recent discharges" and "Recent charges", with the last 5 sessions of each kind (start, duration, level from → to) from about 48 hours of history, so there can be fewer than 5. Other themes and the widget are unchanged.

## What's new in 3.2.2
- Connected devices: earbuds that Android lists as two entries with different percentages (for example "Galaxy Buds4 Pro" and the name you chose) now appear once, with your name and the lower percentage. Other themes and the widget are unchanged.

## What's new in 3.2.1
- Connected devices: if Android lists the same earbuds twice (same type and same percentage) they now appear once, with the name you chose rather than the factory "Galaxy ..." name. Separate left and right earbud levels can't be read by a normal app. Other themes and the widget are unchanged.

## What's new in 3.1.4
- More reliable update check: a longer wait (10 seconds) and a second try if the network drops for a moment. If the manual check fails, a short reason now appears next to the error (for example GitHub's response code), so you can tell what went wrong.
- Fixed a bug: switching from Dieselpunk to another theme left the full-screen golden border.

## What's new in 3.1.3
- The Quick Settings tile now shows only the battery temperature (for example 28.4 °C); tap it to open the app.

## What's new in 3.1.2
- Dieselpunk looks less "drawn": the brass and copper bezel, the stepped structure, pipes, flanges, rivets and gems now have real bevels and relief lit from the top left, with metal grain and patina. The screen and card frames and the title ornaments are raised brass and copper bands.
- More gears: there are now 6, in two chains of three on the sides of the gauge, with meshing teeth and slow rotation in opposite directions. Other themes and the widget are unchanged.

## What's new in 3.1.1
- Dieselpunk: the steam now follows the battery temperature. Below 18 °C none; 18-25 °C a small puff every 30 s; 25-35 °C every 15 s; 35-38 °C every 5 s; from 38 °C a light continuous steam from the pipes.
- From 40 °C the steam is more obvious, the gauge glass cracks and the needle trembles much more, as if under pressure. The bands blend smoothly, with no jumps, and the percentage and numbers stay readable. Other themes and the widget are unchanged.

## What's new in 3.1.0
- New "One-time bypass" card in the Limit tab: charge to 100% just for this charge, without changing your limit. The limit comes back by itself when you unplug the charger or reach 100%, or right away if you cancel.
- The "Support the project" card is now at the bottom of the Details tab.
- The Dieselpunk theme is redone in 1930s Art Deco style: aged matte brass and copper, metal plates with stepped frames and rivets, and a gauge set in a stepped structure with integrated pipes and gears. Other themes and the widget are unchanged.

## What's new in 3.0.0
- The Dieselpunk theme is redone: the battery gauge (drawn with Canvas only, no images) now looks like real raised metal, with a brushed and lightly oxidized brass and copper bezel, rivets, screws, bevels and consistent lights and shadows, on deep teal.
- Brass and copper gears on the sides turn slowly in opposite directions, faster while charging. Pipes with valves and steam vents sit at the sides: the vents puff (never a continuous jet) about every 25-35 seconds at rest and every 6-10 seconds while charging, more often and bigger with high power or temperature, and with a stronger pressure vent every now and then when the battery is at 100% while charging.
- The needle has inertia and a barely visible tremble, with its own shadow on the dial. The percentage is always readable.
- The animations are light (at most 30 frames per second, at most 40 particles) and stop when the app is in the background, when the card is off screen, or with the system "reduce animations" setting. Other themes and the widget are unchanged.

## What's new in 2.9.0
- New Quick Settings tile with the battery percentage, charging state and temperature. Tap it to open Voltly. To add it, swipe down, tap the pencil and drag "Voltly" to the active tiles (Android 13 or later can also add it from Details > Notifications).
- New charge alert (Details > Notifications): a system notification when the battery reaches the threshold you choose with the slider (50% to 100%, steps of 5, default 80%) while charging. Once per charge, with sound and vibration options, even with the app closed. It is off until you turn it on, and it keeps a small silent notification on, because Android does not let a closed app see battery changes otherwise.
- New update notification: the update check also runs in the background about every hour (WorkManager, only with a network connection) and Android notifies you once for each new version, in addition to the window and the reminder at the top that were already there. "Later" is respected for 24 hours. Tap the notification to open the update window. It follows the automatic check and can be turned off in Details.
- Android 13 or later: Voltly asks for the notification permission, and Details > Notifications tells you when it is blocked. Separate notification channels: charge alert, available updates and widget.

## What's new in 2.8.12
- The TikTok button is gone from the "Support the project" card: PayPal and Ko-fi remain.

## What's new in 2.8.11
- New Dieselpunk theme (Art Deco brass, copper and deep teal). The main battery card becomes an analog gauge drawn on a canvas, with an animated needle on the real level. App only: the widget and the other themes are unchanged.

## What's new in 2.8.10
- Fixed: in-app update downloads work again after the GitHub repository was renamed to Voltly (update once from the Release page, later updates install in the app).

## What's new in 2.8.9
- All sliders now give a light haptic tick on every value, a bit stronger at 0%, 50% and 100%.

## What's new in 2.8.8
- Widget: with the background opacity at 0%, text and icons turn white, in both light and dark themes.

## What's new in 2.8.7
- The "Support the project" card in the Limit tab now has four buttons: PayPal, Ko-fi and two more. They follow your theme.

## What's new in 2.8.6
- Voltly is the app's new name.
- New Newspaper theme: ivory paper with black ink by day, black paper with cream ink by night. It automatically follows your device theme.
- More frequent update checks, every hour.
- You can now download and install updates directly in the app, without going to GitHub.
- If you postpone an update or the what's new notes, a reminder will stay at the top of the app.
- After an update, a what's new window will appear on first launch.
- New Dynamic theme (Material You), from 2.8.5: in Details, under Appearance, choose Dynamic to use the colors of your wallpaper on Android 12 or later. It follows the light or dark mode of the phone, and on older Android versions it falls back to the system light or dark theme.
- The Status screen no longer shows "None (on battery)" (also from 2.8.5): when the phone is not charging it just says "Discharging".

## Privacy
No ads and no tracking. The only network connections are the update check to GitHub (also in the background, about every hour) and, when you choose to install an update, its download from GitHub. The automatic check, and with it the background check and the update notification, can be turned off in Details.

## Requirements
- Android 10 or later
- Shizuku is optional: the app works without it, it only unlocks the advanced features

## Download
The APK file is available on the [Releases page](https://github.com/gipasipoca-source/Battery/releases) on GitHub. Download the latest APK, open it on your phone and install it. Android may ask you to allow installing apps from your browser or file manager, because the app does not come from Google Play. Once the app is installed, later updates can be downloaded and installed from inside the app; Android will ask you once to allow Voltly to install apps.

## Support the project
This app is free and developed in my spare time.
If you find it useful and want to support development, you can make a small donation:

[Donate with PayPal](https://www.paypal.me/SimonePola92)

## License
This project is licensed under the GNU GPL-3.0 license. See the LICENSE file for details.

## Support

If you find this app useful and would like to support its development, you can [buy me a coffee on Ko-fi](https://ko-fi.com/simonepola). Thank you! ☕
