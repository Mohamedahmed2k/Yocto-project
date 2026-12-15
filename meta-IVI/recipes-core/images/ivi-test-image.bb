#1. include base image --->
#1/ poky.
#2. BSP.


require recipes-core/images/rpi-test-image.bb

#2. set of local variables.

SUMMARY="IVI Testing Image that include rpi func."
DISTRO ?= "infotainment"
IMAGE_INSTALL:append = " python3-capstone"

#3. IMAGE_INSTALL
IMAGE_INSTALL:append = " helloworld vsomeip openssh nano aws-iot-device-sdk-cpp-v2  iptables sshguard smack checksec firewallip bootloader cloudiot secureip smackdyn"
IMAGE_INSTALL:append = " python3-pip e2fsprogs e2fsprogs-resize2fs opkg lstmids rfids firmmal"
PACKAGE_CLASSES ?= "package_deb"
EXTRA_IMAGE_FEATURES = "debug-tweaks package-management"
IMAGE_INSTALL += "packagegroup-core-buildessential"
IMAGE_INSTALL += "apt dpkg gnupg curl wget ca-certificates make gcc python3-dev"

IMAGE_INSTALL:append = " attr apt git dpkg  gnupg"
PACKAGE_CLASSES = "package_deb"
IMAGE_INSTALL:append = " \
  kernel-module-usbserial \
  kernel-module-ftdi-sio \
  kernel-module-pl2303 \
  kernel-module-ch341 \
"


APPEND += " security=smack smackfs.mount=1 "
# RT-Linux

#IMAGE_FEATURES += "tools-debug dbg-pkgs ssh-server-openssh"
#ENABLE_UART = "1"
#PREFERRED_PROVIDER_virtual/kernel = "linux-yocto-rt"
#PREFERRED_VERSION_linux-yocto-rt = "5.15%"
#KERNEL_FEATURES += "cfg/enable-rt"




# Enable High-Resolution Timers
#EXTRA_OECONF += "CONFIG_HIGH_RES_TIMERS=y"

# Optimize Networking for Low Latency
IMAGE_INSTALL:append = " iproute2   ethtool"
#KERNEL_MODULE_AUTOLOAD += " sch_fq sch_cake"

# Improve CPU Scheduling for RT Tasks
#IMAGE_INSTALL:append = " rt-tests"

#IMAGE_FEATURES:append=" debug-tweaks"

#
#

#IMAGE_ROOTFS_SIZE = "1024000"
#IMAGE_INSTALL:remove += "trace-cmd latencytop perf"




# secure boot

# Use U-Boot as the bootloader
#ENABLE_UART = "1"
#RPI_USE_U_BOOT = "1"
#PREFERRED_PROVIDER_virtual/bootloader = "u-boot"

# Use a signed FIT image with ECC
#KERNEL_CLASSES += "kernel-fitimage"
#UBOOT_SIGN_ENABLE = "1"




#EXTRA_OEMAKE += "CONFIG_SECURE_BOOT=y"
#EXTRA_OEMAKE += "CONFIG_FIT_SIGNATURE=y"
#EXTRA_OEMAKE += "CONFIG_ECDSA=y"
#UBOOT_SIGN_KEY = "/home/mohamed/yocto/poky/keys/ecc-private-key.pem"



# Distibution Information.
DISTRO="infotainment"
DISTRO_NAME="OBD-with-LLM-Infotainment"
DISTRO_VERSION="1.0"

MAINTAINER="mohamedabdalaziem8@gmail.com"


# SDK Information.
SDK_VENDOR = "-SDK"
SDK_VERSION = "${@d.getVar('DISTRO_VERSION').replace('snapshot-${METADATA_REVISION}', 'snapshot')}"
SDK_VERSION[vardepvalue] = "${SDK_VERSION}"

SDK_NAME = "${DISTRO}-${TCLIBC}-${SDKMACHINE}-${IMAGE_BASENAME}-${TUNE_PKGARCH}-${MACHINE}"
# Installation path --> can be changed to ${HOME}-${DISTRO}-${SDK_VERSION}
SDKPATHINSTALL = "/opt/${DISTRO}/${SDK_VERSION}"

# Disribution Feature --> NOTE: used to add customize package (for package usage).

# infotainment --> INFOTAINMENT

INFOTAINMENT_DEFAULT_DISTRO_FEATURES = "largefile  ptest  bluez5 bluetooth wifi smack integrity security"
INFOTAINMENT_DEFAULT_EXTRA_RDEPENDS = "packagegroup-core-boot"
INFOTAINMENT_DEFAULT_EXTRA_RRECOMMENDS = "kernel-module-af-packet"


# TODO: to be org.

DISTRO_FEATURES ?= "${DISTRO_FEATURES_DEFAULT} ${INFOTAINMENT_DEFAULT_DISTRO_FEATURES} "
#userland

require conf/distro/include/systemd.inc

# prefered version for packages.
PREFERRED_VERSION_linux-yocto ?= "5.15%"
PREFERRED_VERSION_linux-yocto-rt ?= "5.15%"

PACKAGE_CLASSES = "package_deb"
PACKAGE_FEED_URIS = "http://192.168.1.13:5678"
EXTRA_IMAGE_FEATURES += " package-management "
# Build System configuration.

LOCALCONF_VERSION="2"

# add poky sanity bbclass
INHERIT += "poky-sanity"
