# WiredTouch Technical Analysis & Protocol

## Architecture Overview

### Android App (The Controller)
- **UI**: Jetpack Compose with low-latency `pointerInput`.
- **Engine**: Single-source-of-truth `ControllerState`.
- **USB**: Android Open Accessory (AOA) 2.0.
- **Threading**:
    - `UI Thread`: Rendering only.
    - `Input Thread`: Pointer events -> State updates.
    - `USB Thread`: Polling state -> Packet encoding -> USB Write.

### PC Daemon (The Receiver)
- **Language**: C++20.
- **Library**: `libusb-1.0` for AOA communication.
- **Input**: `uinput` (Linux) to create `/dev/input/jsX` and `/dev/input/eventX`.

---

## Binary Protocol (v1)

Packets are fixed-size (24 bytes) for deterministic processing.

| Offset | Field | Type | Description |
| :--- | :--- | :--- | :--- |
| 0 | Magic | UInt16 | `0x5754` ("WT") |
| 2 | Version | UInt8 | `0x01` |
| 3 | Sequence | UInt8 | Rolling counter to detect drops |
| 4 | Buttons | UInt32 | Bitmask (Cross, Circle, Square, Triangle, L1, R1, L3, R3, Create, Options, PS, Mute, TouchpadClick) |
| 8 | D-Pad | UInt8 | 0=N, 1=NE, 2=E, 3=SE, 4=S, 5=SW, 6=W, 7=NW, 8=None |
| 9 | L2 | UInt8 | 0-255 |
| 10 | R2 | UInt8 | 0-255 |
| 11 | Reserved | UInt8 | Padding |
| 12 | Left Stick X | Int16 | -32768 to 32767 |
| 14 | Left Stick Y | Int16 | -32768 to 32767 |
| 16 | Right Stick X | Int16 | -32768 to 32767 |
| 18 | Right Stick Y | Int16 | -32768 to 32767 |
| 20 | Touch X | UInt16 | 0-65535 (Normalized) |
| 22 | Touch Y | UInt16 | 0-65535 (Normalized) |
| 24 | CRC16 | UInt16 | Checksum of bytes 0-23 |

---

## Technical Risks & Mitigations

1.  **Input Lag**: Android UI thread can be busy. We will use a `StateFlow` or similar to decouple UI from the USB transmission loop.
2.  **Jitter**: Variable USB scheduling. We will use a high-priority thread for USB writes and minimize allocations in the hot path.
3.  **Permissions**: Linux `uinput` requires a udev rule. We will provide a setup script.
