package src.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EncryptionUtils {

    private static Random rng = new Random();

    public static int rotateLeft(int value, int n) {
        return ((value << n) | (value >>> (8 - n))) & 0xFF;
    }

    public static int rotateRight(int value, int n) {
        return ((value >>> n) | (value << (8 - n))) & 0xFF;
    }

    public static short extendU8ToU16(int value) {
        int first4Bits = (value >> 4);
        int last4Bits = value & 0x0F;
        int randomBits = 0; // rng.nextInt(256); // Random value between 0 and 255
        return (short) ((first4Bits << 12) | (randomBits << 4) | last4Bits);
    }

    public static int extractU8FromU16(short value) {
        int first4Bits = (value >> 12) & 0x0F;
        int last4Bits = value & 0x0F;
        return (first4Bits << 4) | last4Bits;
    }

    public static int encryptByte(int value, int key) {
        value = rotateLeft(value, 5);
        value = value ^ key;
        value = rotateRight(value, 3);
        return value;
    }

    public static int decryptByte(int value, int key) {
        value = rotateLeft(value, 3);
        value = value ^ key;
        value = rotateRight(value, 5);
        return value;
    }

    public static byte[] encrypt(byte[] data, int key) {
        List<Short> encryptedData = new ArrayList<>();
        for (byte b : data) {
            encryptedData.add(extendU8ToU16(encryptByte(b & 0xFF, key)));
        }

        byte[] output = new byte[encryptedData.size() * 2];
        for (int i = 0; i < encryptedData.size(); i++) {
            short val = encryptedData.get(i);
            output[2 * i] = (byte) (val >> 8);
            output[2 * i + 1] = (byte) val;
        }
        return output;
    }

    public static byte[] decrypt(byte[] data, int key) {
        List<Short> encryptedData = new ArrayList<>();
        for (int i = 0; i < data.length; i += 2) {
            short val = (short) ((data[i] << 8) | (data[i + 1] & 0xFF));
            encryptedData.add(val);
        }

        byte[] decryptedData = new byte[encryptedData.size()];
        for (int i = 0; i < encryptedData.size(); i++) {
            decryptedData[i] = (byte) (decryptByte(extractU8FromU16(encryptedData.get(i)), key) & 0xFF);
        }
        return decryptedData;
    }

    public static void main(String[] args) {
        byte[] data = {0x12, 0x34, 0x56, 0x78};
        int key = 0xAB;

        byte[] encrypted = encrypt(data, key);
        byte[] decrypted = decrypt(encrypted, key);

        System.out.println("Original: " + bytesToHex(data));
        System.out.println("Encrypted: " + bytesToHex(encrypted));
        System.out.println("Decrypted: " + bytesToHex(decrypted));
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X ", b));
        }
        return sb.toString();
    }
}