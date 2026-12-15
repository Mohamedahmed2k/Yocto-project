SUMMARY = "Firewall with Intrusion Detection using libpcap"
DESCRIPTION = "A C++ firewall for automotive Linux using libpcap and iptables"
SECTION = "security"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/MIT;md5=0835c4115b6a2a9f8a1dc4da3c3b1381"
INSANE_SKIP:${PN} = "license"
PV = "1.0"

SRC_URI = " \
    file://main.cpp \
    file://firewall.conf \
    file://firewall.service \
    file://Firewall_logger.cpp \
    file://Firewall_logger.hpp \
    file://brute_force.cpp \
    file://brute_force.hpp \
    file://dns_poisoning.cpp \
    file://dns_poisoning.hpp \
    file://dos_flood.cpp \
    file://dos_flood.hpp \
    file://malformed_packet.cpp \
    file://malformed_packet.hpp \
    file://port_scan.cpp \
    file://port_scan.hpp \
    file://spoofed_ip.cpp \
    file://spoofed_ip.hpp \
    file://syn_flood.cpp \
    file://syn_flood.hpp \
"

S = "${WORKDIR}"

DEPENDS = "libpcap nlohmann-json"

inherit systemd

#SYSTEMD_SERVICE:${PN} = "firewall.service"

do_compile() {
    ${CXX} \
        main.cpp \
        Firewall_logger.cpp \
        brute_force.cpp \
        dns_poisoning.cpp \
        dos_flood.cpp \
        malformed_packet.cpp \
        port_scan.cpp \
        spoofed_ip.cpp \
        syn_flood.cpp \
        -o firewallip \
        -lpcap -lpthread
}

do_install() {
    # Create a single custom directory in /usr/bin/firewallip/
    install -d ${D}${bindir}/firewallip

    # Install the binary and config there
    install -m 0755 firewallip ${D}${bindir}/firewallip/firewallip
    install -m 0644 ${WORKDIR}/firewall.conf ${D}${bindir}/firewallip/firewall.conf

    # (Optional) touch an empty JSON so directory exists for writing logs
    touch ${WORKDIR}/firewall_report.json
    install -m 0644 ${WORKDIR}/firewall_report.json ${D}${bindir}/firewallip/firewall_report.json

    # Install systemd service
    #install -d ${D}${systemd_system_unitdir}
    #install -m 0644 ${WORKDIR}/firewall.service ${D}${systemd_system_unitdir}/firewall.service
}
do_package_qa[noexec]="1"
