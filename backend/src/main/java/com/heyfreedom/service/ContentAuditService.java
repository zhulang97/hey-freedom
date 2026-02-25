package com.heyfreedom.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContentAuditService {
    
    @Value("${hey-freedom.baidu.audit.api-key:}")
    private String apiKey;
    
    @Value("${hey-freedom.baidu.audit.secret-key:}")
    private String secretKey;
    
    private static final String TEXT_URL = "https://aip.baidubce.com/rest/2.0/solution/v1/text_censor/v2/user_defined";
    private static final String IMAGE_URL = "https://aip.baidubce.com/rest/2.0/solution/v1/img_censor/v2/user_defined";
    private static final String TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    
    private String accessToken;
    
    private String getAccessToken() {
        if (accessToken != null) {
            return accessToken;
        }
        
        if (apiKey.isEmpty() || secretKey.isEmpty()) {
            log.warn("百度内容审核API密钥未配置，跳过审核");
            return null;
        }
        
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(TOKEN_URL);
            Map<String, String> params = new HashMap<>();
            params.put("grant_type", "client_credentials");
            params.put("client_id", apiKey);
            params.put("client_secret", secretKey);
            httpPost.setEntity(new StringEntity(JSON.toJSONString(params)));
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String result = EntityUtils.toString(response.getEntity());
                JSONObject json = JSON.parseObject(result);
                accessToken = json.getString("access_token");
                return accessToken;
            }
        } catch (Exception e) {
            log.error("获取百度access_token失败", e);
            return null;
        }
    }
    
    public Result checkText(String text) {
        if (text == null || text.isEmpty()) {
            return Result.success();
        }
        
        String token = getAccessToken();
        if (token == null) {
            return Result.success();
        }
        
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(TEXT_URL + "?access_token=" + token);
            Map<String, String> params = new HashMap<>();
            params.put("text", text);
            httpPost.setEntity(new StringEntity(JSON.toJSONString(params)));
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String result = EntityUtils.toString(response.getEntity());
                JSONObject json = JSON.parseObject(result);
                
                String conclusion = json.getString("conclusion");
                if ("合规".equals(conclusion)) {
                    return Result.success();
                } else {
                    return Result.fail("内容审核未通过: " + conclusion);
                }
            }
        } catch (Exception e) {
            log.error("文本审核失败", e);
            return Result.success();
        }
    }
    
    public Result checkImage(String imageBase64) {
        if (imageBase64 == null || imageBase64.isEmpty()) {
            return Result.success();
        }
        
        String token = getAccessToken();
        if (token == null) {
            return Result.success();
        }
        
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(IMAGE_URL + "?access_token=" + token);
            Map<String, String> params = new HashMap<>();
            params.put("image", imageBase64);
            httpPost.setEntity(new StringEntity(JSON.toJSONString(params)));
            
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String result = EntityUtils.toString(response.getEntity());
                JSONObject json = JSON.parseObject(result);
                
                String conclusion = json.getString("conclusion");
                if ("合规".equals(conclusion)) {
                    return Result.success();
                } else {
                    return Result.fail("图片审核未通过: " + conclusion);
                }
            }
        } catch (Exception e) {
            log.error("图片审核失败", e);
            return Result.success();
        }
    }
    
    public static class Result {
        private boolean success;
        private String message;
        
        public static Result success() {
            Result r = new Result();
            r.success = true;
            return r;
        }
        
        public static Result fail(String message) {
            Result r = new Result();
            r.success = false;
            r.message = message;
            return r;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
    }
}
