#ifndef UINPUT_DEVICE_H
#define UINPUT_DEVICE_H

#include "protocol.h"
#include <linux/uinput.h>
#include <string>

class UInputDevice {
public:
    UInputDevice();
    ~UInputDevice();

    bool init();
    void update(const ControllerPacket& packet);

private:
    int fd;
    void emit(int type, int code, int val);
};

#endif // UINPUT_DEVICE_H
