#include "usb_receiver.h"
#include "uinput_device.h"
#include "crc16.h"
#include <iostream>
#include <csignal>
#include <atomic>

std::atomic<bool> running(true);

void signal_handler(int sig) {
    running = false;
}

int main() {
    signal(SIGINT, signal_handler);
    signal(SIGTERM, signal_handler);

    USBReceiver receiver;
    UInputDevice uinput;

    if (!receiver.init()) return 1;
    if (!uinput.init()) {
        std::cerr << "Run with sudo or setup udev rules for /dev/uinput" << std::endl;
        return 1;
    }

    std::cout << "Searching for Android device..." << std::endl;
    while (running && !receiver.findAndOpenDevice()) {
        sleep(1);
    }

    if (!running) return 0;

    std::cout << "Starting main loop. Press Ctrl+C to exit." << std::endl;

    uint8_t buffer[PACKET_SIZE];
    while (running) {
        int actual_length;
        if (receiver.readPacket(buffer, actual_length)) {
            if (actual_length == PACKET_SIZE) {
                ControllerPacket* packet = reinterpret_cast<ControllerPacket*>(buffer);

                // Validate Magic and Version
                if (packet->magic != MAGIC_VALUE || packet->version != PROTOCOL_VERSION) {
                    continue;
                }

                // Validate CRC (CRC is last 2 bytes of packet)
                uint16_t received_crc = packet->crc16;
                // Calculate CRC on all fields except the CRC field itself
                uint16_t calculated_crc = calculate_crc16(buffer, PACKET_SIZE - 2);

                if (received_crc == calculated_crc) {
                    uinput.update(*packet);
                }
            }
        } else {
            // Read failed (likely disconnect or timeout)
            // Reset controller state to safe values (all buttons released, sticks centered)
            std::cerr << "USB Read failed. Resetting controller state..." << std::endl;
            ControllerPacket safe_packet;
            memset(&safe_packet, 0, sizeof(safe_packet));
            safe_packet.dpad = 8; // None
            uinput.update(safe_packet);

            // Try to reconnect
            if (running) {
                std::cout << "Attempting to reconnect..." << std::endl;
                while (running && !receiver.findAndOpenDevice()) {
                    sleep(1);
                }
            }
        }
    }

    std::cout << "Exiting..." << std::endl;
    return 0;
}
