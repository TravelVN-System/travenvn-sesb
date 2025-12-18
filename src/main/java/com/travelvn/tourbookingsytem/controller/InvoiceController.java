package com.travelvn.tourbookingsytem.controller;

import com.travelvn.tourbookingsytem.dto.response.ApiResponse;
import com.travelvn.tourbookingsytem.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/invoice")
public class InvoiceController {
    private final InvoiceService invoiceService;

//    @GetMapping("/{bookingId}")
//    ApiResponse<Void> getInvoice(@PathVariable String bookingId) {
//        invoiceService.getInvoice(bookingId);
//        return null;
//    }

    @GetMapping("/{bookingId}")
    ResponseEntity<byte[]> getInvoice(@PathVariable String bookingId) {
        // Encode UTF-8 cho filename*
        String encodedFilename = URLEncoder.encode("invoice.pdf", StandardCharsets.UTF_8).replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFilename) // dùng filename*
                .contentType(MediaType.parseMediaType(MediaType.APPLICATION_PDF_VALUE))
                .body(invoiceService.getInvoice(bookingId));
    }

//    @GetMapping("/test")
//    ApiResponse<Void> test(){
//        invoiceService.testAsyncInvoiceMail();
//        return ApiResponse.<Void>builder()
//                .build();
//    }
}
