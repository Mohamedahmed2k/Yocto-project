#ifndef DOS_FLOOD_HPP
#define DOS_FLOOD_HPP

#include <string>

bool detectDosFlood(const std::string& src_ip);
void resetDosStats(); // Optional for periodic cleanup

#endif // DOS_FLOOD_HPP
