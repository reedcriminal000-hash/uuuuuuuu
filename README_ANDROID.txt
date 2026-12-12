HYPE PLAY - ANDROID (APK) PROJECT
=================================
Same Supabase database, same features, same violet/black look as the PC app.
Admin and players use ONE app: the owner account sees the Admin menu automatically.

1) OPEN
   Android Studio (Koala or newer) > Open > select this folder (HypePlay-Android). Wait for Gradle sync.

2) DATABASE
   app/src/main/assets/config.json  ->  put the SAME supabase_url and supabase_key as the PC app.
   (The app reads only this file; there is no in-app database screen.)
   Run database/015_pair_requests_delete.sql from the PC project once (for the PIN Requests Remove button).

3) BUILD APK
   Build > Build Bundle(s) / APK(s) > Build APK(s)
   File: app/build/outputs/apk/debug/app-debug.apk   (send it to the phone and install)

WHAT IS INSIDE (same as the exe)
  Player : Store, Game page, My Sessions (play / pause / resume / stop, live timer, 15 s heartbeat),
           Membership, Game Pass (UPI pay + UTR + screenshot, cancel), Speed Test, Stats, Settings
  Admin  : Dashboard (+ force stop), Games (add / edit / hide / delete / image upload),
           Payments & Requests (approve / reject / screenshot), PIN Requests (approve, copy, Remove,
           Clear finished, auto-clean after 5 min), Users (disable / enable), Server Settings

STREAMING (important - different from the exe)
  The exe bundles Moonlight.exe. On Android the stream is done by the free Moonlight app
  (play.google.com: Moonlight Game Streaming). Hype Play does everything else and then opens Moonlight.
  - First PLAY: pairing dialog. Open Moonlight, add the server, Moonlight shows a 4-digit PIN,
    type it in Hype Play. The owner's server approves it by itself (Hype Play open on the server PC,
    same as before).  "I am already paired" skips it.
  - While you play, Hype Play keeps the time heartbeat running (notification "session running").
    Come back and press Pause or Stop when you finish - time counts until you do.
    The notification also has a Pause button.
  - Moonlight's own Settings decide resolution / FPS; the app shows what your pass allows.
