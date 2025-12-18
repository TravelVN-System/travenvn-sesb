package com.travelvn.tourbookingsytem.util.crypto;

import com.itextpdf.io.font.FontProgram;
import com.itextpdf.io.font.FontProgramFactory;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.io.util.StreamUtil;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.StampingProperties;
import com.itextpdf.signatures.*;
import com.travelvn.tourbookingsytem.exception.AppException;
import com.travelvn.tourbookingsytem.exception.ErrorCode;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.jcajce.provider.digest.SHA256;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.io.*;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@Builder
@Slf4j
public class DigitalSigneriText {

    private final String keystoreAlias;
    private final String keystorePwd;

    public DigitalSigneriText(
            @Value("${keystore.alias}") String keystoreAlias,
            @Value("${keystore.pwd}") String keystorePwd
    ) {
        this.keystoreAlias = keystoreAlias;
        this.keystorePwd = keystorePwd;
    }

    public byte[] signPDFFile(byte[] pdfBytes, float x, float y, String reason, String location, int page) throws Exception {
        try {
            // Load keystore
            KeyStore ks = KeyStore.getInstance("PKCS12");
            ks.load(DigitalSigneriText.class.getResourceAsStream("/keystore/travelvn.p12"), keystorePwd.toCharArray());

            PrivateKey pk = (PrivateKey) ks.getKey(keystoreAlias, keystorePwd.toCharArray());
            var chain = ks.getCertificateChain(keystoreAlias);

            InputStream pdfInputStream = new ByteArrayInputStream(pdfBytes);

            //OutputStream signedOutputStream = new FileOutputStream("C:\\Users\\TUF\\Desktop\\Data\\invoice_signed.pdf");
            ByteArrayOutputStream signedOutputStream = new ByteArrayOutputStream();

            // Chuẩn bị đọc/ghi file
            PdfReader reader = new PdfReader(pdfInputStream);
            PdfSigner signer = new PdfSigner(reader, signedOutputStream, new StampingProperties().useAppendMode());

            // Font có hỗ trợ tiếng Việt
//            PdfFont font = PdfFontFactory.createFont(DigitalSigneriText.class.getResource("/fonts/times.ttf").getPath(), PdfEncodings.IDENTITY_H);

            InputStream fontStream = DigitalSigneriText.class.getResourceAsStream("/fonts/times.ttf");
            if (fontStream == null) {
                throw new IOException("Font not found in /fonts/times.ttf");
            }

            byte[] fontBytes = StreamUtil.inputStreamToArray(fontStream);
            FontProgram fontProgram = FontProgramFactory.createFont(fontBytes);
            PdfFont font = PdfFontFactory.createFont(fontProgram, PdfEncodings.IDENTITY_H);

            // Cấu hình vùng hiển thị chữ ký
            int height = 50;
            int width = 200;
            Rectangle rect = new Rectangle(x, y, width, height); // (x, y, width, height)

            PdfSignatureAppearance appearance = signer.getSignatureAppearance()
                    .setReason(reason)
                    .setLocation(location)
                    .setReuseAppearance(false)
                    .setPageRect(rect)
                    .setPageNumber(page)
                    .setLayer2Font(font) // Gán font hỗ trợ tiếng Việt
                    .setLayer2FontSize(11)
                    .setLayer2FontColor(ColorConstants.RED);

            appearance.setLayer2Text("Ký bởi: CÔNG TY TNHH TRAVELVN\nKý ngày: " + convertDate(LocalDate.now()));
            appearance.setRenderingMode(PdfSignatureAppearance.RenderingMode.DESCRIPTION);

            signer.setFieldName("Signature" + System.currentTimeMillis()); // hoặc UUID.randomUUID().toString()


            // Cấu hình thuật toán ký
            IExternalSignature pks = new PrivateKeySignature(pk, "SHA256", BouncyCastleProvider.PROVIDER_NAME);
            //IExternalDigest digest = new BouncyCastleDigest();
            IExternalDigest digest = new BouncyCastleDigest();

            // Ký
            //signer.signDetached(digest, pks, chain, null, null, null, 0, PdfSigner.CryptoStandard.CADES);
            signer.signDetached(digest, pks, chain, null, null, null, 0, PdfSigner.CryptoStandard.CMS);

            // Sau khi ký xong, lấy dữ liệu PDF từ RAM
            byte[] signedPdfBytes = signedOutputStream.toByteArray();

            return signedPdfBytes;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Export invoice error");
            throw new AppException(ErrorCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    //Định dạng ngày: dd/mm/YYYY
    private static String convertDate(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

}
