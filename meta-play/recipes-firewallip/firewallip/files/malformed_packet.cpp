#include "malformed_packet.hpp"
#include <netinet/ip.h>
#include <netinet/tcp.h>
#include <netinet/udp.h>
#include <iostream>

bool isMalformedPacket(const u_char* packet, const struct pcap_pkthdr* pkthdr) {
    if (pkthdr->len < 34) return true; // Too short to be valid Ethernet + IP

    const struct ip* ip_hdr = (struct ip*)(packet + 14); // Skip Ethernet header

    if (ip_hdr->ip_v != 4) return true; // Not IPv4
    if (ip_hdr->ip_hl < 5) return true; // Header length < 20 bytes
    if (ntohs(ip_hdr->ip_len) < ip_hdr->ip_hl * 4) return true; // IP length field smaller than header

    // Optional: check if total packet size matches IP total length
    if (pkthdr->len < 14 + ntohs(ip_hdr->ip_len)) return true;

    // Add more checks if needed (e.g., TCP/UDP header lengths)

    return false;
}
