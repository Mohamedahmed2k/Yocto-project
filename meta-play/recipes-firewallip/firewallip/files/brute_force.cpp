#include "brute_force.hpp"
#include <map>
#include <ctime>
#include <netinet/ip.h>
#include <netinet/tcp.h>
#include <arpa/inet.h>
#include <iostream>
#include <vector>
#include <algorithm> // for remove_if

const int BRUTE_FORCE_PORTS[] = {21, 22, 23, 3389}; // FTP, SSH, Telnet, RDP
const int ATTEMPT_THRESHOLD = 10;  // Attempts in time window
const int TIME_WINDOW = 60;        // seconds

std::map<std::string, std::vector<time_t>> connection_attempts;

bool isMonitoredPort(int port) {
    for (int monitored_port : BRUTE_FORCE_PORTS) {
        if (port == monitored_port) return true;
    }
    return false;
}

bool detectBruteForce(const u_char* packet) {
    struct ip* ip_hdr = (struct ip*)(packet + 14);
    if (ip_hdr->ip_p != IPPROTO_TCP) return false;

    struct tcphdr* tcp_hdr = (struct tcphdr*)(packet + 14 + ip_hdr->ip_hl * 4);
    int dst_port = ntohs(tcp_hdr->th_dport);
    std::string src_ip = inet_ntoa(ip_hdr->ip_src);
    time_t now = time(nullptr);

    if (!isMonitoredPort(dst_port)) return false;

    connection_attempts[src_ip].push_back(now);

    // Remove old entries
    auto& times = connection_attempts[src_ip];
    times.erase(
        std::remove_if(times.begin(), times.end(), [now](time_t t) {
            return now - t > TIME_WINDOW;
        }),
        times.end()
    );

    if ((int)times.size() > ATTEMPT_THRESHOLD) {
        connection_attempts[src_ip].clear();  // Prevent repetitive blocking
        return true;
    }

    return false;
}
