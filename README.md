# Compose Animations Playground

A collection of **25+ hand-built animations** written with [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/).
One shared codebase runs on **Android, Desktop (JVM) and iOS**.

Each animation recreates a well-known piece of motion design (app splash screens, loaders, gestures and
playful micro-interactions) using only Compose primitives. There are no Lottie files and no video assets:
everything is `Canvas`, `graphicsLayer`, `Animatable`, transitions and coroutines.

https://user-images.githubusercontent.com/4393101/199271371-d269ec62-56b5-4f24-ae3c-be9465a1cc7c.mp4

## What you can learn here

| Technique | Where to look |
|---|---|
| Sequencing steps with `Animatable` + coroutines (`launch`, `joinAll`, `delay`) | Android MAD Skills, Google I/O, Like Button, Twitter Splash |
| `rememberInfiniteTransition` + `keyframes` for looping motion | Duolingo Owl, Diwali Flame, Shooting Stars, GitHub 404 |
| Custom drawing with `Canvas`, `Path`, `drawArc` and polar math | iOS Sleep Schedule, Yahoo Weather, Planetary System, Glowing Ring |
| Gesture-driven animation (`pointerInput`, drag, long-press, fling) | Pull To Refresh, iOS Sleep Schedule, macOS Dock, Toolbar Control |
| Spring physics (`spring`, damping and stiffness) | Chat Reactions, Menu To Close, Scaling Rotating Loader |
| Draw-phase reads (lambda `graphicsLayer` / `offset`) to avoid recomposing every frame | Netflix Intro, Twitter Splash, Yahoo Weather |
| Blur, gradients and layered compositing | Netflix Intro, Diwali Flame, Shooting Stars |
| Lightweight particle systems | Planetary System, Pull To Refresh night sky, Dribbble Circle Touch |

## Animations

All sources live in [`common/src/commonMain/.../ui/animations/anmolverma`](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma).
They appear in the app in the order below. Use the ◀ ▶ buttons to move between them.

| # | Animation | Highlights | Interaction |
|---|---|---|---|
| 1 | [Netflix Splash](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/NetFlixSplashAnim.kt) | "NETFLIX" is drawn stroke by stroke, and each stroke starts when the previous one finishes (`animate*AsState` + `finishedListener`) | – |
| 2 | [macOS Dock](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/MacOsxDock.kt) | Icons magnify near the pointer, with icon bounce driven by `animate*AsState` | Hover (desktop) / long-press and drag |
| 3 | [iOS Sleep Schedule](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/IOSSleepSchedule.kt) | Bedtime/wake-up dial: drag position becomes a time via `atan2`, with Canvas arcs and haptics | Drag the handles around the ring |
| 4 | [Loading Indicators](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/loadingindicators) | Six loaders (dots, bars, pulse) ported from SwiftfulLoadingIndicators | – |
| 5 | [Pull To Refresh](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/pulltorefresh/PullToRefreshYalantis1.kt) | Clouds and a paper plane in a header, built from coordinated `Animatable`s plus a twinkling star particle field | Drag the list down and release |
| 6 | [Flutter Onboarding Copy](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/RandomFlutterCopy.kt) | Sheet height, button and hint all follow the pager's scroll offset | Swipe the pager / tap "Get Started" |
| 7 | [Glowing Ring Loader](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/GlowingRingLoader.kt) | Spinning glowing arc made with Canvas `drawArc` and an infinite transition | – |
| 8 | [Yahoo Weather Sun & Moon](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/YahooWeatherAndSun.kt) | Sun travels a dashed arc (polar math) while daylight sweeps in behind it | – |
| 9 | [Twitter Splash](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/TwitterSplashAnimation.kt) | Logo "breathes", then zooms until it fills the screen | – |
| 10 | [Android Dev MAD Skills](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/AndroidMadSkills.kt) | Three-act intro built from morphing ovals and many coordinated `Animatable`s | – |
| 11 | [Shooting Stars](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/ShootingStarsAnimation.kt) | Keyframed streaks over a radial-gradient sky, with blur | – |
| 12 | [Netflix Intro](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/NetFlixIntroAnimation.kt) | The NETFLIX wordmark is written stroke by stroke, its letters slide into the N, then a port of the pure-CSS N intro (matched frame by frame to the original) plays: brush-wipe strokes, a 15× zoom and glowing light streaks. All drawn in DrawScope from one timeline, with play/pause, seek, frame-step and speed controls | – |
| 13 | [Google I/O 2022](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/googleio2022/GoogleIO.kt) | Logo intro made of staggered `animate*AsState` plus coroutine-sequenced shapes | Plays once; revisit to replay |
| 14 | [GitHub 404](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/Github404.kt) | Floating Octocat and spaceship with scaling shadows, all on one infinite transition | – |
| 15 | [Scaling Rotating Loader](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/ScalingRotatingLoader.kt) | Breathing dot with springy spinning arcs | – |
| 16 | [Planetary System](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/planetarysystem/PlanetarySystem.kt) | Sun, planets and moons orbiting over a star field; a Canvas simulation driven by a frame clock | – |
| 17 | [Like Button](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/LikeAnimation.kt) | Squash, tilt and an orb burst made of sequenced `Animatable`s | Tap the thumb |
| 18 | [Slack Splash](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/SlackAnimation.kt) | Logo spins, arms grow into pills, and the wordmark fades in letter by letter | – |
| 19 | [Diwali Flame](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/DiwaliFlame.kt) | Flickering diya flame built from stacked, blurred teardrop layers | – |
| 20 | [Chat Message Reactions](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/ChatMessageReactions.kt) | Emoji picker that springs open, each emoji scaling from its own origin | Tap the button |
| 21 | [Menu To Close](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/MenuToClose.kt) | Hamburger morphs into an ✕ using spring rotations | Tap the icon |
| 22 | [Toolbar Control](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/CoolToolbarControl.kt) | Vertical toolbar where items pop out while you drag through them | Long-press an icon, then drag |
| 23 | [Dribbble Circle Touch](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/DribbleCircleTouch.kt) | Tap burst that throws a random set of shapes outwards | Tap the circle |
| 24 | [Notification Bell](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/BellAnimation.kt) | Bell swings from a top hinge (`TransformOrigin`) on `keyframes` | – |
| 25 | [Duolingo Owl](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/animations/anmolverma/DuolingoBird.kt) | Dancing owl drawn entirely with Canvas `Path`s and many infinite loops | Tap the owl |

