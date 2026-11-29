# Dynamic Island UI

v0.10.0 adds a local optical glass renderer: edge refraction, RGB dispersion, rim light, reflection and touch ripple via Android RuntimeShader (Android 13+), with blur fallback on Android 12+. Elastic selector and toggle use a damped spring response. Full-page photo/video themes, 600-second limit, and native Settings navigation retained. Actual Dynamic Island module untouched.

Optical design inspired by GlassLayer 1.4.0 by DrDisagree and AndroidLiquidGlass by Kyant (https://github.com/Kyant0/AndroidLiquidGlass). Original Java/AGSL implementation; no GlassLayer source, global screen-capture or SystemUI hooks included. Device testing required. Test APK signing may require uninstalling the old UI APK.
