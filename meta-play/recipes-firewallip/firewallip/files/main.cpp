#include <iostream>
#include <pcap.h>
#include <netinet/ip.h>
#include <netinet/tcp.h>
#include <netinet/udp.h>
#include <arpa/inet.h>
#include <fstream>
#include <string>
#include <unordered_set>
#include <vector>
#include <thread>

#include "Firewall_logger.hpp"
#include "port_scan.hpp"
#include "dos_flood.hpp"
#include "malformed_packet.hpp"
#include "spoofed_ip.hpp"
#include "syn_flood.hpp"
#include "brute_force.hpp"
#include "dns_poisoning.hpp"

// Global configuration sets
std::unordered_set<std::string> blocked_ips;
std::unordered_set<int> blocked_ports;
std::vector<std::string> interfaces;

void loadConfig(const std::string& config_file) {
    std::ifstream file(config_file);
    std::string line;

    while (std::getline(file, line)) {
        if (line.find("BLOCK_IP") == 0) {
            size_t pos = line.find(" ");
            if (pos != std::string::npos) {
                blocked_ips.insert(line.substr(pos + 1));
            }
        } else if (line.find("BLOCK_PORT") == 0) {
            size_t pos = line.find(" ");
            if (pos != std::string::npos) {
                blocked_ports.insert(std::stoi(line.substr(pos + 1)));
            }
        } else if (line.find("INTERFACE") == 0) {
            size_t pos = line.find(" ");
            if (pos != std::string::npos) {
                interfaces.push_back(line.substr(pos + 1));
            }
        }
    }
}

void packetHandler(u_char *user, const struct pcap_pkthdr *pkthdr, const u_char *packet) {
    const struct ip *ip_hdr = (struct ip *)(packet + 14);
    std::string src_ip = inet_ntoa(ip_hdr->ip_src);
    std::string dst_ip = inet_ntoa(ip_hdr->ip_dst);

    int src_port = 0, dst_port = 0;
    std::string protocol = "OTHER";

    if (ip_hdr->ip_p == IPPROTO_TCP) {
        const struct tcphdr *tcp_hdr = (struct tcphdr *)(packet + 14 + ip_hdr->ip_hl * 4);
        src_port = ntohs(tcp_hdr->th_sport);
        dst_port = ntohs(tcp_hdr->th_dport);
        protocol = "TCP";
    } else if (ip_hdr->ip_p == IPPROTO_UDP) {
        const struct udphdr *udp_hdr = (struct udphdr *)(packet + 14 + ip_hdr->ip_hl * 4);
        src_port = ntohs(udp_hdr->uh_sport);
        dst_port = ntohs(udp_hdr->uh_dport);
        protocol = "UDP";
    }

    // Blocked IP
    if (blocked_ips.count(src_ip)) {
        std::string cmd = "iptables -A INPUT -s " + src_ip + " -j DROP";
        system(cmd.c_str());
        updateBlockedIPStats(src_ip);
        logBlockedPacket("[BLOCKED] IP " + src_ip + " in config");
        return;
    }

    // Blocked port
    if (blocked_ports.count(dst_port)) {
        std::string cmd = "iptables -A INPUT -p tcp --dport " + std::to_string(dst_port) + " -j DROP";
        system(cmd.c_str());
        updateBlockedIPStats(src_ip);
        logBlockedPacket("[BLOCKED] Port " + std::to_string(dst_port) + " from " + src_ip);
        return;
    }

    bool attack_detected = false;

    if (detectBruteForce(packet)) {
        logBlockedPacket("[ALERT] Brute-force detected from " + src_ip);
        updateBlockedIPStats(src_ip);
        attack_detected = true;
    }
    if (detectDNSPoisoning(packet)) {
        logBlockedPacket("[ALERT] DNS Poisoning from " + src_ip);
        updateBlockedIPStats(src_ip);
        attack_detected = true;
    }
    if (detectDosFlood(src_ip)) {
        logBlockedPacket("[ALERT] DoS Flood from " + src_ip);
        updateBlockedIPStats(src_ip);
        attack_detected = true;
    }
    if (isMalformedPacket(packet, pkthdr)) {
        logBlockedPacket("[ALERT] Malformed Packet from " + src_ip);
        updateBlockedIPStats(src_ip);
        attack_detected = true;
    }
    if (detectPortScan(src_ip, dst_port)) {
        logBlockedPacket("[ALERT] Port Scan from " + src_ip);
        updateBlockedIPStats(src_ip);
        attack_detected = true;
    }
    if (isSpoofedIP(packet)) {
        logBlockedPacket("[ALERT] Spoofed IP Detected: " + src_ip);
        updateBlockedIPStats(src_ip);
        attack_detected = true;
    }
    if (detectSynFlood(src_ip, protocol == "TCP")) {
        logBlockedPacket("[ALERT] SYN Flood from " + src_ip);
        updateBlockedIPStats(src_ip);
        attack_detected = true;
    }

    if (!attack_detected) {
        logAllowedPacket("Allowed Packet: " + src_ip + " -> " + dst_ip);
    }
}

void sniffInterface(const std::string& iface) {
    char errbuf[PCAP_ERRBUF_SIZE];
    pcap_t *handle = pcap_open_live(iface.c_str(), BUFSIZ, 1, 1000, errbuf);

    if (!handle) {
        std::cerr << "[ERROR] Failed to open interface " << iface << ": " << errbuf << std::endl;
        return;
    }

    std::cout << "[INFO] Listening on interface: " << iface << std::endl;
    pcap_loop(handle, 0, packetHandler, nullptr);
    pcap_close(handle);
}

int main() {
    loadConfig("firewall.conf");

    if (interfaces.empty()) {
        std::cerr << "[ERROR] No INTERFACE found in config file." << std::endl;
        return 1;
    }

    startReportThread();

    std::vector<std::thread> sniff_threads;
    for (const auto& iface : interfaces) {
        sniff_threads.emplace_back(sniffInterface, iface);
    }

    for (auto& t : sniff_threads) {
        if (t.joinable()) t.join();
    }

    generateSummaryReport();
    std::cout << "[INFO] Firewall stopped. Summary report generated." << std::endl;
    return 0;
}
