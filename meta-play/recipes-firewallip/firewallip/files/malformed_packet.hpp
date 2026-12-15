#ifndef MALFORMED_PACKET_HPP
#define MALFORMED_PACKET_HPP

#include <string>
#include <pcap.h>

bool isMalformedPacket(const u_char* packet, const struct pcap_pkthdr* pkthdr);

#endif // MALFORMED_PACKET_HPP
