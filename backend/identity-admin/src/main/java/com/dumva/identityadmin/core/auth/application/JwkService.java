package com.dumva.identityadmin.core.auth.application;

import com.dumva.identityadmin.core.auth.application.result.JwksResult;
import com.dumva.identityadmin.global.utils.Base64Url;
import com.dumva.identityadmin.global.utils.RsaKeyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPublicKey;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwkService {

    private final RsaKeyUtil rsaKeyUtil;

    public JwksResult getJwks() {
        RSAPublicKey publicKey = rsaKeyUtil.getPublicKey();

        String n = Base64Url.encodeBigInt(publicKey.getModulus());
        String e = Base64Url.encodeBigInt(publicKey.getPublicExponent());

        JwksResult.Jwk jwk = JwksResult.Jwk.createRSAJwk(LocalDate.now().toString(), n, e);
        return new JwksResult(List.of(jwk));
    }
}