## Demos

<table>
<tr>
<td><b>Duolingo Owl</b><br/><video src="https://user-images.githubusercontent.com/4393101/184520116-244a92d5-95c6-4da6-ba28-c755ca63ec1c.mov"></video></td>
<td><b>Netflix Intro</b><br/><video src="https://user-images.githubusercontent.com/4393101/160244845-c0f0b5fa-e069-4249-b8bb-a643628529af.mp4"></video></td>
</tr>
<tr>
<td><b>Slack Splash</b><br/><video src="https://user-images.githubusercontent.com/4393101/160245259-f4fedfcb-0b6c-4ca7-9fed-126348b87a76.mp4"></video></td>
<td><b>Loading Indicators</b><br/><video src="https://user-images.githubusercontent.com/4393101/166666261-f00dbcbd-c595-4ac2-bccb-fbe3fabc40e8.mp4"></video></td>
</tr>
<tr>
<td><b>Loading Indicators (2)</b><br/><video src="https://user-images.githubusercontent.com/4393101/166669205-0c33de87-331d-438f-8900-61c98bb25b64.mp4"></video></td>
<td><b>Pull To Refresh</b><br/><video src="https://user-images.githubusercontent.com/32521663/157591031-b8d3ffde-5195-4ad2-9b23-c5e2846e3e4c.mp4"></video></td>
</tr>
<tr>
<td><b>Chat Message Reactions</b><br/><video src="https://user-images.githubusercontent.com/32521663/157591309-4edaa24b-e0b4-4d89-a64f-a81e29921086.mp4"></video></td>
<td><b>Like Button</b><br/><video src="https://user-images.githubusercontent.com/32521663/157591325-2f476657-6b55-4f01-ad30-ddbda66cd66d.mp4"></video></td>
</tr>
<tr>
<td><b>Menu To Close</b><br/><video src="https://user-images.githubusercontent.com/32521663/157591331-460b525d-0441-4601-b6f7-d0b2ed1e76b3.mp4"></video></td>
<td><b>Notification Bell</b><br/><video src="https://user-images.githubusercontent.com/32521663/157620834-6a53ef52-9755-4a8b-a053-5d2bd737b00a.mp4"></video></td>
</tr>
<tr>
<td><b>Glowing Ring Loader</b><br/><video src="https://user-images.githubusercontent.com/32521663/157807787-a227b339-2b70-40b1-84d5-840be9cd46d9.mp4"></video></td>
<td><b>Planetary System</b><br/><video src="https://user-images.githubusercontent.com/4393101/158027145-955ff386-d04d-4f70-920e-44d33c279730.mp4"></video></td>
</tr>
<tr>
<td><b>Yahoo Weather Sun & Moon</b><br/><video src="https://user-images.githubusercontent.com/32521663/157847448-81663201-25c7-44d6-9f77-15dfb5f1c590.mp4"></video></td>
<td><b>Scaling Rotating Loader</b><br/><video src="https://user-images.githubusercontent.com/4393101/158059803-4511f9f4-43a7-45e3-bbb8-778cc4115596.mp4"></video></td>
</tr>
<tr>
<td><b>iOS Sleep Schedule</b><br/><video src="https://user-images.githubusercontent.com/32521663/158831088-889db247-5a68-4257-8e46-fb8505ce210c.mp4"></video></td>
<td><b>GitHub 404</b><br/><video src="https://user-images.githubusercontent.com/32521663/158949510-1bcec867-bf71-4f79-9469-d78bf16aedf2.mp4"></video></td>
</tr>
<tr>
<td><b>Twitter Splash</b><br/><video src="https://user-images.githubusercontent.com/32521663/158961033-205137ae-213a-4dd3-8ef6-b393b8befed3.mp4"></video></td>
<td><b>Android Dev MAD Skills</b><br/><video src="https://user-images.githubusercontent.com/32521663/159110243-b18ff462-febc-48b4-a00e-d77d63a9dc2c.mp4"></video></td>
</tr>
</table>

