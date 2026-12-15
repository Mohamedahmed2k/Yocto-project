# Recipe created by recipetool
# This is the basis of a recipe and may need further editing in order to be fully functional.
# (Feel free to remove these comments when editing.)

# Unable to find any files that looked like license statements. Check the accompanying
# documentation and source headers and set LICENSE and LIC_FILES_CHKSUM accordingly.
#
# NOTE: LICENSE is being set to "CLOSED" to allow you to at least start building - if
# this is not accurate with respect to the licensing of the software being built (it
# will not be in most cases) you must specify the correct value before using this
# recipe for anything other than initial testing/development!
LICENSE = "CLOSED"
LIC_FILES_CHKSUM = ""

SRC_URI = "git://github.com/abdalaziem/client.git;protocol=https;branch=main"

# Modify these as desired
PV = "1.0+git${SRCPV}"
SRCREV = "96f4b040403b5b429e5f88c5daab6266a8a29995"
# Dependencies
DEPENDS = "vsomeip boost"

# Inherit CMake for building
inherit cmake pkgconfig

# Set CMake build paths
OECMAKE_SOURCEPATH = "${S}"
OECMAKE_BUILDPATH = "${S}/build"

do_install() {
    # Install the SOME/IP client binary
    install -d ${D}${bindir}
    install -m 0755 ${S}/build/client ${D}${bindir}

    # Install SOME/IP configuration
    install -d ${D}${sysconfdir}/client
    install -m 0644 ${S}/config/vsomeip.json ${D}${sysconfdir}/client/

    # Install the startup script
    install -d ${D}${bindir}
    install -m 0755 ${S}/start.sh ${D}${bindir}/start-client.sh
}

# Ensure these files are included in the final package
FILES_${PN} += "${bindir} ${sysconfdir}/client"
RDEPENDS_${PN} += "vsomeip boost"
