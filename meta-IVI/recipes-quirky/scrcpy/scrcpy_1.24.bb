# meta-my-layer/recipes-quirky/scrcpy/scrcpy_1.24.bb

SUMMARY = "Display and control your Android device"
HOMEPAGE = "https://github.com/Genymobile/scrcpy"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=b9bd894f552781161655c6580e458989"

SRC_URI = "https://github.com/Genymobile/scrcpy/archive/refs/tags/v1.24.tar.gz \
           file://scrcpy-server-v1.24"

# Add the correct checksum for the tarball
SRC_URI[sha256sum] = "e3054ad453ac577b941f8df0eabc94e842affc6e1d10ba8d21cededfa2eacc73"

# Use a valid commit hash for the tag if necessary
SRCREV = "1f8a0c9e1f3b8cfd6ae7cb8e16d5ff589d95e4c8"

DEPENDS = "android-tools ffmpeg libsdl2 libusb1 libx11 libxml2"

inherit meson pkgconfig gettext

EXTRA_OEMESON += " \
  --buildtype=release \
  -Db_lto=true \
  -Dprebuilt_server=${WORKDIR}/scrcpy-server-v1.24 \
"

FILES_${PN} += "/usr/share/icons /usr/share/zsh /usr/share/bash-completion"

do_install:append() {
    rm -rf ${D}${datadir}/icons
    rm -rf ${D}${datadir}/zsh
    rm -rf ${D}${datadir}/bash-completion
}
