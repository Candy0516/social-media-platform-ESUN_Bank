package com.example.socialplatform.common.util;

import com.example.socialplatform.common.exception.ApiException;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

@Component
public class InputSanitizer {

    public String requiredPlainText(String value, String fieldName) {
        String cleaned = optionalPlainText(value);
        if (cleaned == null || cleaned.isBlank()) {
            throw ApiException.badRequest(fieldName + "不可為空");
        }
        return cleaned;
    }

    public String optionalPlainText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        // 以 HTML parser 移除所有標籤；前端仍必須使用 Vue {{ }} 插值輸出，不可使用 v-html。
        String cleaned = Jsoup.parseBodyFragment(value).text().trim();
        return cleaned.isBlank() ? null : cleaned;
    }

    public String optionalEmail(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    public String optionalHttpUrl(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String candidate = value.trim();
        try {
            URI uri = new URI(candidate);
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("https") || scheme.equalsIgnoreCase("http"))) {
                throw ApiException.badRequest(fieldName + "僅允許 http 或 https 網址");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw ApiException.badRequest(fieldName + "格式錯誤");
            }
            return uri.toASCIIString();
        } catch (URISyntaxException exception) {
            throw ApiException.badRequest(fieldName + "格式錯誤");
        }
    }
}
