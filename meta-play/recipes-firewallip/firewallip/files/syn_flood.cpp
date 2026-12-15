#include "syn_flood.hpp"
#include <unordered_map>
#include <deque>
#include <ctime>
#include <cstdlib>
#include <iostream>
#include <vector>
#include <algorithm> // for remove_if
#include <deque>
const int SYN_THRESHOLD = 50;       // Number of SYNs per IP
const int SYN_TIME_WINDOW = 5;      // Seconds

static std::unordered_map<std::string, std::deque<time_t>> syn_tracker;

bool detectSynFlood(const std::string& src_ip, bool is_syn) {
    if (!is_syn) return false;

    time_t now = time(nullptr);
    auto& deque_ref = syn_tracker[src_ip];

    deque_ref.push_back(now);
    while (!deque_ref.empty() && now - deque_ref.front() > SYN_TIME_WINDOW)
        deque_ref.pop_front();

    if (deque_ref.size() > SYN_THRESHOLD) {
        std::cout << "!! SYN Flood Detected from " << src_ip << std::endl;
        std::string cmd = "sudo iptables -A INPUT -s " + src_ip + " -j DROP";
        std::system(cmd.c_str());
        std::cout << "@ Firewall: Dynamically Blocked IP " << src_ip << std::endl;
        return true;
    }

    return false;
}
