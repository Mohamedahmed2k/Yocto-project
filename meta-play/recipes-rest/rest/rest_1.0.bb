# Recipe created by recipetool
# This is the basis of a recipe and may need further editing in order to be fully functional.
# (Feel free to remove these comments when editing.)

# WARNING: the following LICENSE and LIC_FILES_CHKSUM values are best guesses - it is
# your responsibility to verify that the values are complete and correct.
#
# The following license files were not able to be identified and are
# represented as "Unknown" below, you will need to check them yourself:
#   Release/libs/websocketpp/COPYING
#   Release/tests/common/UnitTestpp/COPYING
#   license.txt
#   vcpkg/LICENSE.txt
#   vcpkg/ports/7zip/License.txt
#   vcpkg/ports/7zip/unRarLicense.txt
#   vcpkg/ports/ampl-asl/copyright
#   vcpkg/ports/angelscript/LICENSE
#   vcpkg/ports/argh/remove_unnamespaced_license_file.patch
#   vcpkg/ports/bento4/LICENSE
#   vcpkg/ports/bustache/LICENSE
#   vcpkg/ports/cspice/License.txt
#   vcpkg/ports/discord-game-sdk/copyright
#   vcpkg/ports/ffnvcodec/copyright
#   vcpkg/ports/gettimeofday/LICENSE
#   vcpkg/ports/glslang/copyright
#   vcpkg/ports/hungarian/LICENSE.txt
#   vcpkg/ports/irrlicht/LICENSE.txt
#   vcpkg/ports/libssh2/LICENSE
#   vcpkg/ports/libstemmer/LICENSE
#   vcpkg/ports/loguru/copyright
#   vcpkg/ports/mmx/copyright
#   vcpkg/ports/monkeys-audio/license
#   vcpkg/ports/pdcurses/LICENSE
#   vcpkg/ports/pqp/LICENSE
#   vcpkg/ports/rtaudio/LICENSE
#   vcpkg/ports/sigslot/LICENSE
#   vcpkg/ports/soil/LICENSE
#   vcpkg/ports/tensorflow-common/LICENSE.txt
#   vcpkg/ports/tinyexr/copyright
#   vcpkg/ports/tinyxml/License.txt
#   vcpkg/ports/vulkan/LICENSE.txt
#   vcpkg/ports/z3/LICENSE
#   vcpkg/ports/zlib/LICENSE
#   vcpkg/scripts/Generate-SpdxLicenseList.ps1
#   vcpkg/toolsrc/src/vcpkg/spdx-licenses.inc
#
# NOTE: multiple licenses have been detected; they have been separated with &
# in the LICENSE value for now since it is a reasonable assumption that all
# of the licenses apply. If instead there is a choice between the multiple
# licenses then you should change the value to separate the licenses with |
# instead of &. If there is any doubt, check the accompanying documentation
# to determine which situation is applicable.
LICENSE = "LGPL-2.1-only & MIT & Unknown"
LIC_FILES_CHKSUM = "file://Release/libs/websocketpp/COPYING;md5=4d168d763c111f4ffc62249870e4e0ea \
                    file://Release/tests/common/UnitTestpp/COPYING;md5=593114e890395022b5fc7f59b536c731 \
                    file://license.txt;md5=a2e15b954769218ff912468eecd6a02f \
                    file://vcpkg/LICENSE.txt;md5=8ddf87decfe9df82c148425875d505bc \
                    file://vcpkg/ports/7zip/License.txt;md5=a3bef28bdcba7c0bdb3b045a1b19d4ca \
                    file://vcpkg/ports/7zip/unRarLicense.txt;md5=9c87ddde469ef94aed153b0951d088de \
                    file://vcpkg/ports/ampl-asl/copyright;md5=57de316352969c501f60a43cae2aa827 \
                    file://vcpkg/ports/angelscript/LICENSE;md5=52ac54fb1e0c4facfba9d07dc15f2795 \
                    file://vcpkg/ports/argh/remove_unnamespaced_license_file.patch;md5=e529735daab5cd351ed88a3d4520a22a \
                    file://vcpkg/ports/atkmm/COPYING;md5=2d5025d4aa3495befef8f17206a5b0a1 \
                    file://vcpkg/ports/bento4/LICENSE;md5=123c205cdb1cd04650319828f346c3c1 \
                    file://vcpkg/ports/bustache/LICENSE;md5=aabce27d48c5b3beac1325fb08e2ca30 \
                    file://vcpkg/ports/cspice/License.txt;md5=50f2f6f6dd9615b543afd74e70684906 \
                    file://vcpkg/ports/discord-game-sdk/copyright;md5=b32af1755bf0cd07db0fea7c7788ad5d \
                    file://vcpkg/ports/exprtk/copyright;md5=8a39b3d3f63ffda3561510d2a3fad8ae \
                    file://vcpkg/ports/ffnvcodec/LICENSE.txt;md5=f09ab57d71b632b3d6591ba7b2fc43be \
                    file://vcpkg/ports/ffnvcodec/copyright;md5=aa00836f4c18723d43eb7cef20d197d9 \
                    file://vcpkg/ports/gettimeofday/LICENSE;md5=b5a5a0ef2f34a33635ed3e7b023ae7a8 \
                    file://vcpkg/ports/glslang/copyright;md5=7b85566af7d5c742df2cf5436d67b213 \
                    file://vcpkg/ports/gtkmm/COPYING;md5=4fbd65380cdd255951079008b364516c \
                    file://vcpkg/ports/hungarian/LICENSE.txt;md5=e0665d53596e2046e4b662791d67abe7 \
                    file://vcpkg/ports/irrlicht/LICENSE.txt;md5=41ad09783e043bd07e359ad361b6baf0 \
                    file://vcpkg/ports/libmesh/copyright;md5=f09ab57d71b632b3d6591ba7b2fc43be \
                    file://vcpkg/ports/libssh2/LICENSE;md5=e835e799ceb0b52c435555f11f7f0628 \
                    file://vcpkg/ports/libstemmer/LICENSE;md5=b4c62f1667f94a20481b433f689cf19c \
                    file://vcpkg/ports/loguru/copyright;md5=3ba2269872d65291a5252e42c29791dd \
                    file://vcpkg/ports/lua/COPYRIGHT;md5=c14f56d4ab1b03d38ad0c1d17782be46 \
                    file://vcpkg/ports/mmx/copyright;md5=7d6741f6ee849717fe99e76610c4641e \
                    file://vcpkg/ports/monkeys-audio/license;md5=b64cbef4d52dcbb4b383182276bcca1c \
                    file://vcpkg/ports/pangomm/COPYING;md5=d8045f3b8f929c1cb29a1e3fd737b499 \
                    file://vcpkg/ports/pdcurses/LICENSE;md5=b898328b0a0f5079c5ffa361e696483b \
                    file://vcpkg/ports/pqp/LICENSE;md5=1d2a93dcca186c75bea16565f8b87c39 \
                    file://vcpkg/ports/rtaudio/LICENSE;md5=ab4bfff86d88ea120724b62ad3838d22 \
                    file://vcpkg/ports/sigslot/LICENSE;md5=e4ded3bf6b28e07585dd85b95dceaf1e \
                    file://vcpkg/ports/soil/LICENSE;md5=7d13b94181c0f09ec06f82ba825b3951 \
                    file://vcpkg/ports/soil2/LICENSE;md5=c3dc90afc6d16318052fe3ec32ed8ad5 \
                    file://vcpkg/ports/strtk/copyright;md5=ad8f85b53e7d35c5d8ba9b343b0c376b \
                    file://vcpkg/ports/tensorflow-common/LICENSE.txt;md5=8ddf87decfe9df82c148425875d505bc \
                    file://vcpkg/ports/tinyexr/copyright;md5=75bb3de78348763ca315002adb59075b \
                    file://vcpkg/ports/tinyxml/License.txt;md5=b8a2217abb29bfac938ef20db490cb20 \
                    file://vcpkg/ports/vulkan/LICENSE.txt;md5=7778b1b3662e3d7793e34734bfa4e200 \
                    file://vcpkg/ports/z3/LICENSE;md5=5f03ad1486a2e4ce71200ce0f9721557 \
                    file://vcpkg/ports/zlib/LICENSE;md5=811e6bd1c80c45394e3dda849dce07cb \
                    file://vcpkg/scripts/Generate-SpdxLicenseList.ps1;md5=428da532d7bb44df7846f14eab8aae71 \
                    file://vcpkg/toolsrc/src/vcpkg/spdx-licenses.inc;md5=afb15bb4cbd4d290f375dbd1665be7b2"

SRC_URI = "gitsm://github.com/microsoft/cpprestsdk.git;protocol=https;branch=master"

# Modify these as desired
PV = "1.0+git${SRCPV}"
SRCREV = "411a109150b270f23c8c97fa4ec9a0a4a98cdecf"

S = "${WORKDIR}/git"

# NOTE: unable to map the following CMake package dependencies: unofficial-brotli winhttppal WEBSOCKETPP
# NOTE: the following library dependencies are unknown, ignoring: libz Security CoreFoundation
#       (this is based on recipes that have previously been built and packaged)
DEPENDS = "zlib boost brotli openssl"

inherit cmake pkgconfig




# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE = ""


# Compiler flags to avoid specific warnings
CFLAGS += "-Wno-format"
CXXFLAGS += "-Wno-format"

EXTRA_OECMAKE = "-DCMAKE_BUILD_TYPE=Release"

# Add QA warning fixes
INSANE_SKIP_${PN} += "already-stripped"

