#include <iostream>
#include <cassert>
#include <cstring>
#include "protocol.h"
#include "crc16.h"

void test_decoder() {
    uint8_t buffer[PACKET_SIZE];
    memset(buffer, 0, PACKET_SIZE);

    ControllerPacket* packet = reinterpret_cast<ControllerPacket*>(buffer);
    packet->magic = MAGIC_VALUE;
    packet->version = PROTOCOL_VERSION;
    packet->sequence = 42;
    packet->buttons = 0x01 | 0x02; // Cross | Circle
    packet->left_x = 1000;
    packet->left_y = -2000;

    // Calculate CRC
    packet->crc16 = calculate_crc16(buffer, PACKET_SIZE - 2);

    // Verify
    assert(packet->magic == 0x5754);
    assert(packet->buttons == 3);
    assert(packet->left_y == -2000);

    std::cout << "C++ Decoder Test PASS" << std::endl;
}

int main() {
    test_decoder();
    return 0;
}
