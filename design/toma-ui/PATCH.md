# Tom Client — Home + Active Call UI (patch)

Drop-in files (UI only, no logic changes):

| File | Goes to |
|---|---|
| HomeScreen.kt | app/src/main/java/com/example/ui/screens/HomeScreen.kt (replace) |
| ActiveCallScreen.kt | app/src/main/java/com/example/ui/screens/ActiveCallScreen.kt (replace) |
| TomaDesignTokens.kt | app/src/main/java/com/example/ui/theme/TomaDesignTokens.kt (new file) |

## One required addition
app/src/main/res/values/strings.xml:
    <string name="home_title">تومة</string>

## Two optional text fixes (design wording, display strings only)
TomaViewModel.kt lines 69, 138, 140: "جاهز يستقبل مكالمات" -> "جاهزة تستقبل مكالمات"
(the design says جاهزة, feminine, because it describes تومة)

## Design tokens
#FFFFFF page, #FA6400 orange, #16181C ink, #6B7280 tagline, #9AA0A6 nav off,
#B9BDC2 timer, #2F3336 action labels, #FE3525 hang-up red.

## Reference measurements used (390 x 844 dp)
Home: title 52sp/900 at 7dp top; tagline 18.7sp/500 at 74.8dp; hero square 1.5596 x width,
top 96.6dp, cover; CTA 227.8 x 57.2dp centred, 2.5dp above the nav, radius 28.6, label 24.2sp/800
with the white phone badge to the right; nav 83.5dp, no divider, icon 23.9, label 13.35/600.
Call: status 21.7sp/700 orange; timer 17.5sp/600 #B9BDC2; hero 1.0245 x width, top 70.4dp, contain;
22-bar waveform 82.3 x 41.7dp; three 60.8dp circles at 1/6-1/2-5/6 (سماعة right, كتم centre, إنهاء left),
labels 14.6sp/600.

## Known deviations (need the owner's call)
1. Bottom nav: the design has 3 items (الرئيسية / السجل / الإعدادات), the app has 5
   (+ المهام / الرسايل). All five are kept, styled per the design, so no screen becomes unreachable.
2. The two secondary actions on Home (جرّب مكالمة واردة / اتصل بتومة مباشر) have no place in the
   design. They are kept, real and tagged, placed below the fold in the same scroll container.
3. Title typeface: the reference uses a display face we do not bundle. With Cairo, 52sp matches the
   reference's ink height; the word comes out ~9% wider.
4. The waveform is static (the owner's note: "موجة ثابتة مرسومة، مش لازم تتحرك").
5. Colors come from the reference images (#FA6400 orange, sampled 254,106,0), not from the old
   cream/brown palette. Other screens still use the old palette until they are redesigned.
