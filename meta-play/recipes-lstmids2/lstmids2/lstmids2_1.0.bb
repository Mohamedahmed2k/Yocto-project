DESCRIPTION = "SOME/IP IDS Python script"
LICENSE = "CLOSED"
SRC_URI = "file://ids.py \
           file://config.json \
           file://scaler_lstm9.pkl \
           file://time_series_lstm_ids_tuned_9.onnx"

S = "${WORKDIR}"

RDEPENDS:${PN} = "\
    python3-core \
    python3-threading \
    python3-json \
    python3-numpy \
    python3-scipy \
    python3-scapy \
    python3-joblib \
    python3-onnxruntime \
"

do_install() {
    install -d ${D}${bindir}
    install -m 0755 ${WORKDIR}/ids.py ${D}${bindir}/ids

    install -d ${D}/etc/ids
    install -m 0644 ${WORKDIR}/config.json ${D}/etc/ids/
    install -m 0644 ${WORKDIR}/scaler_lstm9.pkl ${D}/etc/ids/
    install -m 0644 ${WORKDIR}/time_series_lstm_ids_tuned_9.onnx ${D}/etc/ids/
}
