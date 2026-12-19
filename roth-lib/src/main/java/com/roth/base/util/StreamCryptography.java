package com.roth.base.util;

import org.bouncycastle.crypto.engines.AESEngine;
import org.bouncycastle.crypto.modes.GCMBlockCipher;
import org.bouncycastle.crypto.modes.GCMModeCipher;
import org.bouncycastle.crypto.params.AEADParameters;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.io.CipherInputStream;
import org.bouncycastle.crypto.io.CipherOutputStream;

import org.bouncycastle.openpgp.*;
import org.bouncycastle.openpgp.operator.bc.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Iterator;

/**
 * Unified Stream Cryptography Utility for Bouncy Castle 1.84.
 * Covers both Symmetric (AES-GCM) and Asymmetric (OpenPGP) data streams.
 */
public class StreamCryptography {

    private static final int BUFFER_SIZE = 4096;
    
    public static byte[] generateRandomBytes(int size) {
        byte[] bytes = new byte[size];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }

    // =========================================================================
    // SCENARIO 1: AES-GCM SYMMETRIC STREAMING
    // =========================================================================

    /**
     * Encrypts an input stream using AES-GCM and writes it to an output stream.
     * @throws IOException 
     */
    public static void encryptAesGcmStream(InputStream plainStream, OutputStream encryptedStream, byte[] secretKey, byte[] iv, int tagSizeInBits) throws IOException {
        GCMModeCipher cipher = GCMBlockCipher.newInstance(AESEngine.newInstance());
        AEADParameters parameters = new AEADParameters(new KeyParameter(secretKey), tagSizeInBits, iv);
        cipher.init(true, parameters); // true = encrypt

        try (CipherOutputStream bccos = new CipherOutputStream(encryptedStream, cipher)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = plainStream.read(buffer)) != -1) {
                bccos.write(buffer, 0, bytesRead);
            }
        }
    }

    /**
     * Decrypts an AES-GCM encrypted input stream and writes it to an output stream.
     * @throws IOException 
     */
    public static void decryptAesGcmStream(InputStream encryptedStream, OutputStream decryptedStream, byte[] secretKey, byte[] iv, int tagSizeInBits) throws IOException {
    	GCMModeCipher cipher = GCMBlockCipher.newInstance(AESEngine.newInstance());
        AEADParameters parameters = new AEADParameters(new KeyParameter(secretKey), tagSizeInBits, iv);
        cipher.init(false, parameters); // false = decrypt

        try (CipherInputStream bccis = new CipherInputStream(encryptedStream, cipher)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            while ((bytesRead = bccis.read(buffer)) != -1) {
                decryptedStream.write(buffer, 0, bytesRead);
            }
        }
    }

    // =========================================================================
    // SCENARIO 2: OPENPGP ASYMMETRIC STREAMING
    // =========================================================================

    /**
     * Encrypts an input stream using an OpenPGP Public Key.
     * @throws PGPException 
     */
    public static void encryptPgpStream(InputStream plainStream, OutputStream encryptedStream, InputStream publicKeyStream, String fileName, boolean useArmor) throws IOException, PGPException {
        // 1. Setup armor wrapping if requested
        OutputStream outputStream = useArmor ? new org.bouncycastle.bcpg.ArmoredOutputStream(encryptedStream) : encryptedStream;

        // 2. Read public key
        PGPPublicKeyRingCollection pgpPub = new PGPPublicKeyRingCollection(
                PGPUtil.getDecoderStream(publicKeyStream),
                new BcKeyFingerprintCalculator()
        );
        PGPPublicKey encKey = null;
        Iterator<PGPPublicKeyRing> rIt = pgpPub.getKeyRings();
        while (rIt.hasNext() && encKey == null) {
            PGPPublicKeyRing kRing = rIt.next();
            Iterator<PGPPublicKey> kIt = kRing.getPublicKeys();
            while (kIt.hasNext()) {
                PGPPublicKey k = kIt.next();
                if (k.isEncryptionKey()) {
                    encKey = k;
                    break;
                }
            }
        }
        if (encKey == null) {
            throw new IllegalArgumentException("No suitable encryption key found in public key ring.");
        }

        // 3. Initialize encrypted data generator using AES-256
        BcPGPDataEncryptorBuilder encryptorBuilder = new BcPGPDataEncryptorBuilder(PGPEncryptedData.AES_256);
        encryptorBuilder.setSecureRandom(new SecureRandom());
        encryptorBuilder.setWithIntegrityPacket(true);

        PGPEncryptedDataGenerator encGen = new PGPEncryptedDataGenerator(encryptorBuilder);
        encGen.addMethod(new BcPublicKeyKeyAddressUtil(encKey)); // Maps key mapping using modern BC structures

        // 4. Stream data into nested literal data packets
        try (OutputStream pOut = encGen.open(outputStream, new byte[BUFFER_SIZE])) {
            PGPLiteralDataGenerator lData = new PGPLiteralDataGenerator();
            try (OutputStream lOut = lData.open(pOut, PGPLiteralData.BINARY, fileName, new Date(), new byte[BUFFER_SIZE])) {
                byte[] buffer = new byte[BUFFER_SIZE];
                int len;
                while ((len = plainStream.read(buffer)) > 0) {
                    lOut.write(buffer, 0, len);
                }
            }
        } finally {
            if (useArmor) {
                outputStream.close();
            }
        }
    }

    /**
     * Decrypts an OpenPGP encrypted input stream using a Private Key and passphrase.
     * @throws PGPException 
     */
    public static void decryptPgpStream(InputStream encryptedStream, OutputStream decryptedStream, InputStream privateKeyStream, char[] password) throws IOException, PGPException {
        InputStream decoderStream = PGPUtil.getDecoderStream(encryptedStream);
        PGPObjectFactory pgpF = new PGPObjectFactory(decoderStream, new BcKeyFingerprintCalculator());
        
        Object object = pgpF.nextObject();
        PGPEncryptedDataList encDataList = (object instanceof PGPEncryptedDataList) 
                ? (PGPEncryptedDataList) object 
                : (PGPEncryptedDataList) pgpF.nextObject();

        Iterator<?> it = encDataList.getEncryptedDataObjects();
        PGPPublicKeyEncryptedData encData = null;
        PGPSecretKey secretKey = null;

        PGPSecretKeyRingCollection pgpSec = new PGPSecretKeyRingCollection(
                PGPUtil.getDecoderStream(privateKeyStream),
                new BcKeyFingerprintCalculator()
        );

        while (it.hasNext()) {
            encData = (PGPPublicKeyEncryptedData) it.next();
            secretKey = pgpSec.getSecretKey(encData.getKeyIdentifier().getKeyId());
            if (secretKey != null) {
                break;
            }
        }

        if (secretKey == null) {
            throw new IllegalArgumentException("Corresponding private key not found.");
        }

        PGPPrivateKey privateKey = secretKey.extractPrivateKey(
                new BcPBESecretKeyDecryptorBuilder(new BcPGPDigestCalculatorProvider()).build(password)
        );

        BcPublicKeyDataDecryptorFactory decryptorFactory = new BcPublicKeyDataDecryptorFactory(privateKey);
        try (InputStream clearDataStream = encData.getDataStream(decryptorFactory)) {
            
            PGPObjectFactory plainFact = new PGPObjectFactory(clearDataStream, new BcKeyFingerprintCalculator());
            Object message = plainFact.nextObject();

            if (message instanceof PGPLiteralData) {
                PGPLiteralData ld = (PGPLiteralData) message;
                try (InputStream literalStream = ld.getInputStream()) {
                    byte[] buffer = new byte[BUFFER_SIZE];
                    int len;
                    while ((len = literalStream.read(buffer)) > 0) {
                        decryptedStream.write(buffer, 0, len);
                    }
                }
            } else {
                throw new PGPException("Stream layer does not isolate a payload literal data packet.");
            }
        }
    }

    // Helper method wrapper mapping public key data identifiers cleanly for 1.84 compatibility
    private static class BcPublicKeyKeyAddressUtil extends org.bouncycastle.openpgp.operator.bc.BcPublicKeyKeyEncryptionMethodGenerator {
        public BcPublicKeyKeyAddressUtil(PGPPublicKey key) {
            super(key);
        }
    }
}
