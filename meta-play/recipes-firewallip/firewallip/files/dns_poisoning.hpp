#ifndef DNS_POISONING_HPP
#define DNS_POISONING_HPP

#include <pcap.h>

bool detectDNSPoisoning(const u_char* packet);

#endif // DNS_POISONING_HPP
