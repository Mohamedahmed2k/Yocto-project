SUMMARY = "Secure SOME/IP Server with PQC"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835c4115b6a2a9f8a1dc4da3c3b1381"

SRC_URI = "file://server.cpp \
           file://CMakeLists.txt \
           file://start.sh \
           file://include/crypto.hpp \
           file://config/vsomeip.json \
           file://data/received_obd.json \
           file://data/received_ids1.json \
           file://data/received_ids2.json \
           "

S = "${WORKDIR}"
B = "${S}/build"

DEPENDS = "vsomeip liboqs openssl boost"
RDEPENDS:${PN} += "vsomeip boost openssl liboqs"

inherit cmake

INSANE_SKIP:${PN} += "ldflags rpaths staticdev"

do_install() {
    install -d ${D}${bindir}/secure_server

    # Install built binary
    install -m 0755 ${B}/server ${D}${bindir}/secure_server/server

    # Install script
    install -m 0755 ${S}/start.sh ${D}${bindir}/secure_server/start.sh

    # Install config
    install -m 0644 ${S}/config/vsomeip.json ${D}${bindir}/secure_server/vsomeip.json

    # Install data files
    install -d ${D}${bindir}/secure_server/data
    install -m 0644 ${S}/data/received_obd.json ${D}${bindir}/secure_server/data/received_obd.json
    install -m 0644 ${S}/data/received_ids1.json ${D}${bindir}/secure_server/data/received_ids1.json
    install -m 0644 ${S}/data/received_ids2.json ${D}${bindir}/secure_server/data/received_ids2.json
}

do_install:append() {
    # Copy runtime libraries your binary depends on (adjust as needed)
    cp -v $(ldd ${B}/server | awk '{if ($(NF-1) == "=>") print $NF}' | grep -E "/usr/lib|/lib") ${D}${bindir}/secure_server/ || true
}


do_package_qa[noexec] = "1"
