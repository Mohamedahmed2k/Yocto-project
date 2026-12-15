// Firewall_logger.hpp
#ifndef FIREWALL_LOGGER_HPP
#define FIREWALL_LOGGER_HPP

#include <fstream>
#include <string>
#include <map>
#include <vector>
#include <ctime>
#include <mutex>

extern std::ofstream logFile;
extern std::ofstream reportFile;
extern std::mutex log_mutex;

extern std::map<std::string, std::vector<time_t>> blocked_ip_stats;

std::string getTimestamp();

void logBlockedPacket(const std::string& msg);
void logAllowedPacket(const std::string& msg);
void updateBlockedIPStats(const std::string& ip);
void generateSummaryReport();
void startReportThread();

#endif
