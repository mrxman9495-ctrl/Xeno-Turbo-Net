# XENO TURBO NET

Independent Android network diagnostics and supported optimization app by XENO Technology.

## Engine modules
1. SPEED CORE — TCP congestion-control inspection; optional BBR request only when kernel advertises support.
2. DNS BOOST — DNS lookup timing.
3. ROUTE ENGINE — active network transport detection.
4. GAME TURBO — latency diagnostics for gaming sessions.
5. SIGNAL ENGINE — active Wi-Fi/mobile network detection.
6. PACKET ENGINE — Android traffic byte counters.

## Build APK
Open **Actions → Build XENO TURBO NET APK → Run workflow**. Download the `XENO-TURBO-NET-debug` artifact after a successful run.

## Android requirements
- Android 8.0+ (minSdk 26)
- Root is optional; KernelSU-compatible root is used only for the restricted TCP congestion-control check/change.
- Package: `com.xeno.turbonet`

## Important limitations
This app does not magically increase carrier bandwidth. DNS timing does not change system DNS, route inspection does not force routes, and traffic counters are not packet capture. BBR works only when supported by the device kernel. Real speed and latency depend on carrier, signal, server distance and congestion.

See [engine status](docs/ENGINE_STATUS.md).
