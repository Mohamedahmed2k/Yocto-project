#include <iostream>
#include <vector>
#include <stdexcept>
#include <algorithm>
#include <string>
#include <openssl/evp.h>
#include <oqs/oqs.h>
#include <cstring>
#include <sys/socket.h>
#include <netinet/in.h>
#include <unistd.h>
#include <arpa/inet.h>


class Dilithium {
    public:
        Dilithium() {
            std::cout << "Initializing Dilithium signature scheme..." << std::endl;
            signatureScheme = OQS_SIG_new(OQS_SIG_alg_dilithium_2);
            if (!signatureScheme) throw std::runtime_error("Failed to initialize Dilithium signature scheme");
            std::cout << "Dilithium signature scheme initialized." << std::endl;
        }
    
        ~Dilithium() {
            if (signatureScheme) OQS_SIG_free(signatureScheme);
        }
    
        // ✅ Public Getter for signature length
        size_t getSignatureLength() const {
            return signatureScheme->length_signature;
        }
    
        std::pair<std::vector<unsigned char>, std::vector<unsigned char>> generateKeys() const {
            std::cout << "Generating keys..." << std::endl;
            std::vector<unsigned char> publicKey(signatureScheme->length_public_key);
            std::vector<unsigned char> privateKey(signatureScheme->length_secret_key);
    
            if (OQS_SIG_keypair(signatureScheme, publicKey.data(), privateKey.data()) != OQS_SUCCESS) {
                throw std::runtime_error("Key pair generation failed");
            }
    
            return {publicKey, privateKey};
        }
    
        std::vector<unsigned char> sign(const std::vector<unsigned char>& message, const std::vector<unsigned char>& privateKey) const {
            std::vector<unsigned char> signature(signatureScheme->length_signature);
    
            size_t signature_len = signatureScheme->length_signature;
            if (OQS_SIG_sign(signatureScheme, signature.data(), &signature_len, message.data(), message.size(), privateKey.data()) != OQS_SUCCESS) {
                throw std::runtime_error("Signing failed");
            }
    
            signature.resize(signature_len);
            return signature;
        }
    
        bool verify(const std::vector<unsigned char>& message, const std::vector<unsigned char>& signature, const std::vector<unsigned char>& publicKey) const {
            return OQS_SIG_verify(signatureScheme, message.data(), message.size(), signature.data(), signature.size(), publicKey.data()) == OQS_SUCCESS;
        }
    
    private:
        OQS_SIG* signatureScheme;
    };
    

class AESCrypto {
public:
    static std::vector<unsigned char> encrypt(const std::vector<unsigned char>& plaintext, const std::vector<unsigned char>& key) {
        EVP_CIPHER_CTX* ctx = EVP_CIPHER_CTX_new();
        if (!ctx) throw std::runtime_error("Failed to create EVP_CIPHER_CTX");

        std::vector<unsigned char> ciphertext(plaintext.size() + EVP_MAX_BLOCK_LENGTH);
        std::vector<unsigned char> iv(16, 0x00);
        int len;

        if (EVP_EncryptInit_ex(ctx, EVP_aes_128_ctr(), nullptr, key.data(), iv.data()) != 1)
            throw std::runtime_error("Failed to initialize AES encryption");

        if (EVP_EncryptUpdate(ctx, ciphertext.data(), &len, plaintext.data(), plaintext.size()) != 1)
            throw std::runtime_error("Failed to encrypt data");
        int ciphertextLen = len;

        if (EVP_EncryptFinal_ex(ctx, ciphertext.data() + len, &len) != 1)
            throw std::runtime_error("Failed to finalize AES encryption");

        ciphertextLen += len;
        ciphertext.resize(ciphertextLen);
        EVP_CIPHER_CTX_free(ctx);
        return ciphertext;
    }

    static std::vector<unsigned char> decrypt(const std::vector<unsigned char>& ciphertext, const std::vector<unsigned char>& key) {
        EVP_CIPHER_CTX* ctx = EVP_CIPHER_CTX_new();
        if (!ctx) throw std::runtime_error("Failed to create EVP_CIPHER_CTX");

        std::vector<unsigned char> plaintext(ciphertext.size());
        std::vector<unsigned char> iv(16, 0x00);
        int len;

        if (EVP_DecryptInit_ex(ctx, EVP_aes_128_ctr(), nullptr, key.data(), iv.data()) != 1)
            throw std::runtime_error("Failed to initialize AES decryption");

        if (EVP_DecryptUpdate(ctx, plaintext.data(), &len, ciphertext.data(), ciphertext.size()) != 1)
            throw std::runtime_error("Failed to decrypt data");
        int plaintextLen = len;

        if (EVP_DecryptFinal_ex(ctx, plaintext.data() + len, &len) != 1)
            throw std::runtime_error("Failed to finalize AES decryption");

        plaintextLen += len;
        plaintext.resize(plaintextLen);
        EVP_CIPHER_CTX_free(ctx);
        return plaintext;
    }
};

class KyberCrypto {
public:
    static std::pair<std::vector<unsigned char>, std::vector<unsigned char>> generateKeys() {
        OQS_KEM* kem = OQS_KEM_new(OQS_KEM_alg_kyber_512);
        if (!kem) throw std::runtime_error("Failed to initialize Kyber");

        std::vector<unsigned char> publicKey(kem->length_public_key);
        std::vector<unsigned char> secretKey(kem->length_secret_key);

        if (OQS_KEM_keypair(kem, publicKey.data(), secretKey.data()) != OQS_SUCCESS) {
            OQS_KEM_free(kem);
            throw std::runtime_error("Key pair generation failed");
        }

        OQS_KEM_free(kem);
        return {publicKey, secretKey};
    }

    static std::vector<unsigned char> encrypt(const std::vector<unsigned char>& publicKey, std::vector<unsigned char>& sharedSecret) {
        OQS_KEM* kem = OQS_KEM_new(OQS_KEM_alg_kyber_512);
        if (!kem) throw std::runtime_error("Failed to initialize Kyber");

        std::vector<unsigned char> ciphertext(kem->length_ciphertext);
        sharedSecret.resize(kem->length_shared_secret);

        if (OQS_KEM_encaps(kem, ciphertext.data(), sharedSecret.data(), publicKey.data()) != OQS_SUCCESS) {
            OQS_KEM_free(kem);
            throw std::runtime_error("Encryption failed");
        }

        OQS_KEM_free(kem);
        return ciphertext;
    }

    static std::vector<unsigned char> decrypt(const std::vector<unsigned char>& ciphertext, const std::vector<unsigned char>& secretKey) {
        OQS_KEM* kem = OQS_KEM_new(OQS_KEM_alg_kyber_512);
        if (!kem) throw std::runtime_error("Failed to initialize Kyber");

        std::vector<unsigned char> sharedSecret(kem->length_shared_secret);

        if (OQS_KEM_decaps(kem, sharedSecret.data(), ciphertext.data(), secretKey.data()) != OQS_SUCCESS) {
            OQS_KEM_free(kem);
            throw std::runtime_error("Decryption failed");
        }

        OQS_KEM_free(kem);
        return sharedSecret;
    }
};
