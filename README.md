<div align="center">

# OBDLoop

**An open-source Android trip recorder for OBD-II vehicles.**

[![Stage](https://img.shields.io/badge/stage-development-0f766e)](#project-status)
[![Target](https://img.shields.io/badge/target-Android_8%2B-38566b)](#compatibility)
[![License](https://img.shields.io/badge/license-MIT-0f766e)](LICENSE)

**English** · [Português do Brasil](README.pt-BR.md)

[Recording model](#what-counts-as-a-reading) · [Compatibility](#compatibility) · [Roadmap](#roadmap) · [Contribute](CONTRIBUTING.md)

</div>

Your coolant gauge shows 90 °C for ten minutes. Did the engine report the same temperature every time? Did the dashboard keep displaying the last value after the connection dropped?

OBDLoop aims to answer that question. Select a point on a trip chart and trace it back to the adapter response. When the car stops responding, the chart should show a gap.

## Project status

**Early development. No OBDLoop APK is available yet.** This documentation describes the proposed Android app. The starting point is [OBD2 Dash by Mohid Fida](https://github.com/M0hid-ai/obd2-dash). The imported Android source still contains upstream features, including network access and trouble-code clearing. Use the simulator for development until the read-only build is verified. No vehicle has been verified with OBDLoop yet.

Want to help before the first build? Review the [capture contract](docs/capture.md), propose a synthetic test case or describe the hardware you can test. Once a build exists, follow the [field test guide](docs/testing.md).

## What counts as a reading?

The following example is synthetic. Each row represents one request to the adapter.

| Elapsed | Request | Reply | Recorded result |
|---|---|---|---|
| 0.0 s | `01 05` | `41 05 82` | 90 °C |
| 1.0 s | `01 05` | `41 05 82` | 90 °C, separate observation |
| 2.0 s | `01 05` | `NO DATA` | Gap, reply preserved |

Three requests, two temperature readings, one gap. The screen can be off for the entire trip. The recorder should keep the same evidence regardless of which gauges are visible.

## How it will work

~~~mermaid
flowchart TD
    A[Vehicle ECU] --> B[ELM327 adapter]
    B --> C[Android Bluetooth reader]
    C --> D[(Local capture journal)]
    D --> E[Versioned decoder]
    E --> F[Charts and replay]
    D --> G[Technical export]
    E --> H[CSV export]
~~~

- **Capture locally.** Preserve the bytes read by the app, repeated readings, timeouts and reconnects. Show the last confirmed write.
- **Inspect a trip.** Compare temperature, engine speed, road speed and load on one timeline. See when each signal was last measured.
- **Revisit old data.** Apply new decoders to preserved replies. Keep the original capture unchanged.
- **Stay in control.** The first release targets offline use with no account, no telemetry uploads and optional GPS. The proposed reader excludes trouble-code clearing and vehicle control.

## Compatibility

| Component | Initial target | Verification |
|---|---|---|
| Phone | Android 8.0 or later | Pending |
| Adapter | ELM327-compatible Bluetooth Classic with serial profile (SPP) | Pending |
| Vehicle | Any make exposing supported standard OBD-II live data | Tested per vehicle and adapter |
| BLE, Wi-Fi, USB, proprietary modules | Outside the first milestone | Contributions welcome |

Supported signals vary across vehicles. The app can only preserve what reaches its reader. A polling adapter may miss short-lived changes between requests. This project does not promise a full CAN capture or access to every ECU.

## Build the imported baseline

Install JDK 17 or 21 and Android SDK platform and build-tools 36. From the repository root, run the Gradle wrapper. On Windows use `gradlew.bat`.

~~~sh
./gradlew testDebugUnitTest assembleDebug
~~~

Expected APK path: `app/build/outputs/apk/debug/app-debug.apk`. These are upstream instructions pending independent verification. See the [capture contract](docs/capture.md).

## Roadmap

| Milestone | Evidence required |
|---|---|
| 01 · Reproducible baseline | Pin upstream, build from a clean checkout, document the toolchain and test the simulator |
| 02 · Capture | Replay 10,000 synthetic replies with an exact byte comparison, including fragmented and repeated responses |
| 03 · Android reliability | Test a locked screen, disconnects, interrupted writes and low storage |
| 04 · First test build | Publish build instructions, known limitations and a verified export example |
| 05 · Community validation | Record results across phones, adapters and vehicles, including failures |

See [acceptance criteria](docs/testing.md) and the [compatibility matrix](docs/compatibility.md).

## Privacy and safety

Set up the phone while parked. Treat recordings as sensitive. Raw replies can contain vehicle identifiers, and GPS can reveal home or work locations. Share synthetic examples or reviewed, redacted extracts. See [security reporting](SECURITY.md).

## Contributing

Help with Kotlin, translations, test fixtures, adapter behavior or documentation. Start with [CONTRIBUTING.md](CONTRIBUTING.md). A useful report includes the app revision, adapter transport and the smallest input that reproduces the issue.

## License and credits

[MIT](LICENSE). The code base is [OBD2 Dash](https://github.com/M0hid-ai/obd2-dash), copyright © 2026 Mohid Fida. Its original license is preserved. See [provenance](docs/provenance.md) for attribution.
