cmake_minimum_required(VERSION 3.13)
project(SecureSomeIpServer)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -g")

# Enable RPATH so the binary finds .so in its own directory
set(CMAKE_BUILD_WITH_INSTALL_RPATH TRUE)
set(CMAKE_INSTALL_RPATH "$ORIGIN")  # So server binary looks in its folder for .so files
set(CMAKE_SKIP_BUILD_RPATH FALSE)
set(CMAKE_SKIP_INSTALL_RPATH FALSE)

# Local includes
include_directories(${CMAKE_SOURCE_DIR}/include)

# Find packages
find_package(vsomeip3 REQUIRED)
find_package(Boost REQUIRED COMPONENTS system thread log)
find_package(OpenSSL REQUIRED)

# LibOQS (Post-Quantum Crypto)
find_path(OQS_INCLUDE_DIR oqs/oqs.h)
find_library(OQS_LIBRARY oqs)

if (NOT OQS_INCLUDE_DIR OR NOT OQS_LIBRARY)
    message(FATAL_ERROR "liboqs not found")
endif()

include_directories(${OQS_INCLUDE_DIR})

# Executable
add_executable(server server.cpp)

# Link dependencies
target_link_libraries(server
    vsomeip3
    vsomeip3-cfg
    vsomeip3-sd
    ${Boost_LIBRARIES}
    OpenSSL::Crypto
    ${OQS_LIBRARY}
)
