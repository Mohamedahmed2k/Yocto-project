# Recipe created by recipetool and modified

LICENSE = "MPL-2.0 & Unknown"
LIC_FILES_CHKSUM = "file://LICENSE;md5=815ca599c9df247a0c7f619bab123dad \
                    file://LICENSE_boost;md5=55a0dc970982f51bfe9b4c6ae0a68d1e"

SRC_URI = "git://github.com/COVESA/vsomeip.git;protocol=https;branch=maintain/3.1 \
           file://vsomeipd.service"

PV = "1.0+git${SRCPV}"
SRCREV = "98eab47b26fe2f4b3a8680b013a5f3c7c04c81ab"

S = "${WORKDIR}/git"

DEPENDS = "boost dlt-daemon systemd"

inherit cmake pkgconfig lib_package gitpkgv systemd

PREFERRED_VERSION_boost = "1.74.0"

# Remove unnecessary bin package
PACKAGES:remove = "${PN}-bin"

# Install paths
FILES:${PN} += "${bindir}/vsomeipd /usr/etc/vsomeip"
FILES:${PN}-dev += "${libdir}/cmake"

# Avoid QA error: installed vs shipped
# (these were previously not declared in FILES)
FILES:${PN} += "/usr/etc"

EXTRA_OECMAKE += "\
    -DENABLE_SIGNAL_HANDLING=1 \
    -DENABLE_VSOMEIPD=ON \
    -DENABLE_ROUTING_MANAGER=ON \
"

# Optional: remove inline visibility flag which caused expansion error
CXXFLAGS:remove = "-fvisibility-inlines-hidden"

do_install:append() {
    install -D -m 0644 ${WORKDIR}/vsomeipd.service ${D}${systemd_system_unitdir}/vsomeipd.service
}

SYSTEMD_SERVICE:${PN} = "vsomeipd.service"

BBCLASSEXTEND = "nativesdk"
