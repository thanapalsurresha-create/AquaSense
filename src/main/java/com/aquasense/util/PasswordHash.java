package com.aquasense.util;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Password storage for new accounts, with compatibility for existing demo accounts. */
public final class PasswordHash {
    private static final int ITERATIONS=210000;
    private static final String PREFIX="pbkdf2$";
    private PasswordHash(){}
    public static boolean isHashed(String stored){return stored!=null && stored.startsWith(PREFIX);}
    public static String hash(String password){
        byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
        return PREFIX+ITERATIONS+"$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(derive(password,salt,ITERATIONS));
    }
    public static boolean matches(String password,String stored){
        if(password==null || stored==null)return false;
        if(!isHashed(stored))return MessageDigest.isEqual(password.getBytes(java.nio.charset.StandardCharsets.UTF_8),stored.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        try{
            String[] parts=stored.split("\\$");
            if(parts.length!=4)return false;
            int n=Integer.parseInt(parts[1]); if(n<100000||n>2000000)return false;
            return MessageDigest.isEqual(Base64.getDecoder().decode(parts[3]),derive(password,Base64.getDecoder().decode(parts[2]),n));
        }catch(RuntimeException ex){return false;}
    }
    private static byte[] derive(String password,byte[] salt,int n){
        PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,n,256);
        try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
        catch(GeneralSecurityException ex){throw new IllegalStateException("Password hashing not available",ex);}
        finally{spec.clearPassword();}
    }
}
