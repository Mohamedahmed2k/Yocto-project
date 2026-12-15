#include <iostream>
#include <fstream>
#include <string>
#include <vector>
#include <unordered_set>
#include <chrono>
#include <thread>
#include <sstream>
#include <mutex>
#include <atomic>
#include <csignal>
#include <nlohmann/json.hpp>

using json = nlohmann::json;

constexpr const char* SMACK_ACCESS_FILE = "/sys/fs/smackfs/load";
constexpr const char* CONFIG_FILE = "config.json";
constexpr const char* REPORT_FILE = "report.json";

std::mutex ruleMutex;
std::atomic<bool> keepRunning = true;

struct SmackRule {
    std::string subject;
    std::string object;
    std::string access;

    std::string to_string() const {
        return subject + " " + object + " " + access;
    }
};

struct Config {
    std::vector<SmackRule> rules;
    int reportIntervalSec;
};

void signalHandler(int signum) {
    keepRunning = false;
}

bool write_smack_rule(const SmackRule& rule) {
    std::lock_guard<std::mutex> lock(ruleMutex);
    std::ofstream file(SMACK_ACCESS_FILE);
    if (!file.is_open()) {
        std::cerr << "[-] Cannot write to SMACK access file\n";
        return false;
    }
    file << rule.to_string();
    return file.good();
}

std::unordered_set<std::string> read_smack_rule_set() {
    std::lock_guard<std::mutex> lock(ruleMutex);
    std::ifstream file(SMACK_ACCESS_FILE);
    std::unordered_set<std::string> ruleSet;
    std::string line;

    while (std::getline(file, line)) {
        ruleSet.insert(line);
    }

    return ruleSet;
}

Config load_config(const std::string& path) {
    Config cfg;
    std::ifstream inFile(path);
    if (!inFile.is_open()) {
        throw std::runtime_error("Failed to open config.json");
    }

    json j;
    inFile >> j;

    cfg.reportIntervalSec = j["report_interval_sec"];

    for (const auto& item : j["rules"]) {
        SmackRule rule{
            item["subject"],
            item["object"],
            item["access"]
        };
        cfg.rules.push_back(rule);
    }

    return cfg;
}

void write_report_to_file(const std::vector<SmackRule>& rules) {
    json reportJson;
    auto currentRules = read_smack_rule_set();

    for (const auto& rule : rules) {
        std::string ruleStr = rule.to_string();
        std::string status = currentRules.count(ruleStr) ? "applied" : "missing";

        reportJson["rules"].push_back({
            {"subject", rule.subject},
            {"object", rule.object},
            {"access", rule.access},
            {"status", status}
        });
    }

    std::ofstream out(REPORT_FILE);
    if (out.is_open()) {
        out << reportJson.dump(4);
        std::cout << "[+] Report written to " << REPORT_FILE << "\n";
    } else {
        std::cerr << "[-] Failed to write report to " << REPORT_FILE << "\n";
    }
}

void rule_manager(const Config& cfg) {
    while (keepRunning) {
        for (const auto& rule : cfg.rules) {
            if (!write_smack_rule(rule)) {
                std::cerr << "[-] Failed to write rule: " << rule.to_string() << "\n";
            }
        }

        write_report_to_file(cfg.rules);
        std::this_thread::sleep_for(std::chrono::seconds(cfg.reportIntervalSec));
    }
}

int main() {
    signal(SIGINT, signalHandler);
    signal(SIGTERM, signalHandler);

    try {
        auto cfg = load_config(CONFIG_FILE);
        std::thread t(rule_manager, cfg);
        t.join();
    } catch (const std::exception& e) {
        std::cerr << "Startup error: " << e.what() << "\n";
        return 1;
    }

    std::cout << "Shutdown complete.\n";
    return 0;
}

