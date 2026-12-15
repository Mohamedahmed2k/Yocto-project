SUMMARY = "Capstone disassembly framework (native)"
DESCRIPTION = "Lightweight multi-platform, multi-architecture disassembly framework"
HOMEPAGE = "https://www.capstone-engine.org/"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE.TXT;md5=1cfbff4f40612b0144e498a47c91499c"

SRC_URI = "https://github.com/aquynh/capstone/archive/5.0.6.tar.gz;downloadfilename=capstone-5.0.6.tar.gz"
SRC_URI[sha256sum] = "240ebc834c51aae41ca9215d3190cc372fd132b9c5c8aa2d5f19ca0c325e28f9"


S = "${WORKDIR}/capstone-5.0.6"

inherit cmake

EXTRA_OECMAKE += "-DCAPSTONE_BUILD_TESTS=OFF"

BBCLASSEXTEND = "native"

