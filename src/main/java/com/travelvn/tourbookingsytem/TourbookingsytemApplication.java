package com.travelvn.tourbookingsytem;

import com.travelvn.tourbookingsytem.dto.response.InvoiceEntry;
import com.travelvn.tourbookingsytem.enums.ServiceType;
import com.travelvn.tourbookingsytem.repository.BookingRepository;
import com.travelvn.tourbookingsytem.service.AuthenticationService;
import com.travelvn.tourbookingsytem.service.InvoiceService;
import com.travelvn.tourbookingsytem.service.impl.InvoiceServiceImpl;
import com.travelvn.tourbookingsytem.util.crypto.DigitalSigneriText;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableScheduling;
import vn.payos.PayOS;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.security.Security;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
@EnableScheduling
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableFeignClients
public class TourbookingsytemApplication {

//	private static AuthenticationService authenticationService;

	@Value("${payos.client-id}")
	private String clientId;

	@Value("${payos.api-key}")
	private String apiKey;

	@Value("${payos.checksum-key}")
	private String checksumKey;

	static{
		//Thêm bouncy vào security java để dùng các hàm mã hóa
		Security.addProvider(new BouncyCastleProvider());
	}

	@Bean
	public PayOS payOS() {
		return new PayOS(clientId, apiKey, checksumKey);
	}

	public static void main(String[] args){
		try{
			ConfigurableApplicationContext context = SpringApplication.run(TourbookingsytemApplication.class, args);

			/*
			InputStream reportStream = TourbookingsytemApplication.class.getResourceAsStream("/templates/invoice.jrxml");

			Map<String, Object> parameters = new HashMap<>();
			parameters.put("bookingId", "Lh7dY4stbR");
			parameters.put("fullName", "Kiều Đức Thịnh");
			parameters.put("cPhone", "0343801806");
			parameters.put("cAddress", "298 Cầu Diễn, Bắc Từ Liêm, Hà Nội");
			parameters.put("cEmail", "kdthinh04@gmail.com");

			String logoPath = TourbookingsytemApplication.class.getResource("/templates/tour_logo_nobg.png").toString();
			parameters.put("logoPath", logoPath);

			parameters.put("vat", BigDecimal.valueOf(8));
			parameters.put("vatMoney", BigDecimal.valueOf(1000));
			parameters.put("finalTotalMoney", BigDecimal.valueOf(2000));
			parameters.put("stringMoney", "Hai triệu đồng");

			List<InvoiceEntry> data = new ArrayList<>();
			data.add(InvoiceEntry.builder()
							.serviceType(ServiceType.ADULT_TICKET.getServiceTypeName())
							.unit(ServiceType.ADULT_TICKET.getUnit())
							.quant((short)2)
							.price(BigDecimal.valueOf(1000))
					.build());
			data.add(InvoiceEntry.builder()
					.serviceType(ServiceType.CHILD_TICKET.getServiceTypeName())
					.unit(ServiceType.CHILD_TICKET.getUnit())
					.quant((short)3)
					.price(BigDecimal.valueOf(500))
					.build());
			data.add(InvoiceEntry.builder()
					.serviceType(ServiceType.TODDLER_TICKET.getServiceTypeName())
					.unit(ServiceType.TODDLER_TICKET.getUnit())
					.quant((short)4)
					.price(BigDecimal.valueOf(800))
					.build());
			data.add(InvoiceEntry.builder()
					.serviceType(ServiceType.BABY_TICKET.getServiceTypeName())
					.unit(ServiceType.BABY_TICKET.getUnit())
					.quant((short)2)
					.price(BigDecimal.valueOf(1000))
					.build());
			data.add(InvoiceEntry.builder()
					.serviceType(ServiceType.PRIVATE_ROOM.getServiceTypeName())
					.unit(ServiceType.PRIVATE_ROOM.getUnit())
					.quant((short)1)
					.price(BigDecimal.valueOf(4000))
					.build());

//			System.setProperty("jasperreports.debug", "true");

			System.setProperty(
					"net.sf.jasperreports.extension.registry.factory.simple.font.families",
					"net.sf.jasperreports.engine.fonts.SimpleFontExtensionsRegistryFactory"
			);

			System.setProperty(
					"net.sf.jasperreports.extension.simple.font.families.times",
					TourbookingsytemApplication.class.getResource("/fonts/times-fonts.xml").toString()
			);

			JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
			parameters.put("billData", dataSource);

			JasperReport report = JasperCompileManager.compileReport(reportStream);
			JasperPrint print = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());

			//JasperExportManager.exportReportToPdfFile(print, "C:\\Users\\TUF\\Desktop\\ATBMTT\\RSAMD5\\SignatureRSAMD5\\data\\invoice.pdf");

			// Jasper xuất ra mảng byte[]
			ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(print, pdfOutputStream);
			byte[] pdfBytes = pdfOutputStream.toByteArray();

			DigitalSigneriText digitalSigneriText = context.getBean(DigitalSigneriText.class);

			digitalSigneriText.signPDFFile(pdfBytes, 350.0f, 200.0f, "", "", 1);
			System.out.println("Report Generated Successfully");
			 */

//			InvoiceService invoiceService = new InvoiceServiceImpl(context.getBean(DigitalSigneriText.class), context.getBean(BookingRepository.class));
//			invoiceService.getInvoice("0cd35cQ0DD");
		} catch (Exception e){
			e.printStackTrace();
		}


//		ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
//
//		Runnable task = () -> {
//			// Đoạn mã chạy lúc 0h mỗi ngày
//			System.out.println("Thread đang chạy lúc: " + new Date());
//			// ... (Thực hiện công việc) ...
//			authenticationService.clearInvalidToken();
//		};
//
//		// Tính toán thời gian chạy đầu tiên
//		long initialDelay = calculateInitialDelay();
//
//		// Lên lịch chạy task mỗi ngày vào lúc 0h
//		scheduler.scheduleAtFixedRate(task, initialDelay, TimeUnit.DAYS.toMillis(1), TimeUnit.MILLISECONDS);
	}

	/**
	 * Tính toán thời gian chạy đầu tiên
	 * @return thời gian chạy đầu tiên
	 */
//	private static long calculateInitialDelay() {
//		Calendar now = Calendar.getInstance();
//		Calendar runTime = Calendar.getInstance();
//
//		// Đặt thời gian chạy là 0h ngày mai
//		runTime.add(Calendar.DAY_OF_MONTH, 1);
//		runTime.set(Calendar.HOUR_OF_DAY, 0);
//		runTime.set(Calendar.MINUTE, 0);
//		runTime.set(Calendar.SECOND, 0);
//		runTime.set(Calendar.MILLISECOND, 0);
//
//		// Tính toán độ trễ ban đầu (thời gian từ bây giờ đến 0h ngày mai)
//		return runTime.getTimeInMillis() - now.getTimeInMillis();
//	}
}
