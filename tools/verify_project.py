# How to run: python3 tools/verify_project.py
from pathlib import Path
import xml.etree.ElementTree as ET
import sys

ROOT = Path(__file__).resolve().parent.parent

REQUIRED_FILES = [
    "README.md",
    "progress.md",
    ".gitignore",
    ".github/workflows/build.yml",
    "settings.gradle.kts",
    "build.gradle.kts",
    "gradle.properties",
    "app/build.gradle.kts",
    "app/proguard-rules.pro",
    "app/src/main/AndroidManifest.xml",
    "app/src/main/java/com/dinesh/claudecooldown/MainActivity.kt",
    "app/src/main/java/com/dinesh/claudecooldown/AccountModel.kt",
    "app/src/main/java/com/dinesh/claudecooldown/AccountStorage.kt",
    "app/src/main/java/com/dinesh/claudecooldown/CooldownScheduler.kt",
    "app/src/main/java/com/dinesh/claudecooldown/NotificationHelper.kt",
    "app/src/main/java/com/dinesh/claudecooldown/ResetAlarmReceiver.kt",
    "app/src/main/java/com/dinesh/claudecooldown/BootReceiver.kt",
    "app/src/test/java/com/dinesh/claudecooldown/CooldownLogicTest.kt",
]

missing = [f for f in REQUIRED_FILES if not (ROOT / f).is_file()]
if missing:
    print("MISSING FILES:", missing)
    sys.exit(1)

xml_files = list((ROOT / "app/src/main").rglob("*.xml"))
for xf in xml_files:
    try:
        ET.parse(xf)
    except ET.ParseError as exc:
        print(f"XML PARSE ERROR in {xf}: {exc}")
        sys.exit(1)

main_kt = (ROOT / "app/src/main/java/com/dinesh/claudecooldown/MainActivity.kt").read_text(encoding="utf-8")
if "TextOverflow.Ellipsis" in main_kt or "singleLine = true" in main_kt:
    print("DESIGN RULE VIOLATION: account name must never truncate or ellipsize")
    sys.exit(1)

if "maxLines = Int.MAX_VALUE" not in main_kt:
    print("DESIGN RULE VIOLATION: expected maxLines = Int.MAX_VALUE in MainActivity.kt")
    sys.exit(1)

print(f"OK: {len(REQUIRED_FILES)} required files present, {len(xml_files)} XML files valid, design rules passed.")
