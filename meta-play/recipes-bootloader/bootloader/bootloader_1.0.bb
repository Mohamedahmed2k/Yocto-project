SUMMARY = "My Python app using pyserial and pycryptodome"
LICENSE = "CLOSED"
SRC_URI = "file://bootloader.py"

DEPENDS = "python3-pyserial python3-pycryptodome"
RDEPENDS:${PN} = "python3-core python3-pyserial python3-pycryptodome"

S = "${WORKDIR}"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${S}/bootloader.py ${D}${bindir}/bootloader.py
}
