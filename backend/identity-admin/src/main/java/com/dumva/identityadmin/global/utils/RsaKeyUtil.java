package com.dumva.identityadmin.global.utils;

import com.dumva.common.exception.DumvaException;
import com.dumva.identityadmin.global.exception.UserServiceErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDate;
import java.util.Base64;

@Slf4j
@Getter
@Component
@RequiredArgsConstructor
public class RsaKeyUtil {

    @Value("${spring.security.jwt.rsa.pem.keystore.private-key}")
    private Resource privateKeyResource;

    @Value("${spring.security.jwt.rsa.pem.keystore.public-key}")
    private Resource publicKeyResource;

    private PrivateKey privateKey;
    private RSAPublicKey publicKey;

    private static final String RSA_ALGORITHM = "RSA";

    @PostConstruct
    public void init() {
        this.privateKey = loadPrivateKey(privateKeyResource);
        this.publicKey = loadPublicKey(publicKeyResource);
    }

    public String getKeyId() {
        return LocalDate.now().toString();
    }

    private PrivateKey loadPrivateKey(Resource resource) {
        try (InputStream in = resource.getInputStream()) {
            String key = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replaceAll("-----\\w+ PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(key);
            return KeyFactory.getInstance(RSA_ALGORITHM)
                    .generatePrivate(new PKCS8EncodedKeySpec(decoded));
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new DumvaException(UserServiceErrorCode.RSA_KEY_FILE_INVALID);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            log.error(e.getMessage(), e);
            throw new DumvaException(UserServiceErrorCode.RSA_ALGORITHM_INVALID);
        }
    }

    private RSAPublicKey loadPublicKey(Resource resource) {
        try (InputStream in = resource.getInputStream()) {
            String key = new String(in.readAllBytes(), StandardCharsets.UTF_8)
                    .replaceAll("-----\\w+ PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] decoded = Base64.getDecoder().decode(key);
            return (RSAPublicKey) KeyFactory.getInstance(RSA_ALGORITHM)
                    .generatePublic(new X509EncodedKeySpec(decoded));
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new DumvaException(UserServiceErrorCode.RSA_KEY_FILE_INVALID);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            log.error(e.getMessage(), e);
            throw new DumvaException(UserServiceErrorCode.RSA_ALGORITHM_INVALID);
        }
    }
}