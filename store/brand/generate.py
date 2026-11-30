"""Generate the native Android and Play Store logos from one SVG source.

Requires Python 3 and ImageMagick (`magick` on PATH).
Run from any directory: python3 store/brand/generate.py
"""

from pathlib import Path
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET


ANDROID = "http://schemas.android.com/apk/res/android"
ET.register_namespace("android", ANDROID)
BRAND = Path(__file__).resolve().parent
PROJECT = BRAND.parents[1]
SOURCE = BRAND / "findit-mark.svg"
RES = PROJECT / "app/src/main/res/drawable"


def vector(paths, *, adaptive=False):
    size = 108 if adaptive else 64
    root = ET.Element("vector", {
        f"{{{ANDROID}}}width": f"{size}dp",
        f"{{{ANDROID}}}height": f"{size}dp",
        f"{{{ANDROID}}}viewportWidth": str(size),
        f"{{{ANDROID}}}viewportHeight": str(size),
    })
    parent = root
    if adaptive:
        # The mark stays inside the 66dp adaptive icon safe zone.
        offset = (size - 64) / 2
        parent = ET.SubElement(root, "group", {
            f"{{{ANDROID}}}translateX": str(offset),
            f"{{{ANDROID}}}translateY": str(offset),
        })
    for color, data, fill_type in paths:
        ET.SubElement(parent, "path", {
            f"{{{ANDROID}}}fillColor": color,
            f"{{{ANDROID}}}pathData": data,
            f"{{{ANDROID}}}fillType": fill_type,
        })
    ET.indent(root, space="    ")
    return ET.tostring(root, encoding="unicode") + "\n"


def main():
    magick = shutil.which("magick")
    if not magick:
        raise SystemExit("Install ImageMagick to regenerate the Play Store PNG.")
    source = ET.parse(SOURCE).getroot()
    paths = list(source.findall("{http://www.w3.org/2000/svg}path"))
    colored = [(p.attrib["fill"], p.attrib["d"], "nonZero") for p in paths]
    # Subtract the campus silhouette from the pin for Android themed icons.
    cutout = " ".join(p.attrib["d"] for p in paths
                      if p.attrib["data-role"] in {"pin", "campus"})
    generated = {
        "findit_mark.xml": vector(colored),
        "ic_launcher_foreground.xml": vector(colored, adaptive=True),
        "ic_launcher_monochrome.xml": vector(
            [("#000000", cutout, "evenOdd")], adaptive=True),
    }
    for name, content in generated.items():
        (RES / name).write_text(content, encoding="utf-8")
    with tempfile.TemporaryDirectory(prefix="findit-logo-") as temporary:
        mark = Path(temporary) / "mark.png"
        subprocess.run([magick, "-background", "none", "-density", "768",
                        str(SOURCE), "-resize", "384x384", str(mark)], check=True)
        subprocess.run([magick, "-size", "512x512",
                        f"xc:{source.attrib['data-background']}", str(mark),
                        "-gravity", "center", "-compose", "over", "-composite",
                        "-strip", "PNG24:" + str(BRAND.parent / "findit-icon-512.png")],
                       check=True)
    print("Generated Android vectors and store/findit-icon-512.png")


if __name__ == "__main__":
    main()
