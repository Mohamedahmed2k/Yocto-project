DESCRIPTION = "Firmware Malware Detection Tool"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835c6c6f5d68e3d0f643e1fb62ed3f2"

SRC_URI = "file://detector_rpi.py \
           file://malware_detector_model.pkl \
           file://label_encoder.pkl \
           file://features.csv \
           file://run.sh \
           file://firmware-detector.service"

S = "${WORKDIR}"

inherit python3native python3targetconfig systemd

DEPENDS += "python3 python3-capstone"
RDEPENDS:${PN} += "python3 python3-numpy python3-pandas python3-scapy python3-joblib "
RDEPENDS:${PN} += "python3-capstone"


# Systemd integration
#SYSTEMD_SERVICE:${PN} = "firmware-detector.service"

# Installation base path
INSTALL_DIR = "${bindir}/firmware_detector"

do_install() {
    # Create install directory
    install -d ${D}${INSTALL_DIR}

    # Copy scripts and model files
    install -m 0755 ${WORKDIR}/detector_rpi.py ${D}${INSTALL_DIR}/
    install -m 0644 ${WORKDIR}/malware_detector_model.pkl ${D}${INSTALL_DIR}/
    install -m 0644 ${WORKDIR}/label_encoder.pkl ${D}${INSTALL_DIR}/
    install -m 0644 ${WORKDIR}/features.csv ${D}${INSTALL_DIR}/
    install -m 0755 ${WORKDIR}/run.sh ${D}${INSTALL_DIR}/

    # Install systemd service unit
    #install -d ${D}${systemd_system_unitdir}
    #install -m 0644 ${WORKDIR}/firmware-detector.service ${D}${systemd_system_unitdir}/
}

FILES:${PN} += "${INSTALL_DIR} ${systemd_system_unitdir}/firmware-detector.service"

# Skip common QA issues
INSANE_SKIP:${PN} += "installed-vs-shipped rpaths dev-so staticdev"
do_package_qa[noexec] = "1"


