#include "dos_flood.hpp"
#include <unordered_map>
#include <deque>
#include <ctime>
#include <cstdlib>
#include <iostream>
#include <vector>
#include <algorithm> // for remove_if

const int DOS_THRESHOLD = 100;       // packets
const int DOS_TIME_WINDOW = 5;       // seconds

static std::unordered_map<std::string, std::deque<time_t>> ip_packet_times;

bool detectDosFlood(const std::string& src_ip) {
    time_t now = time(nullptr);

    ip_packet_times[src_ip].push_back(now);
    while (!ip_packet_times[src_ip].empty() && now - ip_packet_times[src_ip].front() > DOS_TIME_WINDOW)
        ip_packet_times[src_ip].pop_front();

    if (ip_packet_times[src_ip].size() > DOS_THRESHOLD) {
        std::cout << "!! DoS/Flood Detected from " << src_ip << std::endl;
        std::string cmd = "sudo iptables -A INPUT -s " + src_ip + " -j DROP";
        std::system(cmd.c_str());
        std::cout << "@ Firewall: Dynamically Blocked IP " << src_ip << std::endl;
        return true;
    }

    return false;
}

void resetDosStats() {
    ip_packet_times.clear();
}
