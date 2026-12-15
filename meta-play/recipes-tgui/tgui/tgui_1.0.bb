DESCRIPTION = "A Python Text-to-Speech library"
SECTION = "devel/python"
LICENSE = "MIT"
SRC_URI[MD5] = "7704fddeec258b64380f9ff6116f2482"

SRC_URI = "https://files.pythonhosted.org/packages/94/df/e1584757c736c4fba09a3fb4f22fe625cc3367b06c6ece221e4b8c1e3023/pyttsx3-2.98-py3-none-any.whl"

inherit pypi setuptools3

DEPENDS = "python3 espeak"
RDEPENDS:${PN} = "python3 espeak"
