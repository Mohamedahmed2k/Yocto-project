SUMMARY = "LSTM1 Application"
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = ""

SRC_URI = "git://github.com/Ayatelzook/chatbot-project.git;branch=master"
SRCREV = "9c1a07a4185d7c4d0149e167ac7cf831c99624c9"

PV = "1+git${SRCPV}"

DEPENDS += "python3-pip-native python3-setuptools-native "
RDEPENDS:${PN} += "python3 "

S = "${WORKDIR}/git"

do_compile() {
}

do_install () {
    # Install tensorflow via Yocto package management
    # You might need to include it in the dependencies section
    # DEPENDS += "python3-tensorflow"

    # Ensure the target directories exist
    install -d ${D}${bindir}  # For executable files
    install -d ${D}${sysconfdir}/chatbot/model  # For model files
    install -d ${D}${sysconfdir}/chatbot/vectorizer  # For vectorizer files
    install -d ${D}${sysconfdir}/chatbot/label_encoder  # For label encoder files
    install -d ${D}${sysconfdir}/chatbot  # For intents.json

    # Install the LSTM Python script
    install -m 755 ${S}/scripts/LSTM.py ${D}${bindir}/LSTM.py

    # Install model files
    install -m 644 ${S}/model/chatbot_model_LSTM.keras ${D}${sysconfdir}/chatbot/model/chatbot_model_LSTM.keras
    install -m 644 ${S}/vectorizer/vectorizer_LSTM.pkl ${D}${sysconfdir}/chatbot/vectorizer/vectorizer_LSTM.pkl
    install -m 644 ${S}/label_encoder/label_encoder_LSTM.pkl ${D}${sysconfdir}/chatbot/label_encoder/label_encoder_LSTM.pkl

    # Install the training data (intents.json)
    install -m 644 ${S}/intents/intents.json ${D}${sysconfdir}/chatbot/intents.json
}

