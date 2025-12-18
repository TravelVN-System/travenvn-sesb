package com.travelvn.tourbookingsytem.service;

public interface InvoiceService {
    byte[] getInvoice(String bookingId);
    byte[] getInvoiceToMail(String bookingId);
    void testAsyncInvoiceMail();
}
