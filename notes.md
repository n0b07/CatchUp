# notes

catch_up learning phase 2 - gps radar app (campus assassin thing)

radar w no map. me = dot in middle, prey = dot placed by dist + direction. prey is hardcoded campus coord for now

need:
- location perm at runtime, handle deny properly
- live gps (FusedLocationProviderClient, high accuracy, every few sec)
- haversine dist + bearing on screen
- zones: cold >500m, warm 100-500, hot <100
- bonus: compass rotation, smooth gps (moving avg, kalman later)
- lvl 2: foreground service + notif ("hunting active - prey 120m NE") + stop btn, has to work when minimised
- submit repo link + readme + apk in group

## done so far
- step 0 setup done. empty activity (compose), minSdk 26, runs on emulator, pushed
- 1.1 added lifecycle-runtime-compose lib
- 1.2 FINE + COARSE location in manifest
- 1.3 LocationPermission.kt (permission gate)
- 1.4 wrapped the app in LocationPermissionGate in MainActivity (shows "Location allowed. Radar coming soon." when precise is allowed)
- moved project to Documents/NITK/ACM/CatchUp (next to Nexus_AI)
- 1.5 tested all perm cases on emulator, all work:
  - fresh install -> "needs your precise location"
  - approx only -> asks for precise
  - precise -> "location allowed"
  - deny once -> try again screen, deny twice -> blocked, open settings
  - turn it on in settings + back -> goes straight in (resume effect works)
- to reset perms: long press app in app drawer -> app info -> permissions -> location. or uninstall + run again for a totally fresh start
- apps dont show on home screen, theyre in the app drawer (drag up from home)

step 1 done

step 2 live gps
- 2.1 added play-services-location 21.3.0 (googles location lib, has FusedLocationProviderClient). this time added a version line in [versions] too since its not from the androidx family

- 2.2 LocationUpdates.kt -> locationUpdates(context) gives a Flow<Location>, new one every ~2s
  - fused client = googles location thing (gps + wifi + cell towers mixed)
  - LocationRequest: PRIORITY_HIGH_ACCURACY, every 2000ms, not faster than 1000ms
  - LocationCallback = google calls this when it has a new location. trySend pushes it into the flow
  - awaitClose = cleanup when nobody listens anymore -> removeLocationUpdates (gps off, saves battery)
  - @SuppressLint("MissingPermission") cos android cant see that the gate already checked the perm
  - nothing shows on screen yet, nobody is collecting the flow

- 2.3 RadarViewModel.kt -> location: StateFlow<Location?> (the scoreboard, always has the latest location, null before the first fix)
  - AndroidViewModel instead of ViewModel cos it needs the app context for locationUpdates
  - stateIn turns the flow (tap) into a StateFlow (scoreboard)
  - WhileSubscribed(5000) = gps only runs while the screen is watching. waits 5s before stopping so rotating the phone doesnt restart gps
  - added lifecycle-viewmodel-compose lib (for viewModel() in compose, used in 2.4)

- 2.4 RadarScreen.kt -> shows lat, lng, accuracy. "Waiting for GPS…" until the first fix
  - viewModel() gets the backpack (same one after rotation)
  - collectAsStateWithLifecycle watches the scoreboard, stops watching when app goes to background -> gps stops after 5s
  - val here = location cos kotlin cant smart cast a `by` property after the null check
  - "%.6f".format(x) = 6 decimals, like printf. 6 decimals of lat ~ 10cm
  - MainActivity: swapped the placeholder text for RadarScreen()

- 2.5 tested: emulator extended controls (... above the phone / ctrl+shift+a) -> location -> search NITK Surathkal -> set location. numbers changed to ~13.01, 74.79 within ~2s. other places work too
  - if nothing changes, reopen the app then set location again

step 2 done