## Running it

Requirements: JDK 11–17, the Android SDK (for the Android target) and Xcode (for iOS).

```bash
# Desktop (fastest way to try everything)
./gradlew :desktop:run

# Android: install on a connected device or emulator
./gradlew :android:installDebug

# iOS simulator (experimental Compose UIKit support)
./gradlew :iOSApp:iosDeployIPhone13ProDebug
```

## Project structure

```
common/     Shared code: every animation, the pager, theme and expect/actual helpers
  src/commonMain/.../ui/AnimationsPager.kt   ← list of showcases; add new animations here
  src/commonMain/.../ui/animations/          ← the animations
  src/{android,desktop,ios*}Main/            ← platform text drawing, image loading, resources
android/    Android app entry point (MainActivity)
desktop/    Desktop entry point (Main.kt)
iOSApp/     iOS entry point (UIKit)
```

The platform entry points pass the window size to `App` through `LocalWindow`, so animations
that need screen dimensions (splash zooms, star fields) adapt to resizing and rotation.

### Adding an animation

1. Create a `@Composable` in `common/src/commonMain/.../ui/animations/`.
2. Register it in the `showcases` list in [`AnimationsPager.kt`](common/src/commonMain/kotlin/dev/baseio/composeplayground/ui/AnimationsPager.kt):
   ```kotlin
   Showcase("My Animation") { MyAnimation() },
   ```

## Credits

Built by **Anmol Verma**. Several pieces recreate designs or animations by others:

- Chat reactions, Like button, Menu to close, Glowing ring, Yahoo sun & moon, Scaling loader: inspired by
  [Amos Gyamfi](https://github.com/amosgyamfi)'s SwiftUI animation libraries
  ([swiftui-animation-library](https://github.com/amosgyamfi/swiftui-animation-library),
  [swiftui-spring-animations](https://github.com/GetStream/swiftui-spring-animations))
- Loading indicators: [SwiftfulLoadingIndicators](https://github.com/SwiftfulThinking/SwiftfulLoadingIndicators)
- Netflix intro: [Claudio Bonfati's pure-CSS Netflix intro](https://dev.to/claudiobonfati/netflix-intro-animation-pure-css-1m0c)
- Pull to refresh: [Yalantis on Dribbble](https://dribbble.com/shots/1623131-Pull-to-Refresh)
- Notification bell: [Ritika Agrawal](https://twitter.com/ritikaagrawal08/status/1500391227946336260)
- Toolbar control: [Janum Trivedi](https://twitter.com/jmtrivedi/status/1517561485622321152)
- MAD Skills intro: [@AndroidDev](https://twitter.com/androiddev/status/1504564052026081286)

Brand names and logos belong to their respective owners. They are recreated here for learning purposes only.
