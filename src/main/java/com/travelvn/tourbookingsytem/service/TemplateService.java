package com.travelvn.tourbookingsytem.service;

import java.io.ByteArrayOutputStream;

public interface TemplateService {
    ByteArrayOutputStream downloadTouristGroupTemplate(String tourUnitId);
}
