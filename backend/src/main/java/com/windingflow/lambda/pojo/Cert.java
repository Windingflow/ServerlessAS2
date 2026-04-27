package com.windingflow.lambda.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.windingflow.lambda.common.exception.AS2Exception;
import com.windingflow.lambda.common.model.Assert;
import com.windingflow.lambda.common.model.BaseEntity;
import com.windingflow.lambda.common.model.StatusCode;
import com.windingflow.lambda.pojo.annotation.Ignored;
import lombok.*;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.KeyUsage;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.io.*;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.*;
import java.util.Enumeration;
import java.util.HashMap;

/**
 * @author xiaojunfeng
 * @description
 * @date 2022/12/31
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cert extends BaseEntity {

    private String myAs2Id;

    private String partnerAs2Id;
    private String password;

    private String bucketName;
    private String publicKeyCertUrl;
    private String p12Cert;

    private String privateKeyAlias;

    private String partnerAlias;

    @Ignored
    private KeyStore keyStore;

    public static Cert convert(Map<String, AttributeValue> item) {
        if (item != null && !item.isEmpty()) {
            Cert cert = new Cert();
            cert.setTenantId(item.get("tenantId").s());
            cert.setAppId(item.get("appId").s());
            cert.setUid(item.get("uid").s());
            cert.setMyAs2Id(item.get("myAs2Id").s());
            cert.setPartnerAs2Id(item.get("partnerAs2Id").s());
            cert.setPassword(item.get("password").s());
            cert.setBucketName(Optional.ofNullable(item.get("bucketName")).orElse(AttributeValue.fromS("")).s());
            cert.setPublicKeyCertUrl(item.get("publicKeyCertUrl").s());
            cert.setP12Cert(item.get("p12Cert").s());
            cert.setPrivateKeyAlias(item.get("privateKeyAlias").s());
            cert.setPartnerAlias(item.get("partnerAlias").s());
            try {
                cert.loadKeyStore();
            } catch (Exception e) {
                throw new AS2Exception(StatusCode.AS2_CERT_LOAD_FAILED.args(cert.getMyAs2Id(), cert.getPartnerAs2Id()));
            }
            return cert;
        }
        return null;
    }

    public void loadKeyStore() throws KeyStoreException, CertificateException, IOException, NoSuchAlgorithmException {
        byte[] p12CertArray = Base64.getDecoder().decode(p12Cert);
        Assert.isTrue(p12CertArray.length > 0, StatusCode.UNKNOWN_EXCEPTION);
        keyStore = KeyStore.getInstance("PKCS12");
        keyStore.load(new ByteArrayInputStream(p12CertArray), password.toCharArray());
    }

    public PrivateKey getPrivateKey(String alias) throws UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException {
        return (PrivateKey) keyStore.getKey(alias, password.toCharArray());
    }

    public X509Certificate getX509Certificate(String alias) throws KeyStoreException {
        return (X509Certificate) keyStore.getCertificate(alias);
    }

    public static Cert init(String tenantId, String myAs2Id, String partnerAs2Id, String alias, String password) throws NoSuchAlgorithmException, CertificateException, OperatorCreationException, KeyStoreException, IOException {
        Cert cert = new Cert();
        cert.setTenantId(tenantId);
        cert.setMyAs2Id(myAs2Id);
        cert.setPartnerAs2Id(partnerAs2Id);
        cert.setPassword(password);
        cert.setPrivateKeyAlias(alias);
        KeyPairGenerator rsaGen = KeyPairGenerator.getInstance("RSA");
        final KeyPair pair = rsaGen.generateKeyPair();
        // --- create the self signed cert
        Certificate certificate = createSelfSigned(pair);
        // --- create a new pkcs12 key store in memory
        cert.setKeyStore(KeyStore.getInstance("PKCS12"));
        cert.getKeyStore().load(null, null);
        // --- create entry in PKCS12
        cert.getKeyStore().setKeyEntry(alias, pair.getPrivate(), password.toCharArray(), new Certificate[]{certificate});
        return cert;
    }

    public static Cert importAndParse(String tenantId, String myAs2Id, String partnerAs2Id, String alias, String password, String certBase64) throws CertificateException, KeyStoreException, IOException, NoSuchAlgorithmException {
        Cert cert = new Cert();
        cert.setTenantId(tenantId);
        cert.setMyAs2Id(myAs2Id);
        cert.setPartnerAs2Id(partnerAs2Id);
        cert.setPassword(password);
        cert.setPrivateKeyAlias(alias);
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        // base64转为byte数组再转为ByteArrayInputStream
        byte[] certBytes = Base64.getDecoder().decode(certBase64);
        InputStream stream = new ByteArrayInputStream(certBytes);
        keyStore.load(stream, password.toCharArray());
        cert.setKeyStore(keyStore);
        return cert;
    }

    public void setEntry(String alias, InputStream stream) throws CertificateException, KeyStoreException {
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X509");
        Certificate certificate = certificateFactory.generateCertificate(stream);
        keyStore.setCertificateEntry(alias, certificate);
    }

    public void removeEntry(String alias) throws KeyStoreException {
        keyStore.deleteEntry(alias);
    }


    public boolean existsEntry(String alias) throws KeyStoreException {
        return keyStore.getCertificate(alias) != null;
    }

    public PublicKey getPublicKey(String alias) throws KeyStoreException {
        return keyStore.getCertificate(alias).getPublicKey();
    }

    public byte[] exportPublicKey() {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            Certificate cert = keyStore.getCertificate(this.getPrivateKeyAlias());
            byte[] certBytes = cert.getEncoded();
            String certBase64 = Base64.getEncoder().encodeToString(certBytes);
            writer.write("-----BEGIN CERTIFICATE-----\n");
            int index = 0;
            while (index < certBase64.length()) {
                int endIndex = Math.min(index + 64, certBase64.length());
                writer.write(certBase64.substring(index, endIndex) + "\n");
                index = endIndex;
            }
            writer.write("-----END CERTIFICATE-----\n");
            writer.flush();
            return out.toByteArray();
        } catch (Exception e) {
            throw new AS2Exception(StatusCode.UNKNOWN_EXCEPTION);
        }
    }

    public void convertKeyStore() throws CertificateException, KeyStoreException, IOException, NoSuchAlgorithmException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        keyStore.store(out, password.toCharArray());
        byte[] p12 = out.toByteArray();
        setP12Cert(Base64.getEncoder().encodeToString(p12));
    }

    private static X509Certificate createSelfSigned(KeyPair pair) throws OperatorCreationException, CertificateException {
        X500Name dnName = new X500Name("CN=publickeystorageonly");
        BigInteger certSerialNumber = BigInteger.ONE;
        // now
        Date startDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        calendar.add(Calendar.YEAR, 10);
        Date endDate = calendar.getTime();

        ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256WithRSA").build(pair.getPrivate());
        JcaX509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(dnName, certSerialNumber, startDate, endDate, dnName, pair.getPublic());

        return new JcaX509CertificateConverter().getCertificate(certBuilder.build(contentSigner));
    }

    /**
     * 获取KeyStore中所有的证书条目
     * @return 包含所有证书的Map，key为alias，value为PEM格式的证书
     * @throws Exception 获取证书异常
     */
    public Map<String, String> getAllCertificatesFromKeyStore() throws Exception {
        if (keyStore == null) {
            loadKeyStore();
        }
        
        Map<String, String> certificates = new HashMap<>();
        Enumeration<String> aliases = keyStore.aliases();
        
        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();
            Certificate certificate = keyStore.getCertificate(alias);
            if (certificate != null) {
                byte[] certPEM = convertCertificateToPEM((X509Certificate) certificate);
                certificates.put(alias, new String(certPEM, StandardCharsets.UTF_8));
            }
        }
        
        return certificates;
    }

    /**
     * 将X509证书转换为PEM格式
     * @param certificate X509证书
     * @return PEM格式的证书字节数组
     * @throws Exception 转换异常
     */
    private byte[] convertCertificateToPEM(X509Certificate certificate) throws Exception {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            
            byte[] certBytes = certificate.getEncoded();
            String certBase64 = Base64.getEncoder().encodeToString(certBytes);
            
            writer.write("-----BEGIN CERTIFICATE-----\n");
            int index = 0;
            while (index < certBase64.length()) {
                int endIndex = Math.min(index + 64, certBase64.length());
                writer.write(certBase64.substring(index, endIndex) + "\n");
                index = endIndex;
            }
            writer.write("-----END CERTIFICATE-----\n");
            writer.flush();
            
            return out.toByteArray();
        }
    }

    /**
     * 将当前KeyStore中的证书转换为CA证书，并导出所有证书条目
     * @param caSubject CA证书的主题名称，如果为null则使用默认值
     * @param validityYears CA证书的有效期（年），默认为10年
     * @param includeAllCertificates 是否包含KeyStore中的所有其他证书
     * @return 包含CA证书和所有证书信息的结果对象
     * @throws Exception 转换过程中的异常
     */
    public CertificateBundle convertToCAcertificateBundle(String caSubject, Integer validityYears, boolean includeAllCertificates) throws Exception {
        if (keyStore == null) {
            loadKeyStore();
        }
        
        // 获取私钥和证书
        PrivateKey privateKey = getPrivateKey(this.privateKeyAlias);
        X509Certificate originalCert = getX509Certificate(this.privateKeyAlias);
        
        // 设置CA证书的主题名称
        X500Name caSubjectName = caSubject != null ? 
            new X500Name(caSubject) : 
            new X500Name("CN=" + this.myAs2Id + " CA, O=WindingFlow, C=US");
        
        // 设置有效期
        int validity = validityYears != null ? validityYears : 10;
        Date startDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        calendar.add(Calendar.YEAR, validity);
        Date endDate = calendar.getTime();
        
        // 生成证书序列号
        BigInteger serialNumber = new BigInteger(64, new SecureRandom());
        
        // 创建CA证书构建器
        JcaX509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
            caSubjectName,  // 颁发者名称
            serialNumber,   // 序列号
            startDate,      // 生效时间
            endDate,        // 失效时间
            caSubjectName,  // 主题名称（自签名CA）
            originalCert.getPublicKey()  // 公钥
        );
        
        // 添加CA相关的扩展
        // Basic Constraints: 标记为CA证书，并设置路径长度约束
        BasicConstraints basicConstraints = new BasicConstraints(true); // true表示这是CA证书
        certBuilder.addExtension(Extension.basicConstraints, true, basicConstraints);
        
        // Key Usage: 设置密钥用途，CA证书需要能够签发证书
        KeyUsage keyUsage = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign | KeyUsage.digitalSignature);
        certBuilder.addExtension(Extension.keyUsage, true, keyUsage);
        
        // 使用私钥签名
        ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256WithRSA").build(privateKey);
        
        // 生成CA证书
        X509Certificate caCert = new JcaX509CertificateConverter().getCertificate(certBuilder.build(contentSigner));
        
        // 创建证书包对象
        CertificateBundle bundle = new CertificateBundle();
        bundle.setCaCertificatePEM(new String(convertCertificateToPEM(caCert), StandardCharsets.UTF_8));
        bundle.setCaCertificateBase64(Base64.getEncoder().encodeToString(convertCertificateToPEM(caCert)));
        
        // 如果需要包含所有证书，则获取KeyStore中的所有证书
        if (includeAllCertificates) {
            Map<String, String> allCertificates = getAllCertificatesFromKeyStore();
            bundle.setAllCertificates(allCertificates);
            
            // 创建证书链PEM（CA证书 + 所有其他证书）
            StringBuilder certChainPEM = new StringBuilder();
            certChainPEM.append(bundle.getCaCertificatePEM()).append("\n");
            
            for (Map.Entry<String, String> entry : allCertificates.entrySet()) {
                if (!entry.getKey().equals(this.privateKeyAlias)) { // 排除已经作为CA证书的条目
                    certChainPEM.append(entry.getValue()).append("\n");
                }
            }
            
            bundle.setCertificateChainPEM(certChainPEM.toString());
        }
        
        return bundle;
    }

    /**
     * 将当前KeyStore中的证书转换为CA证书（保持向后兼容）
     * @param caSubject CA证书的主题名称，如果为null则使用默认值
     * @param validityYears CA证书的有效期（年），默认为10年
     * @return CA证书的PEM格式字节数组
     * @throws Exception 转换过程中的异常
     */
    public byte[] convertToCAcertificate(String caSubject, Integer validityYears) throws Exception {
        CertificateBundle bundle = convertToCAcertificateBundle(caSubject, validityYears, false);
        return bundle.getCaCertificatePEM().getBytes(StandardCharsets.UTF_8);
    }
    
    /**
     * 将当前KeyStore转换为CA证书（使用默认参数）
     * @return CA证书的PEM格式字节数组
     * @throws Exception 转换过程中的异常
     */
    public byte[] convertToCAcertificate() throws Exception {
        return convertToCAcertificate(null, null);
    }

    /**
     * 生成CRT格式的证书（DER编码）
     * @param alias 证书别名，如果为null则使用privateKeyAlias
     * @return CRT格式的证书字节数组
     * @throws Exception 转换过程中的异常
     */
    public byte[] generateCRTCertificate(String alias) throws Exception {
        if (keyStore == null) {
            loadKeyStore();
        }
        
        String certAlias = alias != null ? alias : this.privateKeyAlias;
        X509Certificate certificate = getX509Certificate(certAlias);
        
        if (certificate == null) {
            throw new AS2Exception(StatusCode.AS2_CERT_NOT_EXISTS.args("Certificate not found for alias: " + certAlias));
        }
        
        // 返回DER编码的证书（CRT格式）
        return certificate.getEncoded();
    }

    /**
     * 生成CRT格式的证书（使用默认alias）
     * @return CRT格式的证书字节数组
     * @throws Exception 转换过程中的异常
     */
    public byte[] generateCRTCertificate() throws Exception {
        return generateCRTCertificate(null);
    }

    /**
     * 生成CA证书的CRT格式
     * @param caSubject CA证书的主题名称，如果为null则使用默认值
     * @param validityYears CA证书的有效期（年），默认为10年
     * @return CRT格式的CA证书字节数组
     * @throws Exception 转换过程中的异常
     */
    public byte[] generateCACertificateCRT(String caSubject, Integer validityYears) throws Exception {
        if (keyStore == null) {
            loadKeyStore();
        }
        
        // 获取私钥和证书
        PrivateKey privateKey = getPrivateKey(this.privateKeyAlias);
        X509Certificate originalCert = getX509Certificate(this.privateKeyAlias);
        
        // 设置CA证书的主题名称
        X500Name caSubjectName = caSubject != null ? 
            new X500Name(caSubject) : 
            new X500Name("CN=" + this.myAs2Id + " CA, O=WindingFlow, C=US");
        
        // 设置有效期
        int validity = validityYears != null ? validityYears : 10;
        Date startDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);
        calendar.add(Calendar.YEAR, validity);
        Date endDate = calendar.getTime();
        
        // 生成证书序列号
        BigInteger serialNumber = new BigInteger(64, new SecureRandom());
        
        // 创建CA证书构建器
        JcaX509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
            caSubjectName,  // 颁发者名称
            serialNumber,   // 序列号
            startDate,      // 生效时间
            endDate,        // 失效时间
            caSubjectName,  // 主题名称（自签名CA）
            originalCert.getPublicKey()  // 公钥
        );
        
        // 添加CA相关的扩展
        BasicConstraints basicConstraints = new BasicConstraints(true);
        certBuilder.addExtension(Extension.basicConstraints, true, basicConstraints);
        
        KeyUsage keyUsage = new KeyUsage(KeyUsage.keyCertSign | KeyUsage.cRLSign | KeyUsage.digitalSignature);
        certBuilder.addExtension(Extension.keyUsage, true, keyUsage);
        
        // 使用私钥签名
        ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256WithRSA").build(privateKey);
        
        // 生成CA证书并返回DER编码（CRT格式）
        X509Certificate caCert = new JcaX509CertificateConverter().getCertificate(certBuilder.build(contentSigner));
        return caCert.getEncoded();
    }

    /**
     * 生成CA证书的CRT格式（使用默认参数）
     * @return CRT格式的CA证书字节数组
     * @throws Exception 转换过程中的异常
     */
    public byte[] generateCACertificateCRT() throws Exception {
        return generateCACertificateCRT(null, null);
    }

    /**
     * 获取KeyStore中所有证书的CRT格式
     * @return 包含所有证书CRT格式的Map，key为alias，value为CRT格式的证书字节数组
     * @throws Exception 获取证书异常
     */
    public Map<String, byte[]> getAllCertificatesCRT() throws Exception {
        if (keyStore == null) {
            loadKeyStore();
        }
        
        Map<String, byte[]> certificates = new HashMap<>();
        Enumeration<String> aliases = keyStore.aliases();
        
        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();
            Certificate certificate = keyStore.getCertificate(alias);
            if (certificate != null) {
                certificates.put(alias, certificate.getEncoded());
            }
        }
        
        return certificates;
    }

    /**
     * 导出P12格式的KeyStore
     * @return P12格式的KeyStore字节数组
     * @throws Exception 导出异常
     */
    public byte[] exportP12KeyStore() throws Exception {
        if (keyStore == null) {
            loadKeyStore();
        }
        
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        keyStore.store(out, password.toCharArray());
        return out.toByteArray();
    }

    /**
     * 导出特定别名的P12证书
     * @param alias 证书别名
     * @param exportPassword 导出密码，如果为null则使用原密码
     * @return P12格式的证书字节数组
     * @throws Exception 导出异常
     */
    public byte[] exportP12Certificate(String alias, String exportPassword) throws Exception {
        if (keyStore == null) {
            loadKeyStore();
        }
        
        String pwd = exportPassword != null ? exportPassword : this.password;
        
        // 创建新的KeyStore只包含指定别名的证书
        KeyStore newKeyStore = KeyStore.getInstance("PKCS12");
        newKeyStore.load(null, null);
        
        // 如果是私钥条目
        if (keyStore.isKeyEntry(alias)) {
            Key key = keyStore.getKey(alias, password.toCharArray());
            Certificate[] chain = keyStore.getCertificateChain(alias);
            newKeyStore.setKeyEntry(alias, key, pwd.toCharArray(), chain);
        } 
        // 如果是证书条目
        else if (keyStore.isCertificateEntry(alias)) {
            Certificate cert = keyStore.getCertificate(alias);
            newKeyStore.setCertificateEntry(alias, cert);
        }
        
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        newKeyStore.store(out, pwd.toCharArray());
        return out.toByteArray();
    }

    /**
     * 证书包类，包含CA证书和所有相关证书信息
     */
    public static class CertificateBundle {
        private String caCertificatePEM;
        private String caCertificateBase64;
        private String certificateChainPEM;
        private Map<String, String> allCertificates;
        
        public String getCaCertificatePEM() {
            return caCertificatePEM;
        }
        
        public void setCaCertificatePEM(String caCertificatePEM) {
            this.caCertificatePEM = caCertificatePEM;
        }
        
        public String getCaCertificateBase64() {
            return caCertificateBase64;
        }
        
        public void setCaCertificateBase64(String caCertificateBase64) {
            this.caCertificateBase64 = caCertificateBase64;
        }
        
        public String getCertificateChainPEM() {
            return certificateChainPEM;
        }
        
        public void setCertificateChainPEM(String certificateChainPEM) {
            this.certificateChainPEM = certificateChainPEM;
        }
        
        public Map<String, String> getAllCertificates() {
            return allCertificates;
        }
        
        public void setAllCertificates(Map<String, String> allCertificates) {
            this.allCertificates = allCertificates;
        }
    }

}