step 3 maths
- prey = NITK campus point 13.011846, 74.794848 (in Prey.kt, hardcoded for now)
- 3.1 GeoMath.kt
  - distanceMeters = haversine. earth radius 6371 km. works on a sphere so its accurate even far away (flat pythagoras goes wrong)
  - bearingDegrees = direction from me to prey, 0 = N, 90 = E, 180 = S, 270 = W. atan2 gives -180..180 so +360 %360 makes it 0..360
  - compassDirection = 8 names (N NE E SE S SW W NW), each covers 45 deg. +22.5 so N covers 337.5-22.5
  - sin/cos want radians not degrees -> Math.toRadians
  - coerceAtMost(1.0) cos rounding can make sqrt(a) like 1.0000000001 and asin breaks above 1
- GeoMathTest.kt in app/src/test: 1 deg lat ~ 111195 m, same place = 0, N/E/S/W bearings, compass names. runs on laptop, no emulator. right click file -> run

- 3.2 RadarScreen shows prey name, distance, direction under the coords
  - distance + bearing recalculated every new location (every redraw)
  - formatDistance: under 1000 -> "742 m", else "1.35 km"
  - direction shows name + degrees eg "NE (47°)"
  - ${...} inside a string = put the value in (string template)

- running tests switches the run config (dropdown next to the play btn) to GeoMathTest -> play just reruns tests. switch it back to "app"

step 3 done

step 4 radar
- 4.1 RadarView.kt -> canvas w 3 rings (100m, 500m, 1km), faint cross lines, me = dot in middle
  - aspectRatio(1f) = square
  - radius = half the smaller side
  - radarFraction = how far out from the centre (0 = middle, 1 = edge). uses sqrt so close distances get more room. linear would make the 100m ring tiny (10% of radius), sqrt makes it ~32%. 500m ~71%
  - anything past 1km gets stuck at the edge (coerceIn)
  - colours from MaterialTheme so it works in light + dark mode
  - shown at the top of RadarScreen for now, layout gets tidied in 4.3

- 4.2 prey dot (red, error colour from theme)
  - RadarView now takes distance + bearing
  - how far out = radius * radarFraction(distance)
  - x = centre.x + r * sin(bearing), y = centre.y - r * cos(bearing)
  - sin for x / cos for y (not the usual maths way round) cos bearings start at north and go clockwise. minus on y cos y goes down on screen
  - N = straight up, E = right, S = down, W = left
  - for now up = north always. compass rotation is step 6
  - moved the distance/bearing calc above the radar in RadarScreen so the radar can use them

- 4.3 tidied the screen: "Hunting: NITK" on top, radar, then BIG distance + direction, my coords + accuracy small and grey at the bottom
  - MaterialTheme.typography = the themes text sizes (displaySmall big, titleLarge, titleMedium, bodySmall small)
  - onSurfaceVariant = the themes quieter grey text colour
  - most important stuff biggest, extra info small

- 4.4 tested: next to nitk -> dot near centre, few hundred m -> between rings, mangalore -> stuck on top edge

step 4 done

step 5 zones
- 5.1 Zone.kt -> enum Hot/Warm/Cold, each w a label
  - Zone.forDistance(m): under 100 = hot, 100 to 500 = warm, over 500 = cold
  - exactly 100 and exactly 500 count as warm (task says warm 100-500)
  - companion object = stuff that belongs to the enum itself not one value, like static in c++. so its Zone.forDistance(...)
  - limits are named constants (HOT_UNDER_M, WARM_UP_TO_M) so theyre easy to change
  - ZoneTest.kt checks the edges (99.9, 100, 500, 500.1)

- 5.2 zone colours: hot = red, warm = orange, cold = blue
  - zoneColor(zone) in RadarScreen. `when (zone)` w no else -> kotlin checks every zone is covered, add a 4th zone and it wont compile till you give it a colour
  - Color(0xFFE53935) = hex colour. first FF = fully solid (alpha), then red green blue
  - big bold zone word above the distance in that colour
  - prey dot uses the zone colour now (RadarView takes preyColor instead of picking red itself)
  - kept colours out of Zone.kt so the zone logic doesnt depend on compose (tests stay simple)

