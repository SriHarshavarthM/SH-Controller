#include "usb_receiver.h"
#include <iostream>
#include <cstring>
#include <unistd.h>

#define ACCESSORY_VID 0x18D1
#define ACCESSORY_PID 0x2D00
#define ACCESSORY_PID_ADB 0x2D01

USBReceiver::USBReceiver() : ctx(nullptr), handle(nullptr), endpoint_in(0) {}

USBReceiver::~USBReceiver() {
    if (handle) libusb_close(handle);
    if (ctx) libusb_exit(ctx);
}

bool USBReceiver::init() {
    if (libusb_init(&ctx) < 0) {
        std::cerr << "Failed to init libusb" << std::endl;
        return false;
    }
    return true;
}

bool USBReceiver::isAccessoryMode(libusb_device* dev) {
    struct libusb_device_descriptor desc;
    if (libusb_get_device_descriptor(dev, &desc) < 0) return false;
    return (desc.idVendor == ACCESSORY_VID &&
           (desc.idProduct == ACCESSORY_PID || desc.idProduct == ACCESSORY_PID_ADB));
}

bool USBReceiver::switchToAccessory(libusb_device_handle* h) {
    uint16_t protocol;
    if (libusb_control_transfer(h, 0xC0, 51, 0, 0, (uint8_t*)&protocol, 2, 500) < 0) {
        return false;
    }
    std::cout << "AOA Protocol version: " << protocol << std::endl;

    const char* info[] = {"WiredTouch", "Controller", "WiredTouch Controller", "1.0", "https://github.com/example/wiredtouch", "12345678"};
    for (int i = 0; i < 6; i++) {
        libusb_control_transfer(h, 0x40, 52, 0, i, (uint8_t*)info[i], strlen(info[i]) + 1, 500);
    }

    libusb_control_transfer(h, 0x40, 53, 0, 0, nullptr, 0, 500);
    return true;
}

bool USBReceiver::findAndOpenDevice() {
    libusb_device** devs;
    ssize_t count = libusb_get_device_list(ctx, &devs);
    if (count < 0) return false;

    bool found = false;
    for (ssize_t i = 0; i < count; i++) {
        if (isAccessoryMode(devs[i])) {
            if (libusb_open(devs[i], &handle) == 0) {
                std::cout << "Found device already in accessory mode." << std::endl;
                found = true;
                break;
            }
        }
    }

    if (!found) {
        for (ssize_t i = 0; i < count; i++) {
            libusb_device_handle* h;
            if (libusb_open(devs[i], &h) == 0) {
                if (switchToAccessory(h)) {
                    std::cout << "Handshake sent. Device should reconnect." << std::endl;
                    libusb_close(h);
                    libusb_free_device_list(devs, 1);
                    sleep(2); // Wait for reconnect
                    return findAndOpenDevice();
                }
                libusb_close(h);
            }
        }
    }

    libusb_free_device_list(devs, 1);

    if (found && handle) {
        if (libusb_claim_interface(handle, 0) < 0) {
            std::cerr << "Failed to claim interface" << std::endl;
            return false;
        }

        struct libusb_config_descriptor* config;
        libusb_get_active_config_descriptor(libusb_get_device(handle), &config);
        const struct libusb_interface_descriptor* interf = &config->interface[0].altsetting[0];
        for (int i = 0; i < interf->bNumEndpoints; i++) {
            if ((interf->endpoint[i].bEndpointAddress & 0x80)) {
                endpoint_in = interf->endpoint[i].bEndpointAddress;
                std::cout << "Found Bulk IN endpoint: 0x" << std::hex << (int)endpoint_in << std::dec << std::endl;
                break;
            }
        }
        libusb_free_config_descriptor(config);
        return endpoint_in != 0;
    }

    return false;
}

bool USBReceiver::readPacket(uint8_t* buffer, int& actual_length) {
    int res = libusb_bulk_transfer(handle, endpoint_in, buffer, PACKET_SIZE, &actual_length, 1000);
    return res == 0;
}
