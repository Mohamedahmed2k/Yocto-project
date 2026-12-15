#include "port_scan.hpp"
#include <iostream>
#include <cstdlib>
#include <vector>
#include <algorithm> // for remove_if
#include <deque>
const int PORT_SCAN_THRESHOLD = 10;
const int TIME_WINDOW = 10; // seconds

// Maps IP to set of destination ports it accessed
static std::unordered_map<std::string, std::set<int>> ip_ports_accessed;
// Maps IP to deque of access timestamps
static std::unordered_map<std::string, std::deque<time_t>> ip_access_times;

bool detectPortScan(const std::string& src_ip, int dst_port) {
    time_t now = time(nullptr);

    // Track access time
    ip_access_times[src_ip].push_back(now);
    while (!ip_access_times[src_ip].empty() && now - ip_access_times[src_ip].front() > TIME_WINDOW)
        ip_access_times[src_ip].pop_front();

    // Track accessed ports
    ip_ports_accessed[src_ip].insert(dst_port);

    if (ip_ports_accessed[src_ip].size() > PORT_SCAN_THRESHOLD) {
        std::cout << "!! Port Scan Detected from " << src_ip << std::endl;
        blockIPWithIptables(src_ip);
        return true;
    }

    return false;
}

void blockIPWithIptables(const std::string& ip) {
    std::string cmd = "sudo iptables -A INPUT -s " + ip + " -j DROP";
    std::system(cmd.c_str());
    std::cout << "@ Firewall: Dynamically Blocked IP " << ip << std::endl;
}

void resetPortScanStats() {
    ip_ports_accessed.clear();
    ip_access_times.clear();
}
