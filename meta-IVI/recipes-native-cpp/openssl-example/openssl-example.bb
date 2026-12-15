DESCRIPTION = "A simple C++ program using OpenSSL"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = ""

SRC_URI = "file://openssl.cpp"

S = "${WORKDIR}"

DEPENDS = "openssl-native openssl"

EXTRA_OEMAKE = "-Wl,--hash-style=gnu"

do_compile() {
    ${CXX} ${CXXFLAGS} ${LDFLAGS} -o my_program ${S}/openssl.cpp -lssl -lcrypto
}

do_install() {
    install -d ${D}${bindir}
    install -m 0755 my_program ${D}${bindir}
}

FILES_${PN} = "${bindir}/my_program"
