SUMMARY = "Open Quantum Safe liboqs library"
HOMEPAGE = "https://openquantumsafe.org/"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=3e3e68d6b1ff73de005fbacfa7c9b84c"

SRC_URI = "git://github.com/open-quantum-safe/liboqs.git;protocol=https;branch=main"
SRCREV = "5ddfb23ac7c5148e711bdd877c8a21459bb64df6"

S = "${WORKDIR}/git"

DEPENDS = "openssl"

inherit cmake pkgconfig

EXTRA_OECMAKE += "\
    -DOQS_PERMIT_UNSUPPORTED_ARCHITECTURE=ON \
    -DBUILD_SHARED_LIBS=ON \
    -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
"

# Optional: Remove tests and benchmarking to reduce build size
EXTRA_OECMAKE += "\
    -DOQS_BUILD_TESTS=OFF \
    -DOQS_BUILD_KAT=OFF \
    -DOQS_BUILD_BENCHMARKS=OFF \
"

