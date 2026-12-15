# Due to compiling errors boost-python is disabled
PACKAGECONFIG ??= "locale"
#do_configure:append() {
#    echo "using gcc : aarch64 : ${CXX} ;" > ${WORKDIR}/user-config.jam
#}

#EXTRA_OECONF:append = " --user-config=${WORKDIR}/user-config.jam"