- 5.3 tested all 3 zones w emulator locations, colours + words right

step 5 done

step 6 bonus
- 6.1 compass rotation
  - Compass.kt -> headingUpdates(context): Flow<Float>, which way the phone points, 0 = N, 90 = E
  - uses the rotation vector sensor (android mixes magnetometer + accelerometer + gyro into one). same callbackFlow idea as LocationUpdates
  - getRotationMatrixFromVector + getOrientation -> orientation[0] = azimuth (compass angle) in radians, -pi..pi -> degrees 0..360
  - if the phone has no such sensor the flow just closes -> heading stays null -> radar stays north-up
  - SENSOR_DELAY_UI = updates fast enough for a screen (~60ms)
  - viewmodel: heading StateFlow, same stateIn + WhileSubscribed as location
  - RadarView: prey angle = bearing - heading. if prey is N (0) and im facing E (90) -> prey is -90 = to my left. makes sense
  - north marker = small dot on the outer ring at -heading, so you can see where north is
  - bottom line shows "Phone facing 45°" or "No compass: north is up"
  - its magnetic north not true north, ~1-2 deg off here, doesnt matter
  - only right when phone is held upright in portrait
  - test on emulator: extended controls -> virtual sensors -> rotate the phone (Z-rot)

- 6.2 gps smoothing (Smoothing.kt)
  - gps jumps around a few m even standing still (jitter). moving average = average of the last 4 positions, so jumps get evened out
  - MovingAverage keeps a window (ArrayDeque) of the last 4. add a point -> drop the oldest if over 4 -> return the average
  - LatLon = tiny data class just lat + lon. plain kotlin so it can be unit tested (android Location doesnt work in laptop tests)
  - smoothed(4) = my own flow operator. takes the gps tap, gives a smoothed tap. used in the viewmodel: locationUpdates(...).smoothed(4).stateIn(...)
  - Location(raw).apply { } = copy the real location (keeps accuracy, time etc) and swap in the averaged lat/lon
  - tradeoff: bigger window = smoother but lags behind. 4 fixes at 2s = ~8s of history, ok for walking
  - MovingAverageTest: first point = itself, 2 points = midpoint, old points get dropped
  - kalman filter = the smarter version (task says later), not doing it now

- 6.3 compass dial round the radar (like a real compass app) instead of the single north dot
  - radar shrunk to 70% of the space, dial in the outer 30%
  - ticks every 10 deg, longer + thicker every 30
  - labels every 30: N E S W at 0/90/180/270 (bigger, bold, N red), numbers for the rest
  - whole dial turns w the phone (same "degrees - heading" as the prey dot)
  - small triangle at the top = which way the phone points. doesnt move
  - at(degrees, distance) = little helper inside the canvas that turns "angle + how far out" into x,y. used for ticks, labels and prey
  - text on a canvas needs rememberTextMeasurer -> measure the text (to know its size) -> drawText centred on the spot
  - no compass -> heading null -> dial just stays N up
  - first version was hard to read on a small screen -> bigger labels (N E S W 20sp bold, numbers 13sp medium), thicker + longer ticks, radar 64% instead of 70% so the dial gets more room

step 6 done

step 7 level 2 (foreground service)
- service = part of an app that runs w no screen. activity = screen, service = background worker
- foreground service = a service android promises not to kill, BUT it has to show a notification the whole time so the user knows
- 7.1 manifest + empty TrackingService.kt
  - FOREGROUND_SERVICE = allowed to run one
  - FOREGROUND_SERVICE_LOCATION = android 14+ wants the type too (location)
  - POST_NOTIFICATIONS = android 13+ needs permission to show notifs (asked at runtime later)
  - <service> inside <application> = tells android the service exists. exported=false = other apps cant start it. foregroundServiceType=location
  - onBind returns null = nothing connects to it directly, we just start/stop it

