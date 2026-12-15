#include "dns_poisoning.hpp"
#include <map>
#include <vector>
#include <ctime>
#include <cstring>
#include <netinet/ip.h>
#include <netinet/udp.h>
#include <arpa/inet.h>
#include <iostream>
#include <vector>
#include <algorithm> // for remove_if

// DNS structures
struct dns_header {
    uint16_t id;
    uint16_t flags;
    uint16_t q_count;
    uint16_t ans_count;
    uint16_t auth_count;
    uint16_t add_count;
};

// Track domain-to-IP mappings
std::map<std::string, std::vector<std::string>> dns_records;
std::map<std::string, time_t> last_seen;

bool parseDomain(const u_char* data, char* domain, int max_len) {
    int i = 0, j = 0, len = data[0];
    while (len != 0 && i < max_len - 1) {
        for (int k = 1; k <= len && i < max_len - 1; k++) {
            domain[i++] = data[k + j];
        }
        domain[i++] = '.';
        j += len + 1;
        len = data[j];
    }
    domain[i - 1] = '\0'; // Remove trailing dot
    return true;
}

bool detectDNSPoisoning(const u_char* packet) {
    struct ip* ip_hdr = (struct ip*)(packet + 14);
    if (ip_hdr->ip_p != IPPROTO_UDP) return false;

    struct udphdr* udp_hdr = (struct udphdr*)(packet + 14 + ip_hdr->ip_hl * 4);
    if (ntohs(udp_hdr->uh_sport) != 53) return false; // Must be a DNS response

    const u_char* dns_data = packet + 14 + ip_hdr->ip_hl * 4 + sizeof(udphdr);
    struct dns_header* dns = (struct dns_header*)dns_data;

    if (ntohs(dns->ans_count) == 0) return false;

    char domain[256];
    parseDomain(dns_data + sizeof(dns_header), domain, sizeof(domain));

    const u_char* answer_ptr = dns_data + sizeof(dns_header) + strlen(domain) + 2 + 4;
    if ((answer_ptr - packet) > 1500) return false;

    std::string ip;
    if (answer_ptr[1] == 1 && answer_ptr[3] == 4) {  // A record, 4-byte IP
        char ip_buf[INET_ADDRSTRLEN];
        inet_ntop(AF_INET, answer_ptr + 12, ip_buf, INET_ADDRSTRLEN);
        ip = std::string(ip_buf);
    }

    time_t now = std::time(nullptr);
    std::string dom(domain);

    // Only track recent entries (e.g., in 60s)
    if (last_seen.count(dom) && now - last_seen[dom] < 60) {
        if (std::find(dns_records[dom].begin(), dns_records[dom].end(), ip) == dns_records[dom].end()) {
            std::cerr << "!! Possible DNS Poisoning for domain: " << dom << " with conflicting IP: " << ip << "\n";
            dns_records[dom].clear();  // Reset tracking
            return true;
        }
    }

    last_seen[dom] = now;
    dns_records[dom].push_back(ip);
    return false;
}
