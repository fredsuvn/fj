package tests.core.utils.codec;

import internal.test.FjTester;
import static internal.test.FjTester.*;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.io.ByteProcessor;
import space.sunqian.fj.utils.codec.CryptoKit;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

public class CryptoTest {

    @Test
    public void testCipherWithAES() throws Exception {
        KeyGenerator aesKeyGenerator = KeyGenerator.getInstance("AES");
        aesKeyGenerator.init(128);
        SecretKey aesKey = aesKeyGenerator.generateKey();
        Cipher aesCipher = Cipher.getInstance("AES");
        testCipher(aesCipher, aesKey, aesKey, 1024, 16, 32);
        testCipher(aesCipher, aesKey, aesKey, 1111, 16, 32);
        testCipher(aesCipher, aesKey, aesKey, 3337, 16, 32);
    }

    @Test
    public void testCipherWithRSA1024() throws Exception {
        KeyPairGenerator rsaKeyPairGenerator = KeyPairGenerator.getInstance("RSA");
        rsaKeyPairGenerator.initialize(1024);
        KeyPair rsaKeyPair = rsaKeyPairGenerator.generateKeyPair();
        Cipher rsaCipher = Cipher.getInstance("RSA");
        testSingleBlockCipher(rsaCipher, rsaKeyPair.getPublic(), rsaKeyPair.getPrivate(), 111);
        testSingleBlockCipher(rsaCipher, rsaKeyPair.getPublic(), rsaKeyPair.getPrivate(), 22);
    }

    @Test
    public void testCipherWithRSA2048() throws Exception {
        KeyPairGenerator rsaKeyPairGenerator = KeyPairGenerator.getInstance("RSA");
        rsaKeyPairGenerator.initialize(2048);
        KeyPair rsaKeyPair = rsaKeyPairGenerator.generateKeyPair();
        Cipher rsaCipher = Cipher.getInstance("RSA");
        testSingleBlockCipher(rsaCipher, rsaKeyPair.getPublic(), rsaKeyPair.getPrivate(), 245);
        testSingleBlockCipher(rsaCipher, rsaKeyPair.getPublic(), rsaKeyPair.getPrivate(), 99);
    }

    private void testCipher(
        Cipher cipher, Key enKey, Key deKey, int totalSize, int enBlock, int deBlock
    ) throws Exception {
        byte[] data = randomBytes(totalSize);
        cipher.init(Cipher.ENCRYPT_MODE, enKey);
        byte[] enBytes = ByteProcessor.from(data)
            .readBlockSize(enBlock)
            .transformer(CryptoKit.cipherTransformer(cipher))
            .toByteArray();
        cipher.init(Cipher.DECRYPT_MODE, deKey);
        byte[] ret = ByteProcessor.from(enBytes)
            .readBlockSize(deBlock)
            .transformer(CryptoKit.cipherTransformer(cipher))
            .toByteArray();
        assertArrayEquals(ret, data);
    }

    private void testSingleBlockCipher(
        Cipher cipher, Key enKey, Key deKey, int size
    ) throws Exception {
        byte[] data = randomBytes(size);
        cipher.init(Cipher.ENCRYPT_MODE, enKey);
        byte[] enBytes = ByteProcessor.from(data)
            .transformer(CryptoKit.cipherTransformer(cipher))
            .toByteArray();
        cipher.init(Cipher.DECRYPT_MODE, deKey);
        byte[] ret = ByteProcessor.from(enBytes)
            .transformer(CryptoKit.cipherTransformer(cipher))
            .toByteArray();
        assertArrayEquals(ret, data);
    }

    @Test
    public void testMac() throws Exception {
        KeyGenerator hmacKeyGenerator = KeyGenerator.getInstance("HmacMD5");
        testMac(Mac.getInstance("HmacMD5"), hmacKeyGenerator.generateKey(), 1024, 64);
        testMac(Mac.getInstance("HmacMD5"), hmacKeyGenerator.generateKey(), 3337, 97);
    }

    private void testMac(Mac mac, Key key, int totalSize, int blockSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        mac.init(key);
        byte[] enBytes = ByteProcessor.from(data)
            .readBlockSize(blockSize)
            .transformer(CryptoKit.macTransformer(mac))
            .toByteArray();
        assertArrayEquals(enBytes, mac.doFinal(data));
    }
}
