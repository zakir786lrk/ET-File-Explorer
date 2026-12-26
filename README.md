# ET File Explorer

**Everything File Explorer** — a lightweight, fast, ad-free, open-source Android file manager built with **Kotlin + Jetpack Compose + Material 3**, featuring **Dark & true AMOLED black** themes and classic **ES File Explorer** navigation ergonomics.

## Design Goals
- **Tiny & Fast:** Zero ads, zero telemetry, zero heavy image/media/office/cloud SDKs. Custom lightweight thumbnail LRU cache and atomic verified file transfers (prevents 0-byte corruption).
- **Classic ES Ergonomics in Modern Material 3:** Home dashboard with storage usage cards & 4×2 category grid, multi-tab browsing, slide-out drawer, breadcrumb path bar, and contextual sticky bottom shortcut bar.
- **AMOLED-First Theming:** Follow system, Light, Dark, and True AMOLED Black (`#000000`) with Material You dynamic color or curated accent presets (Classic ES Blue default).

## Feature Status (v0.1.0)

### Included in v0.1.0
- **Home & Navigation:** Home dashboard (`A1`), multi-tab browsing (`A2`), slide-out drawer (`A4`), clickable breadcrumb path bar (`A5`), contextual sticky bottom shortcut bar (`A6`), List/Detailed/Grid views (`A7`), sorting & folders-first with per-folder memory (`A8`)
- **File Operations:** Multi-select CRUD (`B1`), batch rename with live preview (`B2`), verified atomic copy/move (`.etpart` temp + size verification) (`B3`), Recycle Bin / Trash with restore (`B5`), properties + MD5/SHA-256 hash verification (`B6`), bookmarks (`B7`), symlink display (`B9`)
- **Search & Organization:** Fast local search (`C1`), advanced filters — category, >10 MB, last 7 days, regex, hidden (`C2`), search inside text files (`C3`), hidden files & `.nomedia` toggle (`C4`), Recent files (`C5`)
- **Viewers & Editors:** External Intent opener (`D1`), lightweight pinch-zoom image gallery viewer (`D2`), lightweight text/code editor with line numbers (`D3`) + Markdown preview (`D5`)
- **Archives:** ZIP browse inside, Zip Slip-safe extract, create ZIP (`E1`)
- **Storage Analysis & App Manager:** Disk Analyzer (`F1`), Large Files finder (`F2`), Temp & Empty Folder cleaner (`F3`), Installed Apps manager (`G1`), APK backup/export (`G2`), App Info & uninstall (`G3`)
- **Storage Access & Polish:** All Files Access (`H1`), Open in Termux (`K7`), Share target (`K4` entry), Settings JSON export (`K8`), zero ads/telemetry (`L1`), Dynamic Color + Accent Picker (`L2`), Light/Dark/AMOLED (`L3`), edge-to-edge + predictive back (`L4`), custom folder icon colors (`L5`)

### Next Iterations (Planned)
- **Phase 2:** Built-in FTP Server with QR code (`I1`), built-in HTTP File Server with QR code (`I2`), Dual-Pane landscape mode (`A3`), foreground transfer service with pause/notifications & conflict prompt dialog (`B3`/`B4`), undo (`B8`), 7z/TAR/GZ/BZ2/XZ (`E2`), RAR extraction (`E3`), split APK/XAPK installer (`E4`/`G4`), Shizuku `/Android/data` (`H3`), Root `libsu` (`H4`), Duplicate Finder (`F4`), Storage Growth Diff (`F5`), App Lock (`K1`), Gestures (`K2`), Local Folder Sync (`K6`), Settings JSON import UI (`K8`)

### Intentionally Excluded (to stay light & fast)
- Cloud SDKs (Google Drive, Dropbox, OneDrive, MEGA, etc.), SMB/SFTP/WebDAV clients, nearby send, built-in audio/video players, built-in PDF/Office/EPUB engines, file encryption vault, userspace NTFS/exFAT drivers, color labels, syntax highlighting, Quick Settings tiles, and home-screen widgets.

## Build
Open in Android Studio (JDK 25 / AGP 9.4.0 / compileSdk 37 / minSdk 26) or trigger the **Android CI** workflow on GitHub Actions to download the compiled Debug APK artifact.

## License
GNU General Public License v3.0 (GPL-3.0)
