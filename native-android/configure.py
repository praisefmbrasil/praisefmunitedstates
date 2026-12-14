#!/usr/bin/env python3
"""Install the native radio integration into a fresh Capacitor Android project."""
from pathlib import Path
import shutil
import re
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parent.parent
app = root / "android/app"
package = app / "src/main/java/com/praisefmradio/app"
package.mkdir(parents=True, exist_ok=True)
for name in ("MainActivity.java", "RadioService.java", "RadioPlugin.java", "TrackHistory.java"):
    shutil.copyfile(root / "native-android" / name, package / name)
manifest = app / "src/main/AndroidManifest.xml"
NS = "http://schemas.android.com/apk/res/android"
ET.register_namespace("android", NS)
def attr(key):
    return "{"+NS+"}"+key
tree = ET.parse(manifest)
doc = tree.getroot()
for perm in ("INTERNET", "ACCESS_NETWORK_STATE", "WAKE_LOCK", "FOREGROUND_SERVICE", "FOREGROUND_SERVICE_MEDIA_PLAYBACK"):
    name = "android.permission." + perm
    if not any(p.get(attr("name")) == name for p in doc.findall("uses-permission")):
        ET.SubElement(doc, "uses-permission", {attr("name"): name})
application = doc.find("application")
assert application is not None
service = next((s for s in application.findall("service") if s.get(attr("name")) == ".RadioService"), None)
if service is None:
    service = ET.SubElement(application, "service", {
        attr("name"): ".RadioService", attr("exported"): "false",
        attr("foregroundServiceType"): "mediaPlayback",
    })
    action = ET.SubElement(service, "intent-filter")
    ET.SubElement(action, "action", {attr("name"): "androidx.media3.session.MediaSessionService"})
for candidate in ("public/pwa-512x512.png", "public/icon-512.png", "public/pwa-192x192.png"):
    icon = root / candidate
    if icon.is_file():
        drawable = app / "src/main/res/drawable"
        drawable.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(icon, drawable / "praise_radio_icon.png")
        application.set(attr("icon"), "@drawable/praise_radio_icon")
        application.set(attr("roundIcon"), "@drawable/praise_radio_icon")
        break
# Android system splash and the activity behind the WebView must both be black.
styles = app / "src/main/res/values/styles.xml"
style_tree = ET.parse(styles)
style_root = style_tree.getroot()
def set_item(style, name, value):
    items = [i for i in style.findall("item") if i.get("name") == name]
    item = items[0] if items else ET.SubElement(style, "item", {"name": name})
    item.text = value
    for duplicate in items[1:]:
        style.remove(duplicate)

launch = style_root.find("style[@name='AppTheme.NoActionBarLaunch']")
normal = style_root.find("style[@name='AppTheme.NoActionBar']")
assert launch is not None and normal is not None, "Capacitor splash themes missing"
launch.set("parent", "Theme.SplashScreen")
for item in list(launch.findall("item")):
    if item.get("name") in ("android:background", "android:windowBackground"):
        launch.remove(item)
set_item(launch, "windowSplashScreenBackground", "#000000")
set_item(launch, "windowSplashScreenAnimatedIcon", "@drawable/praise_radio_icon")
set_item(launch, "postSplashScreenTheme", "@style/AppTheme.NoActionBar")
set_item(normal, "android:windowBackground", "#000000")
set_item(normal, "android:colorBackground", "#000000")
ET.indent(style_tree, space="    ")
style_tree.write(styles, encoding="utf-8", xml_declaration=True)

# Only patch the bundled native HTML; never change the production web page.
# React replaces this initial root content on its first render, no artificial delay.
html = root / "dist/index.html"
page = html.read_text(encoding="utf-8")
page = page.replace("</head>", "<style>html,body{background:#000}</style></head>", 1)
marker = '<div id="root">'
assert marker in page, "Web root missing"
page = page.replace(marker, marker + '<div aria-hidden="true" style="position:fixed;inset:0;background:#000;display:grid;place-items:center;z-index:2147483647"><img src="/icon-512.png" alt="" style="width:min(60vw,260px);height:auto"></div>', 1)
html.write_text(page, encoding="utf-8")

ET.indent(tree, space="    ")
tree.write(manifest, encoding="utf-8", xml_declaration=True)
gradle = app / "build.gradle"
content = gradle.read_text()
content, n = re.subn(r'(?m)^(\s*versionCode\s+)\d+', r'\g<1>3', content, count=1)
assert n == 1, "versionCode missing"
content, n = re.subn(r'(?m)^(\s*versionName\s+)["\'][^"\']+["\']', r'\g<1>"1.0.1"', content, count=1)
assert n == 1, "versionName missing"
if "androidx.media3:media3-exoplayer:" not in content:
    content += """
dependencies {
    implementation 'androidx.media3:media3-exoplayer:1.6.1'
    implementation 'androidx.media3:media3-session:1.6.1'
}
"""
gradle.write_text(content)
print("Native radio source, permissions, icon and Media3 dependencies configured.")