- 7.2 TrackingService does the work now
  - onStartCommand = runs when someone starts the service
  - startForeground = "im a foreground service, heres my notification". has to happen fast after starting or android crashes the app. type = location
  - notification channel "Hunting" = android 8+ groups notifs into channels, user can mute per channel. IMPORTANCE_LOW = no sound/popup, just sits there
  - own coroutine scope (no viewModelScope here, its not a screen). SupervisorJob + Main. scope.cancel() in onDestroy = stops gps
  - tracking job only started once (if tracking == null) cos onStartCommand can run again
  - collects locationUpdates(...).smoothed(4) like the viewmodel, works out distance + direction, updates the notif text eg "Hunting active – prey 120 m NE"
  - notify(same id) = replace the notif, not a new one. setOnlyAlertOnce = dont buzz each update. setOngoing = cant swipe it away
  - tapping the notif opens the app (PendingIntent = a "do this later" note android holds for us. FLAG_IMMUTABLE required on new android)
  - running StateFlow in companion object -> true while service is alive, app reads it in 7.4 for the button
  - START_NOT_STICKY = if android kills it, dont restart it by itself
  - small icon = androids built in location icon for now
  - nothing starts it yet -> cant see it till 7.4

- 7.3 stop button on the notif
  - addAction(0, "Stop", stopIntent()) = a button under the notif text. 0 = no icon
  - stopIntent = PendingIntent.getService -> when tapped, android starts the service again but w action ACTION_STOP
  - onStartCommand checks the action first: if its STOP -> stopForeground(REMOVE) takes the notif away, stopSelf() ends the service -> onDestroy -> gps off, running = false
  - ACTION_STOP is just a unique string, package name in front so it cant clash w anything
  - request code 1 for stop vs 0 for open app so android keeps them as 2 different PendingIntents

- 7.4 HuntButton.kt -> "Start hunting" / "Stop hunting" button under the direction
  - TrackingService.start(context) = ContextCompat.startForegroundService (has to be this not startService for a foreground one). stop = stopService -> onDestroy -> notif gone, gps off
  - put start/stop in the service companion so the button doesnt need to know how intents work
  - button watches TrackingService.running -> shows Stop while its running, Start when not. so it stays right even if you stop it from the notif
  - android 13+ (TIRAMISU = api 33): ask POST_NOTIFICATIONS first if not granted. whatever they answer we start anyway, tracking still works, they just wont see the notif if they said no
  - RequestPermission (single) vs RequestMultiplePermissions (what the location gate used)
  - LocalContext.current is fine here (only need a context, not an activity)

- 7.5 tested: start -> notif shows "Hunting active – prey ... m NW" w stop btn. minimised app + moved emulator location -> notif distance still updated. stop from notif + stop from app both work

step 7 done (level 2)

- extra fix (6.4) compass was jittery
  - HeadingSmoother in Compass.kt. each new reading only moves the heading 15% of the way (alpha 0.15) -> twitches get damped
  - cant just average the angles: 350 and 10 average to 180 (south!) but should be 0 (north). so it smooths the x,y point on a circle (cos, sin) instead, then atan2 back to an angle
  - smaller alpha = smoother but slower to turn
  - smoothedHeading(0.15) on the heading flow in the viewmodel, same idea as smoothed(4) for gps
  - HeadingSmootherTest: first = itself, only moves part way, 350 -> 10 stays near north
  - still jittered a bit when still -> added a dead zone: only update the dial when the heading has changed by 2 deg or more since what's shown. tiny wobbles get ignored completely
  - angleDifference(a, b) = shortest way round the circle, so 350 vs 10 = 20 not 340
  - smoothedHeading(alpha = 0.15, deadZoneDeg = 2f). named arguments make the call readable

step 8 submit
- 8.1 README.md in the repo root: what it is, apk download (releases page), features, how it works, file list, build/run, tests, tech, ai note
- screenshots section is empty -> add my own later
- apk = the installable app file (like a .exe for android). debug apk is fine for submitting, no signing key needed

