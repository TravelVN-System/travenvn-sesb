package com.travelvn.tourbookingsytem.util.excel;

import lombok.experimental.UtilityClass;
import org.apache.commons.jexl3.JexlBuilder;
import org.apache.commons.jexl3.JexlEngine;
import org.jxls.common.Context;
import org.jxls.expression.JexlExpressionEvaluator;
import org.jxls.transform.Transformer;
import org.jxls.util.JxlsHelper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class XLXUtils {
    public static void exportExcel(InputStream inputStream, OutputStream outputStream, Map<String, Object> model) {
        Context context = new Context();
        if (model != null) {
            model.forEach((k, v) -> {
                context.putVar(k, v);
            });
        }

        JxlsHelper jxlsHelper = JxlsHelper.getInstance();
        jxlsHelper.setHideTemplateSheet(true);
        jxlsHelper.setDeleteTemplateSheet(true);

        Transformer transformer = jxlsHelper.createTransformer(inputStream, outputStream);
        JexlExpressionEvaluator evaluator = (JexlExpressionEvaluator)transformer.getTransformationConfig().getExpressionEvaluator();

        Map<String, Object> functionMap = new HashMap<>();
        functionMap.put("fun", new ExcelUtils());

        JexlEngine jexlEngine = new JexlBuilder().namespaces(functionMap).create();
        evaluator.setJexlEngine(jexlEngine);
        try {
            jxlsHelper.processTemplate(context, transformer);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

    }
}
