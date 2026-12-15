# onnx_git.bb
SUMMARY = "Open Neural Network Exchange (ONNX)"
HOMEPAGE = "https://onnx.ai/"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=5b0500c55f6e1e1a01e3dd2f1c6aab60"

SRC_URI = "git://github.com/onnx/onnx.git;branch=main;protocol=https"
SRCREV = "HEAD"

S = "${WORKDIR}/git"

inherit setuptools3 python3native

DEPENDS += "protobuf python3-numpy python3-typing-extensions python3-six"

do_configure() {
    :
}

do_compile() {
    python3 setup.py build
}

do_install() {
    python3 setup.py install --root=${D} --prefix=${prefix}
}

