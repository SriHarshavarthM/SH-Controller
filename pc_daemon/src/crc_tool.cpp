#include <iostream>
#include <iomanip>
#include <vector>
#include <sstream>
#include "crc16.h"

int main(int argc, char** argv) {
    if (argc < 2) {
        std::cout << "Usage: crc_tool <hex_bytes>" << std::endl;
        return 1;
    }

    std::vector<uint8_t> data;
    for (int i = 1; i < argc; i++) {
        unsigned int b;
        std::stringstream ss;
        ss << std::hex << argv[i];
        ss >> b;
        data.push_back(static_cast<uint8_t>(b));
    }

    uint16_t crc = calculate_crc16(data.data(), data.size());
    std::cout << std::hex << std::setw(4) << std::setfill('0') << crc << std::endl;
    return 0;
}
