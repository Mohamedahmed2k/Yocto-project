
#ifndef PORT_SCAN_HPP
#define PORT_SCAN_HPP

#include <string>
#include <set>
#include <unordered_map>
#include <ctime>

bool detectPortScan(const std::string& src_ip, int dst_port);
void blockIPWithIptables(const std::string& ip);
void resetPortScanStats(); // Optional if you want to clear stats periodically

#endif // PORT_SCAN_HPP
