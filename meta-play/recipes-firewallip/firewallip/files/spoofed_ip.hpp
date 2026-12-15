#ifndef SPOOFED_IP_HPP
#define SPOOFED_IP_HPP

#include <string>
#include <pcap.h>

bool isSpoofedIP(const u_char* packet);

#endif // SPOOFED_IP_HPP
