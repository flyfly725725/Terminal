package com.terminal.common.utils;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class HttpUtil {

    private final OkHttpClient client = new OkHttpClient();

    public String kfc() throws IOException {
        Request request = new Request.Builder()
                .url("https://api.guiguiya.com/api/wenan/kfc?apiKey=27775c2abf841a633507603454245ca4")
                .header("Content-Type", "application/json")
                .build();
        return client.newCall(request).execute().body().string();
    }

    public String dog() throws IOException {
        Request request = new Request.Builder()
                .url("https://api.guiguiya.com/api/wenan/tiangou?apiKey=449621d41a7c541e46c50bbd4c6bf309")
                .header("Content-Type", "application/json")
                .build();
        return client.newCall(request).execute().body().string();
    }

    public byte[] blackStocking() throws IOException {
        Request request = new Request.Builder()
                .url("https://api.guiguiya.com/api/hook/heisi?apiKey=4db75c40150761f278f3b8b18fd76f47")
                .build();
        return client.newCall(request).execute().body().bytes();
    }
}
