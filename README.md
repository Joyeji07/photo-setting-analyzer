# Photo Settings Analyzer

A Java command-line tool that reads the camera settings saved in a folder of photos (JPEG, iPhone HEIC, or Sony RAW), flags shots that are likely blurry, and explains which settings to change.

## The Problem

Many beginners buy a mirrorless camera and then stop using it because manual settings like aperture, shutter speed, and ISO are confusing, and it's hard to tell why a photo came out blurry. Every photo already stores the settings it was taken with in its EXIF data, but there's no easy way for a beginner to learn from it.

This tool turns that hidden data into feedback: it shows which settings you actually use most, flags photos where the shutter speed was too slow to hold the camera steady, and suggests settings that would have kept the shot sharp at the same brightness.

## How It Works

![System Diagram](System_Diagram.png)

1. **Command line (picocli)** reads the folder path you pass in.
2. **PhotoScanner** finds every `.jpg`, `.jpeg`, `.heic`, and `.arw` file in that folder (any letter case, hidden files skipped).
3. **ExifReader** uses metadata-extractor to read each photo's aperture, shutter speed, ISO, and focal length into a **PhotoSettings** record. Missing values become `null`, and files that aren't real images are reported and skipped instead of crashing the program.
4. **SettingsSummary** counts the most-used value of each setting.
5. **BlurChecker** applies the reciprocal rule: handheld, the shutter should be at least `1 / focal length` (using the 35mm-equivalent focal length, so phones and crop-sensor cameras are judged fairly).
6. **TipGenerator** explains why each flagged photo is probably blurry and how to fix it.
7. **SettingsRecommender** works out a faster shutter speed and raises ISO (then opens the aperture if needed) to keep the same brightness, or recommends a tripod when there isn't enough light.
8. **ReportPrinter** prints everything as one terminal report.
9. **CsvExporter** (optional, `--csv`) saves one row per photo, with the recommendations, for sorting or charting in a spreadsheet.

## Tech Stack

