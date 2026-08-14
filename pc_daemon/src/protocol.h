#ifndef PROTOCOL_H
#define PROTOCOL_H

#include <cstdint>

#pragma pack(push, 1)
struct ControllerPacket {
    uint16_t magic;      // 0x5754 (0-1)
    uint8_t version;     // 0x01 (2)
    uint8_t sequence;    // (3)
    uint32_t buttons;    // (4-7)
    uint8_t dpad;        // (8)
    uint8_t l2;          // (9)
    uint8_t r2;          // (10)
    uint8_t reserved;    // (11)
    int16_t left_x;      // (12-13)
    int16_t left_y;      // (14-15)
    int16_t right_x;     // (16-17)
    int16_t right_y;     // (18-19)
    uint16_t touch_x;    // (20-21)
    uint16_t touch_y;    // (22-23)
    int16_t gyro_x;      // (24-25)
    int16_t gyro_y;      // (26-27)
    int16_t gyro_z;      // (28-29)
    int16_t accel_x;     // (30-31)
    int16_t accel_y;     // (32-33)
    int16_t accel_z;     // (34-35)
    uint16_t crc16;      // (36-37)
};
#pragma pack(pop)

#define MAGIC_VALUE 0x5754
#define PROTOCOL_VERSION 0x01
#define PACKET_SIZE 38

#endif // PROTOCOL_H
