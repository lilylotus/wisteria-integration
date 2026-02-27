package cn.wisteria.common.util;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * IP 地址范围校验
 */
public class IpRangeValidate {

    /**
     * Mask to convert unsigned int to a long (i.e. keep 32 bits).
     */
    private static final int UNSIGNED_INT_MASK = 0x0FFFFFFFF;

    private static final int N_BITS = 32;

    public static boolean isInRange(String ip, String cidr) {
        String[] parts = cidr.split("/");
        String network = parts[0];
        int prefix;
        try {
            prefix = Integer.parseInt(parts[1]);
        } catch (ArrayIndexOutOfBoundsException e) {
            prefix = 32; // 如果没有指定前缀，默认为单个IP
        }

        try {
            InetAddress ipAddr = InetAddress.getByName(ip);
            InetAddress networkAddr = InetAddress.getByName(network);

            byte[] ipBytes = ipAddr.getAddress();
            byte[] networkBytes = networkAddr.getAddress();

            // 比较IP地址和网络地址的前prefix位
            int mask = UNSIGNED_INT_MASK << (N_BITS - prefix);
            int ipInt = byteArrayToInt(ipBytes);
            int networkInt = byteArrayToInt(networkBytes);

            return (ipInt & mask) == (networkInt & mask);
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private static int byteArrayToInt(byte[] bytes) {
        int result = 0;
        for (byte b : bytes) {
            result = result << 8 | (b & 0xFF);
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(isInRange("192.168.1.10", "192.168.1.0/24")); // true
        System.out.println(isInRange("192.2.1.10", "192.168.1.0/24")); // true
        System.out.println(isInRange("192.168.12.10", "192.168.1.0/16")); // true
        System.out.println(isInRange("192.168.12.10", "192.168.12.10")); // true
        System.out.println(isInRange("10.0.0.5", "192.168.1.0/24"));    // false
    }

}
