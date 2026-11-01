# Photo Settings Analyzer

A Java command-line tool that reads the camera settings stored in a folder of photos and helps beginner photographers learn from their own shots.

## Project Goal

Many beginners buy a mirrorless camera but stop using it because manual settings like aperture, shutter speed, and ISO are confusing, and it's hard to tell why a photo came out blurry. Every photo stores its settings in EXIF data, but there's no easy way for a beginner to learn from it.

This tool scans a folder of photos, reads each photo's EXIF settings, shows which settings are used most, and flags photos that were likely blurry, with a short tip explaining which setting probably caused the problem.

## MVP Scope

Version 1.0 will:

- Read EXIF settings (aperture, shutter speed, ISO, focal length) from every JPEG in a folder
- Print a summary of the most-used settings
- Flag photos likely to be blurry (shutter speed slower than 1 / focal length)
- Give a short tip explaining each flagged photo's problem

## Future Plans

Planned for V2.0 and later:

- Support iPhone HEIC photos and Sony RAW (.ARW) files
- Compare settings of photos marked "good" vs. "bad"
- Filter results by date or time of day
- Warn about likely underexposed (dark) photos
- Export the summary as a CSV or HTML report, with charts

## Tech Stack

| Part | Tool |
|---|---|
| Language | Java |
| Reading EXIF data | [metadata-extractor](https://github.com/drewnoakes/metadata-extractor) |
| Command-line options | [picocli](https://picocli.info/) |
| Charts (V2) | [XChart](https://knowm.org/open-source/xchart/) |
| Version control | Git and GitHub |

## Usage (planned)

```
java -jar photo-settings-analyzer.jar <path-to-photo-folder>
```

Example output will include the most-used aperture, shutter speed, ISO, and focal length, followed by a list of flagged photos with a tip for each.

## Repository Structure

```
photo-settings-analyzer/
├── src/                     Java source code
├── tests/                   Unit tests
├── docs/                    Extra design notes
├── Eisenhower_Matrix.pdf    Feature prioritization (MVP vs. later)
├── System_Diagram.png       How the program's parts connect
├── System_Diagram.drawio    Editable source for the system diagram
└── README.md
```

## Planning Documents

### Eisenhower Matrix

See [Eisenhower_Matrix.pdf](Eisenhower_Matrix.pdf).

### System Diagram

![System Diagram](System_Diagram.png)

## Author

Kyujin Jeon, Purdue University
