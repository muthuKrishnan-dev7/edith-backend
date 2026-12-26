package com.backend.Store.StorePaymentSetting;


import com.backend.Core.Encryption.SecretCrypto;
import com.backend.Store.Store.StoreRepo;
import com.backend.Store.StorePaymentSetting.DTOs.RzpCreds;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class StorePaymentCredentialsService {

    private final StorePaymentCredentialsRepo repo;
    private final StoreRepo storeRepo;
    private final SecretCrypto crypto;

    //** Server kulla mattum use pannanum. Entha response la um anuppa koodathu. */
    public RzpCreds getCreds(Long storeId) {
        StorePaymentCredentialsEntity e = repo.findByStoreId(storeId)
                .filter(StorePaymentCredentialsEntity::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Payments are not set up for this store."));
        return new RzpCreds(
                e.getKeyId(),
                crypto.decrypt(e.getKeySecretEnc()),
                e.getWebhookSecretEnc() == null ? null : crypto.decrypt(e.getWebhookSecretEnc()));
    }

    /** Checkout response ku, public value mattum. */
    public String getKeyId(Long storeId) {
        return repo.findByStoreId(storeId)
                .filter(StorePaymentCredentialsEntity::isActive)
                .map(StorePaymentCredentialsEntity::getKeyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Payments are not set up for this store."));
    }

    /** Seller admin panel save. Secret blank na pazhaya value appadiye irukkum. */
    @Transactional
    public void save(Long storeId, String keyId, String keySecret, String webhookSecret) {
        StorePaymentCredentialsEntity e = repo.findByStoreId(storeId).orElseGet(() -> {
            StorePaymentCredentialsEntity n = new StorePaymentCredentialsEntity();
            n.setStore(storeRepo.getReferenceById(storeId));
            return n;
        });
        e.setKeyId(keyId.trim());
        if (keySecret != null && !keySecret.isBlank())
            e.setKeySecretEnc(crypto.encrypt(keySecret.trim()));
        if (webhookSecret != null && !webhookSecret.isBlank())
            e.setWebhookSecretEnc(crypto.encrypt(webhookSecret.trim()));
        if (e.getKeySecretEnc() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Key secret is required.");
        repo.save(e);
    }
}