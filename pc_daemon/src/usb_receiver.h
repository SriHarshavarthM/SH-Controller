#ifndef USB_RECEIVER_H
#define USB_RECEIVER_H

#include <libusb-1.0/libusb.h>
#include <vector>
#include <functional>

class USBReceiver {
public:
    USBReceiver();
    ~USBReceiver();

    bool init();
    bool findAndOpenDevice();
    bool readPacket(uint8_t* buffer, int& actual_length);

private:
    libusb_context* ctx;
    libusb_device_handle* handle;
    uint8_t endpoint_in;

    bool isAccessoryMode(libusb_device* dev);
    bool switchToAccessory(libusb_device_handle* dev_handle);
};

#endif // USB_RECEIVER_H
