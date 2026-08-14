# AUDIT REPORT - WiredTouch Controller

## Critical Issues

### [FAIL] CRC Algorithm Mismatch
The Kotlin implementation uses a custom byte-swapping logic, while the C++ implementation uses a standard bit-by-bit CCITT-FALSE. They will not produce matching CRCs, causing all packets to be rejected by the PC daemon.

### [FAIL] Packet Size Mismatch in Receiver
The `usb_receiver.cpp` is hardcoded to read 26 bytes, but the protocol has been updated to 38 bytes to support motion sensors. The `libusb_bulk_transfer` will fail or return incomplete data.

## High Issues

### [FAIL] Button Bitmask Mismatch
The bitshifts in `ControllerState.kt` (Android) do not match the bitmask extraction in `uinput_device.cpp` (PC). For example, `shl 6` is `L3` on Android but `SELECT` on the PC.

### [FAIL] D-Pad Protocol Mismatch
Android sends an enum-style value (0-8) for 8-way directions, but the PC daemon expects a bitmask (Up/Down/Left/Right). This will cause erratic D-pad behavior or no movement.

### [FAIL] CRC Calculation Offset
The PC daemon zeroes the CRC field and calculates the CRC over the *entire* packet (38 bytes). The Android side calculates it over `PACKET_SIZE - 2` (36 bytes). These will never match even if the algorithm is the same.

## Medium Issues

### [RISK] Android USB Disconnect Handling
The `UsbControllerService` does not listen for `ACTION_USB_ACCESSORY_DETACHED`. While an `IOException` in the transmission thread will stop the loop, the Foreground Service may remain active, consuming battery and showing a notification after the cable is removed.

### [DOC] Outdated Documentation
The `pc_daemon/README.md` and protocol documentation in various files still refer to the 26-byte version and missing fields (Gyro/Accel).

## Architecture Concerns
- **Synchronization**: `PacketEncoder.kt` uses a single shared buffer with `@Synchronized`. This is safe for single-caller services but risky if expanded.
- **Alignment**: `reinterpret_cast` of `uint8_t[]` to `ControllerPacket*` is platform-dependent (alignment).

## Performance Concerns
- **Pointer Events**: Redundant `awaitPointerEventScope` calls in `VirtualJoystick.kt`.
- **Transmission Rate**: 500Hz is high. We must ensure the PC side can keep up without buffer overflows.
