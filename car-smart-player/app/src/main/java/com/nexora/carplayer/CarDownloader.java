package com.nexora.carplayer;

import org.schabi.newpipe.extractor.downloader.Downloader;
import org.schabi.newpipe.extractor.downloader.Request;
import org.schabi.newpipe.extractor.downloader.Response;
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Nonnull;

final class CarDownloader extends Downloader {
    @Override
    public Response execute(@Nonnull Request request) throws IOException, ReCaptchaException {
        HttpURLConnection connection = (HttpURLConnection) new URL(request.url()).openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(20000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestMethod(request.httpMethod());
        connection.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Linux; Android 9; Mobile) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36");
        for (Map.Entry<String, List<String>> entry : request.headers().entrySet()) {
            for (String value : entry.getValue()) connection.addRequestProperty(entry.getKey(), value);
        }
        byte[] body = request.dataToSend();
        if (body != null && body.length > 0) {
            connection.setDoOutput(true);
            connection.getOutputStream().write(body);
            connection.getOutputStream().close();
        }
        int code = connection.getResponseCode();
        InputStream stream = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
        String responseBody = "";
        if (stream != null) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = stream.read(buffer)) != -1) out.write(buffer, 0, count);
            stream.close();
            responseBody = new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
        Map<String, List<String>> headers = connection.getHeaderFields();
        String finalUrl = connection.getURL().toString();
        String message = connection.getResponseMessage();
        connection.disconnect();
        return new Response(code, message, headers, responseBody, finalUrl);
    }
}