next -> 8.2 build the apk + github release

## stuff to remember
- package com.nob.catchup
- testing on the "Medium Phone" emulator rn, use real phone later for walking gps tests
- files i actually touch: MainActivity.kt, AndroidManifest.xml, app/build.gradle.kts, libs.versions.toml + whatever new files
- ui/theme, res/, gradle wrapper stuff = generated, dont need to touch
- adding a lib = line in libs.versions.toml, then implementation(libs.x.y.z) in app build.gradle (dashes -> dots), then sync now
- android view in project panel hides files like this one, switch to "Project" view

coroutines
- main thread draws ui, block it ~5s = app not responding
- suspend fn can pause w/o blocking. delay() not Thread.sleep()
- launch = do job no result, async/await = get result later
- scope dies -> its coroutines get cancelled (viewModelScope etc)
- Flow = many values over time (gps), StateFlow = always has latest value
- callbackFlow wraps callback apis into a flow

compose
- ui = f(state), state changes -> redraw (recomposition)
- remember = keep value across redraws, rememberSaveable = also survives rotation
- Column/Row/Box, Modifier order matters
- canvas (0,0) top left, y goes DOWN

android
- activity gets rebuilt on rotation, viewmodel doesnt -> keep state in viewmodel
- location is a dangerous perm -> manifest AND ask at runtime
- FINE = few m, COARSE = 1-3km. need both in manifest or android 12+ wont give the precise/approx choice
- gate states: NotAsked, Precise, Approximate, Denied, Blocked
- shouldShowRequestPermissionRationale -> false after 2 denies = blocked, send to settings
- LifecycleResumeEffect rechecks perm when coming back from settings

## issues
- LocalContext.current as Activity gave a warning (can crash if context isnt an activity). used requireNotNull(LocalActivity.current) instead
- .idea/ showing in git status -> added /.idea/ to .gitignore
- git init asked hash algo -> sha1 (github)

## app icon
- designed options on a claude design canvas, picked F2 (crosshair w compass ticks, 3 small ticks between each big one, red dot, CATCH UP under it)
- adaptive icon (android 8+): background layer = plain dark #111418, foreground layer = the design. phones crop it to their own shape (circle, squircle..) so the design is shrunk to fit inside the middle 72 of 108
- res/drawable/ic_launcher_background.xml + ic_launcher_foreground.xml replaced (were the green android robot). monochrome (themed icons on android 13+) reuses the foreground
- vector drawables cant do text -> CATCH UP is the letter shapes as paths (Space Grotesk Bold)
- notification icon ic_stat_hunt.xml = just the ring + 4 big lines + dot, white only. android draws notif icons as a white silhouette, tiny ticks + text would be mush at 24dp
- TrackingService setSmallIcon now uses R.drawable.ic_stat_hunt instead of androids location icon
- old mipmap-*/ic_launcher.webp files are unused now (minSdk 26 always uses the adaptive one)

## app theme
- always dark, matches the icon. no more wallpaper colours (dynamic colour) and no light mode
- Color.kt: Night #111418 (bg), NightRaised (slightly lighter bg), Chalk #F2F2F2 (text), ChalkQuiet (grey text), Edge (outlines), TargetRed #E53935 (accent)
- Theme.kt: one darkColorScheme, CatchUpTheme doesnt take darkTheme/dynamicColor anymore
- primary = red -> Start hunting button is red, Stop is outlined red
- radar rings/lines were using primary -> switched to onSurface (off-white) so the rings dont turn red and clash w the hot zone
- themes.xml: parent Theme.Material.NoActionBar (not Light) + windowBackground night -> no white flash while the app opens
- MainActivity: enableEdgeToEdge w SystemBarStyle.dark -> status bar icons stay light on the dark background
- zone colours (red/orange/blue) unchanged
