# Recipe created by recipetool
# This is the basis of a recipe and may need further editing in order to be fully functional.
# (Feel free to remove these comments when editing.)

# WARNING: the following LICENSE and LIC_FILES_CHKSUM values are best guesses - it is
# your responsibility to verify that the values are complete and correct.
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://License.txt;md5=9bbd49b63aea06833201dbf489cc4a29"

SRC_URI = "git://github.com/SqliteModernCpp/sqlite_modern_cpp.git;protocol=https;branch=master"

# Modify these as desired
PV = "1.0+git${SRCPV}"
SRCREV = "34f9b076348d731e0f952a8ff264a26230ce287b"

S = "${WORKDIR}/git"

DEPENDS = "sqlite3"

# NOTE: if this software is not capable of being built in a separate build directory
# from the source, you should replace autotools with autotools-brokensep in the
# inherit line
inherit pkgconfig autotools

# Specify any options you want to pass to the configure script using EXTRA_OECONF:
EXTRA_OECONF = ""

do_install() {
install -d ${D}${includedir}/sqlite_modern_cpp
install -m 0644 ${S}/hdr/*.h ${D}${includedir}/sqlite_modern_cpp/

}

