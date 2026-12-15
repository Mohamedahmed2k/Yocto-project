#include <iostream>
#include <vector>
#include <string>
#include <cstring>
#include <fstream>
#include <map>
#include <thread>
#include <iomanip>

#include <vsomeip/vsomeip.hpp>
#include <openssl/evp.h>
#include <oqs/oqs.h>
#include <crypto.hpp>

#define SERVICE_OBD_DATA   0x1234
#define SERVICE_IDS_1      0x2345
#define SERVICE_IDS_2      0x3456
#define SAMPLE_INSTANCE_ID 0x5678
#define SAMPLE_METHOD_ID   0x0421

std::shared_ptr<vsomeip::application> app;

// Optional: static shared secret (replace with Kyber later if desired)
const std::vector<unsigned char> sharedSecret(32, 0xA5); // 256-bit dummy key

class SecureSOMEIP {
private:
    Dilithium dilithium;
    KyberCrypto kyber;
    AESCrypto aes;

    std::vector<unsigned char> serverPublicKey, serverPrivateKey;
    std::map<std::string, std::string> last_saved_json;


public:
    SecureSOMEIP() {
        std::tie(serverPublicKey, serverPrivateKey) = dilithium.generateKeys();
        std::cout << "SERVER:  Dilithium keys generated.\n";
    }

    void on_message(const std::shared_ptr<vsomeip::message> &_request) {
    std::shared_ptr<vsomeip::payload> its_payload = _request->get_payload();
    vsomeip::length_t l = its_payload->get_length();
    std::vector<unsigned char> receivedData(its_payload->get_data(), its_payload->get_data() + l);

    std::cout << "SERVER:  Received secure message size: " << receivedData.size() << std::endl;

    size_t offset = 0;

    // Step 1: Extract client's public key length
    if (receivedData.size() < 4) {
        std::cerr << "SERVER:  Invalid message (too small for key length)\n";
        return;
    }

    uint32_t clientPkLen;
    std::memcpy(&clientPkLen, receivedData.data(), sizeof(clientPkLen));
    offset += 4;

    if (receivedData.size() < offset + clientPkLen) {
        std::cerr << "SERVER:  Invalid message (too small for public key)\n";
        return;
    }

    std::vector<unsigned char> clientPublicKey(receivedData.begin() + offset,
                                               receivedData.begin() + offset + clientPkLen);
    offset += clientPkLen;

    size_t sigLen = dilithium.getSignatureLength();
    if (receivedData.size() < offset + sigLen) {
        std::cerr << "SERVER:  Invalid message (too small for signature)\n";
        return;
    }

    size_t encryptedLen = receivedData.size() - offset - sigLen;

    std::vector<unsigned char> encryptedData(receivedData.begin() + offset,
                                             receivedData.begin() + offset + encryptedLen);
    offset += encryptedLen;

    std::vector<unsigned char> signature(receivedData.begin() + offset, receivedData.end());

    // Step 2: Verify signature
    bool isValid = dilithium.verify(encryptedData, signature, clientPublicKey);
    if (!isValid) {
        std::cerr << "SERVER:  Signature verification failed!\n";
        return;
    }

    std::cout << "SERVER:  Signature verified.\n";

    // Step 3: Decrypt message
    std::vector<unsigned char> decrypted = aes.decrypt(encryptedData, sharedSecret);
    std::string json_str(decrypted.begin(), decrypted.end());

    std::cout << "SERVER: 📄 Decrypted message:\n" << json_str << std::endl;

    // Step 3.5: Save decrypted JSON to appropriate file based on service ID
    std::map<vsomeip::service_t, std::string> service_to_file = {
        {SERVICE_OBD_DATA, "data/received_obd.json"},
        {SERVICE_IDS_1,    "data/received_ids1.json"},
        {SERVICE_IDS_2,    "data/received_ids2.json"}
    };

    vsomeip::service_t sid = _request->get_service();
    auto it = service_to_file.find(sid);
    if (it != service_to_file.end()) {
        const std::string &filename = it->second;
        if (last_saved_json[filename] != json_str) {
	// Ensure directory exists and handle file permission issues gracefully
	std::ofstream outfile(filename, std::ios::out | std::ios::trunc);
	if (!outfile.is_open()) {
	    std::cerr << "SERVER:  ERROR: Cannot open file [" << filename << "] for writing.\n";
	    std::cerr << "         Check file and directory permissions (e.g., chmod or chown).\n";
	    std::cerr << "         Try: sudo chown $USER:$USER " << filename << "\n";
	    return;
	}

	outfile << json_str;
	if (!outfile) {
	    std::cerr << "SERVER:  ERROR: Failed to write data to file [" << filename << "].\n";
	    outfile.close();
	    return;
	}

	outfile.close();
	last_saved_json[filename] = json_str;
	std::cout << "SERVER:  JSON successfully saved to " << filename << std::endl;

        } else {
            std::cout << "SERVER:  JSON content unchanged — not re-saved.\n";
        }
    } else {
        std::cerr << "SERVER:  Unknown service ID: 0x" << std::hex << sid << std::endl;
    }

    // Step 4: Create response
    std::string response = "Server received your secure JSON";
    std::vector<unsigned char> plaintext(response.begin(), response.end());
    std::vector<unsigned char> encryptedResponse = aes.encrypt(plaintext, sharedSecret);
    std::vector<unsigned char> responseSignature = dilithium.sign(encryptedResponse, serverPrivateKey);

    // Step 5: Pack response: [pk_len (4B)] + [pubkey] + [encrypted] + [signature]
    std::vector<unsigned char> fullPayload;
    uint32_t pkLen = serverPublicKey.size();
    fullPayload.insert(fullPayload.end(), reinterpret_cast<unsigned char*>(&pkLen),
                                         reinterpret_cast<unsigned char*>(&pkLen) + sizeof(pkLen));
    fullPayload.insert(fullPayload.end(), serverPublicKey.begin(), serverPublicKey.end());
    fullPayload.insert(fullPayload.end(), encryptedResponse.begin(), encryptedResponse.end());
    fullPayload.insert(fullPayload.end(), responseSignature.begin(), responseSignature.end());

    // Step 6: Send response over SOME/IP
    std::shared_ptr<vsomeip::message> its_response = vsomeip::runtime::get()->create_response(_request);
    std::shared_ptr<vsomeip::payload> response_payload = vsomeip::runtime::get()->create_payload();
    response_payload->set_data(fullPayload);
    its_response->set_payload(response_payload);
    app->send(its_response);

    std::cout << "SERVER:  Sent encrypted + signed response.\n";
}

};

