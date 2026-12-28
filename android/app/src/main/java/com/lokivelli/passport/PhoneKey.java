package com.lokivelli.passport;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** One AES key that lives inside this phone's Keystore and can't be copied out. It wraps the already PIN-locked vault. */
final class PhoneKey {
    private static final String STORE = "AndroidKeyStore", NAME = "passport-phone-key", MADE = "made";
    private static final int IV = 12, TAG_BITS = 128;
    private final SharedPreferences notes;

    PhoneKey(Context c) { notes = c.getSharedPreferences("phone-key", Context.MODE_PRIVATE); }

    synchronized byte[] wrap(byte[] plain) throws Exception {
        SecretKey key = find();
        if (key == null) {
            // A key was here and is gone. Making a new one would hide that, and what the old one locked would never open.
            if (notes.getBoolean(MADE, false)) throw new GeneralSecurityException("This phone's key is missing.");
            key = make();
        }
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key);
        byte[] iv = c.getIV(), sealed = c.doFinal(plain), out = new byte[IV + sealed.length];
        if (iv.length != IV) throw new GeneralSecurityException("Unexpected IV size");
        System.arraycopy(iv, 0, out, 0, IV);
        System.arraycopy(sealed, 0, out, IV, sealed.length);
        return out;
    }

    synchronized byte[] unwrap(byte[] in) throws Exception {
        SecretKey key = find();
        if (key == null) throw new GeneralSecurityException("This phone's key is missing.");
        if (in.length < IV + TAG_BITS / 8) throw new GeneralSecurityException("Too short");
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, in, 0, IV));
        return c.doFinal(in, IV, in.length - IV);
    }

    private SecretKey find() throws Exception {
        KeyStore s = KeyStore.getInstance(STORE);
        s.load(null);
        return (SecretKey) s.getKey(NAME, null);
    }

    private SecretKey make() throws Exception {
        KeyGenerator g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, STORE);
        g.init(new KeyGenParameterSpec.Builder(NAME, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        SecretKey key = g.generateKey();
        if (!notes.edit().putBoolean(MADE, true).commit()) throw new GeneralSecurityException("Could not note the key");
        return key;
    }
}
