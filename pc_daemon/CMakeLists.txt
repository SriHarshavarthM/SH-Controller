cmake_minimum_required(VERSION 3.10)
project(WiredTouchController)

set(CMAKE_CXX_STANDARD 17)

find_package(PkgConfig REQUIRED)
pkg_check_modules(LIBUSB REQUIRED libusb-1.0)

include_directories(${LIBUSB_INCLUDE_DIRS})
link_directories(${LIBUSB_LIBRARY_DIRS})

add_executable(wiredtouch_daemon
    src/main.cpp
    src/usb_receiver.cpp
    src/uinput_device.cpp
    src/crc16.cpp
)

target_link_libraries(wiredtouch_daemon ${LIBUSB_LIBRARIES} pthread)

add_executable(crc_tool src/crc_tool.cpp src/crc16.cpp)

add_executable(decoder_test src/decoder_test.cpp src/crc16.cpp)
