# Peatus

Live Tallinn departures around you, on picture postcards from the Russian Empire.

For every stop nearby a city omnibus drives across the old town, with the routes and the minutes left underneath.

<p>
  <img src="docs/russian.png" width="32%" alt="Stops around an address, in pre-1918 Russian">
  <img src="docs/estonian.png" width="32%" alt="The same board in old Estonian spelling">
  <img src="docs/settings.png" width="32%" alt="Language and colour theme">
</p>

**[Download the APK](https://github.com/peqpeq/peatus/releases/latest)** and allow your browser to install it.

## Features

- **Where you are:** the nearest stops by GPS, or around any address you type
- **One card per stop name:** swipe it to see the other side of the street; the omnibus drives towards the chosen direction
- **Live times** from transport.tallinn.ee: the next departure and the one after, routes sorted by number
- **Pin or hide** a stop with a long press
- **City picture** follows the clock: morning, day, evening
- **Four colour themes:** night station, emerald, bordeaux, stamped paper
- **Two languages in old spelling:** Russian as written before 1918, and Estonian with *w* in blackletter

Stop names and destinations are shown as the city gives them.

No accounts and no ads. Android 11 or newer.

## Build

Needs JDK 21 and the Android SDK; set `sdk.dir` in `local.properties`.

```bash
./gradlew testDebugUnitTest assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

The release build is signed with the local debug key: it is meant for your own phone.

## Layout

| Folder under `app/src/main/java/app/peatus` | What is there |
| --- | --- |
| `data` | stop list, live departures, address search, location |
| `board` | which stops and sides are shown |
| `ui` | the screen, address bar and settings |
| `ui/stops` | the postcard of a stop |
| `ui/scene` | the drawn city and omnibus |
| `ui/theme` | colours, fonts and words |

## Data and privacy

- Stops and departures: [transport.tallinn.ee](https://transport.tallinn.ee)
- Address search: the Estonian Land Board (`inaadress.maaamet.ee`), which receives the text you type
- The street name under "you are here" comes from Android's geocoder, which may send your position to its provider
- Your position is not stored

## License

MIT. The fonts Oranienbaum, Ruslan Display and UnifrakturMaguntia are under the SIL Open Font License, see [licenses](licenses).
