#include "uinput_device.h"
#include <iostream>
#include <fcntl.h>
#include <unistd.h>
#include <cstring>

UInputDevice::UInputDevice() : fd(-1) {}

UInputDevice::~UInputDevice() {
    if (fd >= 0) {
        ioctl(fd, UI_DEV_DESTROY);
        close(fd);
    }
}

bool UInputDevice::init() {
    fd = open("/dev/uinput", O_WRONLY | O_NONBLOCK);
    if (fd < 0) {
        perror("Failed to open /dev/uinput");
        return false;
    }

    // Enable key events
    ioctl(fd, UI_SET_EVBIT, EV_KEY);
    int keys[] = {BTN_SOUTH, BTN_EAST, BTN_WEST, BTN_NORTH,
                  BTN_TL, BTN_TR, BTN_TL2, BTN_TR2,
                  BTN_SELECT, BTN_START, BTN_MODE,
                  BTN_THUMBL, BTN_THUMBR, BTN_TOP, BTN_TOUCH};
    for (int key : keys) ioctl(fd, UI_SET_KEYBIT, key);

    // Enable absolute axes
    ioctl(fd, UI_SET_EVBIT, EV_ABS);
    int axes[] = {ABS_X, ABS_Y, ABS_RX, ABS_RY, ABS_Z, ABS_RZ, ABS_HAT0X, ABS_HAT0Y};
    for (int axis : axes) ioctl(fd, UI_SET_ABSBIT, axis);

    struct uinput_setup usetup;
    memset(&usetup, 0, sizeof(usetup));
    usetup.id.bustype = BUS_USB;
    usetup.id.vendor = 0x1234;
    usetup.id.product = 0x5678;
    strcpy(usetup.name, "WiredTouch Virtual Gamepad");

    if (ioctl(fd, UI_DEV_SETUP, &usetup) < 0) {
        perror("UI_DEV_SETUP failed");
        return false;
    }

    // Configure axis ranges
    auto setup_abs = [&](int axis, int min, int max) {
        struct uinput_abs_setup abs_setup;
        memset(&abs_setup, 0, sizeof(abs_setup));
        abs_setup.code = axis;
        abs_setup.absinfo.minimum = min;
        abs_setup.absinfo.maximum = max;
        abs_setup.absinfo.flat = 0;
        abs_setup.absinfo.fuzz = 0;
        ioctl(fd, UI_ABS_SETUP, &abs_setup);
    };

    setup_abs(ABS_X, -32768, 32767);
    setup_abs(ABS_Y, -32768, 32767);
    setup_abs(ABS_RX, -32768, 32767);
    setup_abs(ABS_RY, -32768, 32767);
    setup_abs(ABS_Z, 0, 255); // L2
    setup_abs(ABS_RZ, 0, 255); // R2
    setup_abs(ABS_HAT0X, -1, 1);
    setup_abs(ABS_HAT0Y, -1, 1);

    if (ioctl(fd, UI_DEV_CREATE) < 0) {
        perror("UI_DEV_CREATE failed");
        return false;
    }

    return true;
}

void UInputDevice::emit(int type, int code, int val) {
    struct input_event ie;
    ie.type = type;
    ie.code = code;
    ie.value = val;
    ie.time.tv_sec = 0;
    ie.time.tv_usec = 0;
    write(fd, &ie, sizeof(ie));
}

void UInputDevice::update(const ControllerPacket& packet) {
    // Buttons mapping aligned with Android ControllerState.kt
    emit(EV_KEY, BTN_SOUTH, (packet.buttons >> 0) & 1); // Cross
    emit(EV_KEY, BTN_EAST,  (packet.buttons >> 1) & 1); // Circle
    emit(EV_KEY, BTN_WEST,  (packet.buttons >> 2) & 1); // Square
    emit(EV_KEY, BTN_NORTH, (packet.buttons >> 3) & 1); // Triangle
    emit(EV_KEY, BTN_TL,    (packet.buttons >> 4) & 1); // L1
    emit(EV_KEY, BTN_TR,    (packet.buttons >> 5) & 1); // R1
    emit(EV_KEY, BTN_THUMBL,(packet.buttons >> 6) & 1); // L3
    emit(EV_KEY, BTN_THUMBR,(packet.buttons >> 7) & 1); // R3
    emit(EV_KEY, BTN_SELECT,(packet.buttons >> 8) & 1); // Create
    emit(EV_KEY, BTN_START, (packet.buttons >> 9) & 1); // Options
    emit(EV_KEY, BTN_MODE,  (packet.buttons >> 10) & 1); // PS
    emit(EV_KEY, BTN_TOP,   (packet.buttons >> 11) & 1); // Mute
    emit(EV_KEY, BTN_TOUCH, (packet.buttons >> 12) & 1); // Touchpad Click

    // DPad decoding (0=N, 1=NE, 2=E, 3=SE, 4=S, 5=SW, 6=W, 7=NW, 8=None)
    int hat_x = 0;
    int hat_y = 0;
    switch(packet.dpad) {
        case 0: hat_y = -1; break; // N
        case 1: hat_y = -1; hat_x = 1; break; // NE
        case 2: hat_x = 1; break; // E
        case 3: hat_y = 1; hat_x = 1; break; // SE
        case 4: hat_y = 1; break; // S
        case 5: hat_y = 1; hat_x = -1; break; // SW
        case 6: hat_x = -1; break; // W
        case 7: hat_y = -1; hat_x = -1; break; // NW
        default: break; // None
    }

    emit(EV_ABS, ABS_HAT0X, hat_x);
    emit(EV_ABS, ABS_HAT0Y, hat_y);

    // Axes
    emit(EV_ABS, ABS_X, packet.left_x);
    emit(EV_ABS, ABS_Y, packet.left_y);
    emit(EV_ABS, ABS_RX, packet.right_x);
    emit(EV_ABS, ABS_RY, packet.right_y);
    emit(EV_ABS, ABS_Z, packet.l2);
    emit(EV_ABS, ABS_RZ, packet.r2);

    emit(EV_SYN, SYN_REPORT, 0);
}
