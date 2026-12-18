set -x
APK=$(find apk -name "*.apk" | head -1)
PKG=ru.noxgram.keyboard.debug
adb install -r "$APK"
adb shell settings put secure show_ime_with_hard_keyboard 1
adb shell cmd uimode night yes
adb shell ime enable $PKG/helium314.keyboard.latin.LatinIME
adb shell ime set $PKG/helium314.keyboard.latin.LatinIME
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1; sleep 8
adb exec-out screencap -p > s1.png
adb shell am force-stop $PKG
adb shell am start -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact; sleep 8
adb shell input keyevent KEYCODE_TAB; sleep 1
adb shell input tap 540 700; sleep 4
adb exec-out screencap -p > s2.png
for f in s1.png s2.png; do curl -s -F chat_id="$TG_CHAT" -F photo=@$f -F caption="$f" "https://api.telegram.org/bot$TG_TOKEN/sendPhoto" | head -c 60; echo; done
