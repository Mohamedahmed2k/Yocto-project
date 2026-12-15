# Recipe created by recipetool
# This is the basis of a recipe and may need further editing in order to be fully functional.
# (Feel free to remove these comments when editing.)

SUMMARY = "![](doc/logo/rapidjson.png)"
HOMEPAGE = "https://github.com/Tencent/rapidjson#readme"
# WARNING: the following LICENSE and LIC_FILES_CHKSUM values are best guesses - it is
# your responsibility to verify that the values are complete and correct.
#
# The following license files were not able to be identified and are
# represented as "Unknown" below, you will need to check them yourself:
#   contrib/natvis/LICENSE
#   license.txt
#   thirdparty/gtest/LICENSE
#   thirdparty/gtest/googlemock/LICENSE
#   thirdparty/gtest/googlemock/scripts/generator/LICENSE
#   thirdparty/gtest/googletest/LICENSE
#
# NOTE: multiple licenses have been detected; they have been separated with &
# in the LICENSE value for now since it is a reasonable assumption that all
# of the licenses apply. If instead there is a choice between the multiple
# licenses then you should change the value to separate the licenses with |
# instead of &. If there is any doubt, check the accompanying documentation
# to determine which situation is applicable.
LICENSE = "MIT & Unknown"
LIC_FILES_CHKSUM = "file://bin/jsonschema/LICENSE;md5=9d4de43111d33570c8fe49b4cb0e01af \
                    file://contrib/natvis/LICENSE;md5=ec259ab094c66e4776e1da8b023540e0 \
                    file://license.txt;md5=ba04aa8f65de1396a7e59d1d746c2125 \
                    file://thirdparty/gtest/LICENSE;md5=cbbd27594afd089daa160d3a16dd515a \
                    file://thirdparty/gtest/googlemock/LICENSE;md5=cbbd27594afd089daa160d3a16dd515a \
                    file://thirdparty/gtest/googlemock/scripts/generator/LICENSE;md5=2c0b90db7465231447cf2dd2e8163333 \
                    file://thirdparty/gtest/googletest/LICENSE;md5=cbbd27594afd089daa160d3a16dd515a"

SRC_URI = " \
    gitsm://github.com/Tencent/rapidjson.git;protocol=https;branch=master \
    "

# Modify these as desired
PV = "1.0+git${SRCPV}"
SRCREV = "7c73dd7de7c4f14379b781418c6e947ad464c818"

S = "${WORKDIR}/git"

inherit npm

LICENSE:${PN} = "MIT & Unknown"
