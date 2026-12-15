SUMMARY = "SOME/IP Real-Time IDS using LSTM"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835c4115b6a2a9f8a1dc4da3c3b1381"

SRC_URI = "file://ids.py \
           file://time_series_lstm_ids_tuned_9.keras \
           file://scaler_lstm9.pkl \
           file://config.json \
           file://lstmids.service"

S = "${WORKDIR}"

# Minimal dependencies, skip scipy etc.
DEPENDS = "python3 python3-numpy python3-joblib python3-scapy "

# We don't use setuptools3 anymore since you're placing files manually
inherit systemd

#SYSTEMD_SERVICE:${PN} = "lstmids.service"

do_install() {
    install -d ${D}${bindir}/lstmids

    # Install everything into /usr/bin/lstmids/
    install -m 0755 ${S}/ids.py ${D}${bindir}/lstmids/ids.py
    install -m 0644 ${S}/time_series_lstm_ids_tuned_9.keras ${D}${bindir}/lstmids/
    install -m 0644 ${S}/scaler_lstm9.pkl ${D}${bindir}/lstmids/
    install -m 0644 ${S}/config.json ${D}${bindir}/lstmids/

    # Install systemd service
    #install -d ${D}${systemd_system_unitdir}
    #install -m 0644 ${S}/lstmids.service ${D}${systemd_system_unitdir}/
}

# Skip QA checks and missing recommended libs
INSANE_SKIP:${PN} += "rpaths ldflags dev-so staticdev"
do_package_qa[noexec] = "1"
