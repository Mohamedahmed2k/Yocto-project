#include "spoofed_ip.hpp"
#include <netinet/ip.h>
#include <arpa/inet.h>
#include <string>
#include <regex>
#include <vector>
#include <algorithm> // for remove_if
#include <deque>
bool isPrivateOrReserved(const std::string& ip) {
    return std::regex_match(ip, std::regex(
        "^(10\\..*|"
        "172\\.(1[6-9]|2[0-9]|3[0-1])\\..*|"
        "192\\.168\\..*|"
        "127\\..*|"
        "0\\..*|"
        "169\\.254\\..*|"
        "255\\.255\\.255\\.255)$"
    ));
}

bool isSpoofedIP(const u_char* packet) {
    struct ip* ip_hdr = (struct ip*)(packet + 14);
    std::string src_ip = inet_ntoa(ip_hdr->ip_src);

    if (isPrivateOrReserved(src_ip)) {
        return true;
    }
    return false;
}
