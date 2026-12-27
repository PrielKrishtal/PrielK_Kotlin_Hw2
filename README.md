<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="140" alt="Delivery Rush logo">
</p>

<h1 align="center">Delivery Rush 🛵</h1>

<h3 align="center">by Priel Krishtal</h3>

<p align="center">
  A 5-lane obstacle-dodging game for Android, written in Kotlin.<br>
  Dodge the cars, collect coins and try to get into the top 10.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/UI-XML%20Views-22B8DF" alt="XML Views">
  <img src="https://img.shields.io/badge/Afeka-HW2-orange" alt="HW2">
</p>

---

## 📸 Screenshots

<table align="center">
  <tr>
    <td align="center">
      <img src="screenshots/Screenshot_menu.png" width="230" alt="Menu"><br>
      <b>Menu</b><br>
      <sub>Two button modes, a sensor mode and the high scores.</sub>
    </td>
    <td align="center">
      <img src="screenshots/Screenshot_game.png" width="230" alt="Gameplay"><br>
      <b>Gameplay</b><br>
      <sub>5 lanes, coins, score, distance and 3 lives.</sub>
    </td>
    <td align="center">
      <img src="screenshots/Screenshot_high_scores.png" width="230" alt="High scores"><br>
      <b>High Scores</b><br>
      <sub>Tapping a score moves the map to where it was set.</sub>
    </td>
  </tr>
</table>

---

## 🎮 How to play

| Mode | Controls | Speed |
|---|---|---|
| Buttons: Slow | Left and right arrows | Slow |
| Buttons: Fast | Left and right arrows | Fast |
| Sensor Mode | Tilt left or right to move one lane, then go back to flat | Tilt forward for fast, back for slow |

- **Score:** 1 point for every meter and 10 points for every coin.
- **Crash:** a sound, a vibration, a Toast and one heart less. The game ends after 3 crashes.
- **High scores:** the 10 best games are saved on the phone with their date and location. The game also works without the location permission, the score is just saved without a place on the map.

---

## 🗺️ Running the project with the map

The Google Maps key is not in the repository. Without a key the app works, but the map stays empty.

1. Create a key for **Maps SDK for Android** in the Google Cloud console.
2. Create a file named `secrets.properties` in the root folder of the project:
   ```
   MAPS_API_KEY=your_key
   ```
3. Build and run.

---

## 🧱 Project structure

| Package | What is inside |
|---|---|
| `logic` | `GameManager`: the rules of the game, with no Android views |
| `model` | `Score`: one record in the table |
| `ui` | `ScoreListFragment`, `MapFragment` and the list adapter |
| `interfaces` | `ScoreCallback`: tells the Activity which score was tapped |
| `utilities` | Constants, sound and vibration, location, saving the scores |

The two fragments don't know each other. The list reports a tap through `ScoreCallback`, and `HighScoresActivity` tells the map where to go.

---

## 🔄 Activity Lifecycle

| Callback | What happens in the game screen |
|---|---|
| `onCreate` | Finds the views, reads the mode from the menu, restores a saved game |
| `onStart` / `onStop` | Starts and stops the game loop |
| `onResume` / `onPause` | Starts and stops listening to the sensor (sensor mode only) |
| `onSaveInstanceState` | Saves the lane, crashes, distance and coins if the screen is rebuilt |

---

