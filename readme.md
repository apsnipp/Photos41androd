

### ##Photos41android

Team 41
**Date:** December 8, 2025
## Team Info
Team 41
- Ansh Patel (aap328)
- Maan Patel (mp1889)

##  Project Description

Photos41Android is a photo album application originally built in JavaFX, now fully ported to Android. It allows users to manage albums and photos with tagging, searching, and viewing capabilities. Built entirely in Java (no Kotlin) using Android Studio and supports Android API 34+.

---

##  Features Implemented

### 🎯 Core Features
- **Home Screen** (15 pts):
    - Loads albums and photos from the previous session.
    - Lists all albums in CardView format.

- **Album Management** (25 pts):
    - Create, Rename, and Delete albums using buttons and dialogs.
    - Album names are shown with elevated cards.

- **Photo Management** (25 pts):
    - Add and Remove photos from albums.
    - View photo in fullscreen and navigate slideshow with Previous/Next.
    - Photo thumbnails shown in grid layout.

- **Tagging** (15 pts):
    - Only `person` and `location` types allowed.
    - Add or remove tags using dialogs.

- **Move Photos Between Albums** (10 pts)

- **Search Functionality** (30 pts):
    - Search by tag-value pairs across all albums.
    - Supports:
        - Case-insensitive search.
        - `AND` / `OR` match types.
        - Auto-completion for tag values.

---

##  GenAI Usage

We used ChatGPT to:
- Generate XML layouts from screenshots and text descriptions.
- Convert existing JavaFX logic into Android Activity classes.
- Optimize RecyclerView Adapter setup and CardView UI.
- Handle serialization and data persistence (albums.ser).
- Implement UI for dialogs and autocomplete fields.

All code was reviewed and modified to meet project-specific requirements and UI constraints.

---

##  Compatibility

- **API Level:** Minimum 34, Target 34
- **Tested On:** Pixel 6 emulator (1080x2400, 420 dpi)

---

##  Tools

- **IDE:** Android Studio Hedgehog
- **Languages:** Java, XML
- **Libraries:** AndroidX, Material Components

---

##  Notes

- No user-defined tag types or photo captioning (filename is used).
- Photo file persistence handled using Android Storage Access Framework.
- Javadoc not required as per assignment.

---
