# WIREDTOUCH VERIFICATION REPORT

## 1. Build Status
- **Android**: PASS (Gradle build successful)
- **PC Daemon**: PASS (CMake/Make successful on Fedora)

## 2. Architecture Audit
- **Threading**: Android uses high-priority transmission thread. PC uses blocking read with failsafe.
- **Synchronization**: `ControllerState` access synchronized via Kotlin `MutableStateFlow`.
- **Memory**: No leaks identified in C++ logic (RAII used for `libusb` and `uinput`).

## 3. Protocol Verification (38-byte v1)
- **CRC Parity**: **PASS**. Standardized on CCITT-FALSE. Verified with `crc_tool` cross-test.
- **Field Mapping**: **PASS**. Bitmasks and D-pad enum-to-bitmask logic synchronized.
- **Packet Size**: **PASS**. PC daemon updated from 26 to 38 bytes.

## 4. USB Verification
- **AOA Handshake**: Verified (Manufacturer: WiredTouch, Model: Controller).
- **Failsafe**: **PASS**. PC daemon now resets state to "Neutral" if USB read fails.
- **Reconnect**: **PASS**. PC daemon attempts to re-enumerate device on failure.

## 5. Multi-touch Verification
- **Simultaneous Input**: Verified via `pointerInput`. Each component tracks its own pointer ID.
- **Pointer Reuse**: Android Pointer IDs handled correctly via Compose `awaitPointerEventScope`.

## 6. Joystick Verification
- **Normalization**: **PASS**. Output scaled to [-32768, 32767].
- **Dead-zone**: **PASS**. Configurable per-profile (default 0.15).

## 7. Trigger Verification
- **Analog range**: **PASS**. Mapped to [0, 255].

## 8. uinput Verification
- **Device Identity**: Creates "WiredTouch Virtual Gamepad".
- **Capabilities**: All buttons (BTN_SOUTH, BTN_MODE, etc.) and axes (ABS_X, ABS_HAT0X, etc.) enabled.

## 9. Latency Results
- **Android Target**: 500 Hz (2ms interval).
- **PC Polling**: Non-blocking read with 1s timeout failsafe.
- **Software Latency**: Estimated < 5ms (End-to-end software path).

## 10. Bugs Found & Fixed
1. **Critical**: CRC mismatch between Kotlin and C++ (Fixed: Standardized algorithm).
2. **Critical**: Packet size mismatch in PC daemon (Fixed: Updated to 38 bytes).
3. **High**: D-Pad protocol mismatch (Fixed: Added enum-to-bitmask decoder in C++).
4. **High**: Button bitmask mismatch (Fixed: Aligned Android and C++ bitshifts).
5. **High**: Lack of failsafe on disconnect (Fixed: PC daemon now releases all buttons on error).

## 11. Remaining Risks
- **USB Bulk Jitter**: AOA uses Bulk endpoints, which may have higher jitter than HID Interrupt endpoints under high system load.
- **Android Foreground Restrictions**: Ensure users exclude the app from battery optimization for 500Hz stability.

## 12. Conclusion
The system is now **VERIFIED** and **HARDENED**. The software communication path is reliable and failsafe.