| Part | Tool |
|---|---|
| Language | Java 17 |
| Reading EXIF data | [metadata-extractor](https://github.com/drewnoakes/metadata-extractor) 2.19 |
| Command-line options | [picocli](https://picocli.info/) 4.7 |
| Tests | JUnit 5 |
| Build | Maven (via the included Maven Wrapper) |
| Data storage | None. Data comes from the EXIF metadata inside your photos; results print to the terminal and can optionally be saved as CSV |

## Setup

You only need **Java 17 or newer** (`java -version` to check). The Maven Wrapper (`mvnw`) downloads Maven for you the first time.

```bash
git clone https://github.com/Joyeji07/photo-setting-analyzer.git
cd photo-setting-analyzer
./mvnw package                 # Windows: mvnw.cmd package
java -jar target/photo-settings-analyzer.jar sample-photos
```

`./mvnw package` compiles the code, runs all unit tests, and builds one runnable jar at `target/photo-settings-analyzer.jar` with the libraries bundled in. If you already have Maven installed, `mvn package` works too.

To run only the tests:

```bash
./mvnw test
```

## Usage

```bash
java -jar target/photo-settings-analyzer.jar <folder-of-photos>
java -jar target/photo-settings-analyzer.jar <folder-of-photos> --csv report.csv
java -jar target/photo-settings-analyzer.jar --help
```

Point it at any folder of photos straight from your camera or phone (JPEG, iPhone HEIC, or Sony ARW raw files), for example `~/Pictures/trip`. Photos that were edited, screenshotted, or sent through messaging apps often have their settings stripped, so those show up under "Skipped".

### Example

The `sample-photos` folder has seven small test images with camera settings covering each case (sharp, too slow, phone, telephoto, very dark), plus a photo with no EXIF, a fake `.jpg`, and a text file the scanner ignores.

Input:

```bash
java -jar target/photo-settings-analyzer.jar sample-photos
```

Output:

```
Photo Settings Analyzer
Folder: sample-photos
Found 9 photos: 7 with camera settings, 2 skipped

Most-used settings
  Aperture       f/8       (2 photos)
  Shutter speed  1/500s    (2 photos)
  ISO            ISO 100   (3 photos)
  Focal length   24mm      (2 photos)

Settings per photo
  beach_sunset.jpg         f/8     1/500s   ISO 100   24mm
  cafe_low_light.jpg       f/4     1/15s    ISO 800   50mm
  city_daytime.jpg         f/8     1/500s   ISO 100   24mm
  iphone_dinner.jpg        f/1.8   1/30s    ISO 640   5.1mm
  night_street.jpg         f/2.8   1/8s     ISO 6400  35mm
  portrait_park.jpg        f/1.8   1/250s   ISO 100   50mm
  zoo_telephoto.jpg        f/5.6   1/125s   ISO 400   200mm

Possible blur (3 of 7 photos checked)
  cafe_low_light.jpg - 1/15s at 75mm (35mm equiv.)
    Why: 1/15s is 2.3 stops slower than 1/75s, the slowest safe handheld speed at 75mm, so hand shake probably blurred it.
    Fix: Use 1/75s or faster, or brace your elbows against your body or a wall.
    Try: 1/80s, f/4, ISO 4000 (same brightness, fast enough to avoid shake)
  night_street.jpg - 1/8s at 52mm (35mm equiv.)
    Why: 1/8s is 2.7 stops slower than 1/52s, the slowest safe handheld speed at 52mm, so hand shake probably blurred it.
    Fix: Use 1/52s or faster, or brace your elbows against your body or a wall.
    Try: keep these settings but use a tripod. There isn't enough light for a sharp handheld shot.
  zoo_telephoto.jpg - 1/125s at 300mm (35mm equiv.)
    Why: 1/125s is 1.3 stops slower than 1/300s, the slowest safe handheld speed at 300mm, so hand shake probably blurred it.
    Fix: Use 1/300s or faster. Long lenses magnify every small movement, so turn on image stabilization if your lens or camera has it.
    Try: 1/320s, f/5.6, ISO 1000 (same brightness, fast enough to avoid shake)

Skipped
  broken.jpg: could not read the file (File format could not be determined)
  screenshot_no_exif.jpg: no camera settings found (EXIF missing)
```

Saving a CSV as well:

```bash
java -jar target/photo-settings-analyzer.jar sample-photos --csv report.csv
```

prints the same report, then `Saved 7 photo(s) to report.csv`. The first rows of `report.csv`:

```
file,aperture,shutter_seconds,shutter,iso,focal_length_mm,focal_length_35mm,likely_blurry,recommended_shutter,recommended_aperture,recommended_iso,needs_tripod
beach_sunset.jpg,8.0,0.002,1/500s,100,24.0,36.0,false,,,,
cafe_low_light.jpg,4.0,0.06666666666666667,1/15s,800,50.0,75.0,true,1/80s,f/4,4000,false
```

Error cases print a clear message instead of a stack trace:

```
$ java -jar target/photo-settings-analyzer.jar no-such-folder
Error: folder not found: no-such-folder
```

## Limitations

- The blur check only looks at settings, not pixels, so it can't detect a moving subject or know if you used a tripod.
- Only the photos directly inside the folder are scanned, not subfolders.
- The ISO 6400 cap and f/1.8 "widest common aperture" in the recommender are judgment calls for beginner gear, explained in `SettingsRecommender.java`.

## Roadmap

**MVP (Do)**
- [x] Read aperture, shutter speed, ISO, and focal length from every JPEG in a folder
- [x] Handle photos with missing EXIF and files that aren't images without crashing
- [x] Print a summary of the most-used settings
- [x] Flag photos likely to be blurry (shutter slower than 1 / focal length)
- [x] Explain each flagged photo's problem with a short tip
- [x] Recommend settings that would keep the shot sharp at the same brightness

**Later (Schedule)**
- [x] Export every photo's settings to a CSV file (`--csv`)
- [x] Support iPhone HEIC photos and Sony RAW (.ARW) files
- [ ] Compare settings of photos marked "good" vs. "bad"
- [ ] Filter results by date or time of day
- [ ] Warn when ISO is much higher than needed for the shutter speed
- [ ] Warn about likely underexposed (dark) photos
- [ ] HTML report with charts

## Demo

Video walkthrough: [https://youtu.be/AvuJ4Ey7QII](https://youtu.be/AvuJ4Ey7QII)

## Repository Structure

```
photo-setting-analyzer/
├── src/main/java/photoanalyzer/   Java source code
├── src/test/java/photoanalyzer/   JUnit 5 tests
├── sample-photos/                 Test images with known camera settings
├── pom.xml                        Maven build file (dependencies, runnable jar)
├── mvnw, mvnw.cmd, .mvn/          Maven Wrapper
├── Eisenhower_Matrix.pdf / .md    Feature prioritization (MVP vs. later)
├── System_Diagram.png / .drawio   How the program's parts connect
└── README.md
```

## Author

Kyujin Jeon, Purdue University
