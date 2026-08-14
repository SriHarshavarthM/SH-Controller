# WiredTouch Controller - PC Daemon

This C++ daemon communicates with an Android device over USB using Android Open Accessory (AOA) 2.0 and creates a virtual gamepad using `uinput`.

## Prerequisites

- Linux (tested on Ubuntu/Debian)
- `libusb-1.0-0-dev`
- `cmake`
- `build-essential`

## Build Instructions

```bash
mkdir build
cd build
cmake ..
make
```

## Running

The daemon needs permissions to access USB devices and `/dev/uinput`.

### Option 1: Run with sudo
```bash
sudo ./wiredtouch_daemon
```

### Option 2: Setup udev rules (Recommended)

Create a file `/etc/udev/rules.d/99-wiredtouch.rules`:

```
# Allow access to uinput
KERNEL=="uinput", MODE="0660", GROUP="uinput", OPTIONS+="static_node=uinput"

# Allow access to Android Accessory Mode (Google VID)
SUBSYSTEM=="usb", ATTR{idVendor}=="18d1", MODE="0666", GROUP="plugdev"
```

Then add your user to the groups and reload rules:
```bash
sudo groupadd -f uinput
sudo usermod -aG uinput $USER
sudo usermod -aG plugdev $USER
sudo udevadm control --reload-rules && sudo udevadm trigger
```
*Note: You may need to logout and login for group changes to take effect.*

## Protocol

Packet Size: 26 bytes

| Field | Size (bytes) | Description |
|---|---|---|
| Magic | 2 | 0x5754 (Little Endian) |
| Version | 1 | 0x01 |
| Sequence | 1 | Incremented per packet |
| Buttons | 4 | Bitmask of button states |
| DPad | 1 | Bitmask (Up, Down, Left, Right) |
| L2 | 1 | 0-255 |
| R2 | 1 | 0-255 |
| Reserved | 1 | Padding |
| LeftX | 2 | -32768 to 32767 |
| LeftY | 2 | -32768 to 32767 |
| RightX | 2 | -32768 to 32767 |
| RightY | 2 | -32768 to 32767 |
| TouchX | 2 | Screen touch X (optional) |
| TouchY | 2 | Screen touch Y (optional) |
| CRC16 | 2 | CCITT CRC16 |
