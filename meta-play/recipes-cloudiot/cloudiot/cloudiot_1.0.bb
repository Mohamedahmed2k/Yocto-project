DESCRIPTION = "AWS IoT Car MQTT client"
LICENSE = "CLOSED"

SRC_URI = " \
    file://cloudiot.service \
    file://payload_list.txt \
    file://BoatLoader \
    file://LSM \
    file://Network \
    file://OBD \
    file://SomeIP_1 \
    file://SomeIP_2 \
"

S = "${WORKDIR}"

DEPENDS = "aws-crt-cpp nlohmann-json aws-c-common"

inherit systemd

do_configure() {
    :
}

do_compile() {
    for dir in BoatLoader LSM Network OBD SomeIP_1 SomeIP_2; do
        srcfile=$(find ${WORKDIR}/$dir -name "*.cpp")
        binname=$(basename $srcfile .cpp)_Publish
        ${CXX} $srcfile -o $dir/$binname \
            -I${STAGING_INCDIR} -L${STAGING_LIBDIR} \
            -laws-crt-cpp -laws-c-common -pthread
    done
}

do_install() {
    install -d ${D}${bindir}/cloudiot

    for dir in BoatLoader LSM Network OBD SomeIP_1 SomeIP_2; do
        install -d ${D}${bindir}/cloudiot/$dir

        # Install compiled binary
        binname=$(basename $(find ${WORKDIR}/$dir -name "*.cpp") .cpp)_Publish
        install -m 0755 $dir/$binname ${D}${bindir}/cloudiot/$dir/

        # Install .json
        install -m 0644 ${WORKDIR}/$dir/*.json ${D}${bindir}/cloudiot/$dir/ 2>/dev/null || true

        # Install cert/key/pem files
        for ext in \
            AmazonRootCA1.pem \
            AmazonRootCA3.pem \
            certificate.pem.crt \
            private.pem.key \
            public.pem.key; do
            install -m 0644 ${WORKDIR}/$dir/$ext ${D}${bindir}/cloudiot/$dir/ 2>/dev/null || true
        done
    done

    # Install payload list
    install -m 0644 ${WORKDIR}/payload_list.txt ${D}${bindir}/cloudiot/

    # Optional: Systemd service (commented)
    # install -d ${D}${systemd_system_unitdir}
    # install -m 0644 ${WORKDIR}/cloudiot.service ${D}${systemd_system_unitdir}/
}

do_package_qa[noexec] = "1"

LICENSE = "CLOSED"