int main() {
    app = vsomeip::runtime::get()->create_application("SECURE_SOMEIP_SERVER");
    if (!app->init()) {
        std::cerr << "SERVER:  Failed to initialize application\n";
        return 1;
    }

    SecureSOMEIP secure_service;

    app->register_message_handler(SERVICE_OBD_DATA, SAMPLE_INSTANCE_ID, SAMPLE_METHOD_ID,
        std::bind(&SecureSOMEIP::on_message, &secure_service, std::placeholders::_1));
    app->register_message_handler(SERVICE_IDS_1, SAMPLE_INSTANCE_ID, SAMPLE_METHOD_ID,
        std::bind(&SecureSOMEIP::on_message, &secure_service, std::placeholders::_1));
    app->register_message_handler(SERVICE_IDS_2, SAMPLE_INSTANCE_ID, SAMPLE_METHOD_ID,
        std::bind(&SecureSOMEIP::on_message, &secure_service, std::placeholders::_1));

    app->offer_service(SERVICE_OBD_DATA, SAMPLE_INSTANCE_ID);
    app->offer_service(SERVICE_IDS_1, SAMPLE_INSTANCE_ID);
    app->offer_service(SERVICE_IDS_2, SAMPLE_INSTANCE_ID);

    std::cout << "SERVER: Ready and offering services.\n";
    app->start();
}
