#include "Firewall_logger.hpp"
#include <iostream>
#include <algorithm>
#include <thread>
#include <chrono>
#include <fstream>
#include <mutex>
#include <map>
#include <vector>
#include <ctime>
#include <nlohmann/json.hpp>

using json = nlohmann::json;

#define TIME_TO_SEND 60  // 1 minute

// Global state (hidden from main)
std::mutex log_mutex;
std::map<std::string, std::vector<time_t>> blocked_ip_stats;
std::vector<std::string> blocked_logs;
std::vector<std::string> allowed_logs;

std::string getTimestamp() {
    std::time_t now = std::time(nullptr);
    char buf[80];
    std::strftime(buf, sizeof(buf), "%Y-%m-%d %H:%M:%S", std::localtime(&now));
    return std::string(buf);
}

void logBlockedPacket(const std::string& msg) {
    std::lock_guard<std::mutex> lock(log_mutex);
    blocked_logs.push_back(getTimestamp() + " [BLOCKED] " + msg);
}

void logAllowedPacket(const std::string& msg) {
    std::lock_guard<std::mutex> lock(log_mutex);
    allowed_logs.push_back(getTimestamp() + " [ALLOWED] " + msg);
}

void updateBlockedIPStats(const std::string& ip) {
    std::lock_guard<std::mutex> lock(log_mutex);
    time_t now = time(nullptr);
    blocked_ip_stats[ip].push_back(now);
}

void generateSummaryReport() {
    std::lock_guard<std::mutex> lock(log_mutex);
    time_t now = time(nullptr);

    json report;
    report["timestamp"] = getTimestamp();

    // Summarize blocked IP activity
    json blocked_summary = json::array();
    for (auto& entry : blocked_ip_stats) {
        auto& timestamps = entry.second;
        timestamps.erase(
            std::remove_if(timestamps.begin(), timestamps.end(),
                           [now](time_t t) { return now - t > TIME_TO_SEND; }),
            timestamps.end());
        if (!timestamps.empty()) {
            blocked_summary.push_back({
                {"ip", entry.first},
                {"count", static_cast<int>(timestamps.size())}
            });
        }
    }

    report["blocked_ips"] = blocked_summary;
    report["blocked_logs"] = blocked_logs;
    report["allowed_logs"] = allowed_logs;

    // Write JSON to file
    std::ofstream out("firewall_report.json");
    out << report.dump(4);
    out.close();

    // Clear log buffers
    blocked_logs.clear();
    allowed_logs.clear();
}

void startReportThread() {
    std::thread([]() {
        while (true) {
            std::this_thread::sleep_for(std::chrono::minutes(1));
            generateSummaryReport();
        }
    }).detach();
}
