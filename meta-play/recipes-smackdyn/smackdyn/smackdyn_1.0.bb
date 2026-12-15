SUMMARY = "Dynamic SMACK ACL Manager"
DESCRIPTION = "Manages SMACK rules dynamically and writes periodic JSON reports."
SECTION = "utils"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/MIT;md5=0835c4115b6a2a9f8a1dc4da3c3b1381"

SRC_URI = " \
    file://smackdyn.cpp \
    file://config.json \
    file://smack_manager.service \
"

S = "${WORKDIR}"

inherit pkgconfig systemd

DEPENDS += "nlohmann-json curl"

#SYSTEMD_SERVICE:${PN} = "smack_manager.service"

CXXFLAGS += "-std=c++17"

do_compile() {
    ${CXX} ${CXXFLAGS} -pthread -o smack_manager smackdyn.cpp
}

do_install() {
    # Install to /usr/bin/smack_manager/
    install -d ${D}${bindir}/smack_manager
    install -m 0755 smack_manager ${D}${bindir}/smack_manager/smack_manager
    install -m 0644 ${WORKDIR}/config.json ${D}${bindir}/smack_manager/config.json

    # Install systemd service
    #install -d ${D}${systemd_system_unitdir}
    #install -m 0644 ${WORKDIR}/smack_manager.service ${D}${systemd_system_unitdir}/smack_manager.service
}

FILES:${PN} += "${bindir}/smack_manager ${systemd_system_unitdir}/smack_manager.service"
do_package_qa[noexec] = "1"
