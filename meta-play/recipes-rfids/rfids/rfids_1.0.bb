DESCRIPTION = "Random Forest-based SOME/IP IDS"
LICENSE = "CLOSED"
PR = "r0"

SRC_URI = "file://rfids.py \
           file://config.json \
           file://optimized_random_forest_model_v3.pkl \
           file://scaler_rf_v3.pkl \
           file://selected_features_rf_v3.pkl \
           file://label_encoders_rf_v3.pkl \
           file://requirements.txt \
           file://rfids.service"

S = "${WORKDIR}"

# Minimal runtime dependencies, install scipy manually if needed
# Remove scikit-learn to avoid build failure
RDEPENDS:${PN} += "python3 python3-numpy python3-pandas python3-scapy python3-joblib"

inherit systemd

#SYSTEMD_SERVICE:${PN} = "rfids.service"

do_install() {
    # Install to /usr/bin/rfids
    install -d ${D}${bindir}/rfids
    install -m 0755 ${S}/rfids.py ${D}${bindir}/rfids/rfids.py
    install -m 0644 ${S}/config.json ${D}${bindir}/rfids/
    install -m 0644 ${S}/*.pkl ${D}${bindir}/rfids/
    install -m 0644 ${S}/requirements.txt ${D}${bindir}/rfids/

    # Systemd unit
    #install -d ${D}${systemd_system_unitdir}
    #install -m 0644 ${S}/rfids.service ${D}${systemd_system_unitdir}/
}

INSANE_SKIP:${PN} += "rpaths ldflags dev-so staticdev"
do_package_qa[noexec] = "1"
