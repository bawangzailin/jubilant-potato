package Util;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

import java.util.Base64;



/*生成签名和验签*/
public class Pkipair {

    /*生成签名*/
    public String signMsg( String signMsg) {

        String base64 = "";
        try {

            KeyStore ks = KeyStore.getInstance("PKCS12");

            //商户私钥-10012921171
            String file = Pkipair.class.getResource("sandbox.privateKey.pfx").getPath().replaceAll("%20", " ");
            System.out.println("签名读证书==" + file);

            FileInputStream ksfis = new FileInputStream(file);

            BufferedInputStream ksbufin = new BufferedInputStream(ksfis);
            //证书密码
            char[] keyPwd = "123456".toCharArray();
            //char[] keyPwd = "YaoJiaNiLOVE999Year".toCharArray();
            ks.load(ksbufin, keyPwd);

            //证书别名	20190802.3300000002967055(10012155863)、20190801.3300000002925831(10012921171)
            //ks.aliases().nextElement()‌ 方法用于获取KeyStore中第一个别名（alias）的证书
            PrivateKey priK = (PrivateKey) ks.getKey(ks.aliases().nextElement(), keyPwd); //老别名：test-alias
            System.out.println("priK" + priK);
            //签名算法
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(priK);
            signature.update(signMsg.getBytes("utf-8"));

            //非标准Base64编码器，需替换为标准Base64编码器
//			sun.misc.BASE64Encoder encoder = new sun.misc.BASE64Encoder();
//			base64 = encoder.encode(signature.sign());

            //标准Base64编码器
            byte[] signatureBytes = signature.sign();
            base64 = Base64.getEncoder().encodeToString(signatureBytes);

        } catch(FileNotFoundException e){
            System.out.println("123");
        }catch (Exception ex) {
            ex.printStackTrace();
        }
        //System.out.println("test = "+base64);
        return base64;
    }
    /*验签的方法*/
    public boolean enCodeByCer( String val, String msg) {
        boolean flag = false;
        try {
            //快钱公钥
            //String file = Pkipair.class.getResource("99bill.RSA.cer").toURI().getPath();
            String file = Pkipair.class.getResource("sandbox.publicKey.cer").toURI().getPath();
            //System.out.println(file);
            FileInputStream inStream = new FileInputStream(file);

            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(inStream);

            PublicKey pk = cert.getPublicKey();
            //验签算法
            Signature signature = Signature.getInstance("SHA256withRSA");//SHA256withRSA，SHA1withRSA
            signature.initVerify(pk);
            signature.update(val.getBytes());

            //非标准解码器，替换为标准Base64解码器
//			sun.misc.BASE64Decoder decoder = new sun.misc.BASE64Decoder();
//			flag = signature.verify(decoder.decodeBuffer(msg));

            //标准Base64解码器
            flag = signature.verify(java.util.Base64.getDecoder().decode(msg));

        } catch (Exception e) {
            e.printStackTrace();
            //System.out.println("no");
        }
        return flag;
    }


    public static void main(String[] args) {
        Pkipair pki = new Pkipair();

//		 String SignMsgVal="amt=1.50&appType=WECHATAPPLET&idBiz=167091992581&innerOrderNo=72176041851&merchantId=812310073991515&outOrderNo=5490811953207316480&txnFlg=S&txnTime=20220214091130&txnType=ODR";
//		 String signMsg="DdiDhZVNWO8RS/tInvMlXb/TSVRBUF0GeMPKQIfdPj2b+hIQdIDRBmdtIAlq38aJ3NooEzvPpeYLSuMTjXXNfY4w7qgTdJ8lmI19KcnJyNnQjYAIJT9T0dC3E4IrBjH1xu/TR21jjqlDYrqrAUrJ2GXrRmvEIEEY+OZuBB3a2kmCTglC9d7ET1uCUVZ0Jm9c+smgLdFO1/AQ/Angl6tztzEXoGwNa78FQL8iOejhMwabzTQoBZPcV0xettXB/j16TAku3I/Bh6WGO+dPSB3ws3RyD6E0sS/5V+LIv81rdTeZw2Y5O2CudMn3M+4FNYKxYizR6ZttlLO8jo7XSUJ5lw==";

        String SignMsgVal="merchantAcctId=1001292117101&version=v2.0&language=1&signType=4&payType=21&bankId=QTYH&orderId=KQ20220609155005&orderTime=20220609155005&orderAmount=1&bindCard=6222027781&bindMobile=1662653&dealId=104964327&bankDealId=9841654761026121342&dealTime=20220609155546&payAmount=1&fee=0&payResult=10";
        String signMsg="Yku7O/TyRnCErbGwvo/EQxgNLgR61YJ9WQrxpD0I6HxIumGVRxQo4eQ/hn5CS57xM2GnJ7qtkWM3J/g9CRcK22S7EJ4E1zK2HuqYiScaFLolHWNszGe7kOPk3PovTFl4nGYUSW8vMzZEZgRTMdHNSpmib57o6Mrjq0+6xA1gSBBRqpaL6SO4IBfB6yldWHpkJN0RJlKlkGGRJjMEpLJPn8lTGPcOfJuNxmMq+qjbvdLyoxn7v0vK8bAPFT45bCdvGG+0HwUCYxtPPhFReZMXP/yJYEZ/TODSMlPhGM1dZXXbnZ5Sc4KJSWNB9CKgyKWcycMbfTlsraWtpsCwOr8k0g==";


        System.out.println("验签明文拼接串：" + SignMsgVal);
        System.out.println("验签sign：" + signMsg);

        boolean flag = pki.enCodeByCer(SignMsgVal,signMsg);
        if(flag){
            System.out.println("验签成功");
        }else{
            System.out.println("验签失败");
        }
    }
}
