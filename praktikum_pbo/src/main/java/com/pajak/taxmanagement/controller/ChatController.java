package com.pajak.taxmanagement.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    // Masukkan API Key baru milikmu yang aktif dari Google AI Studio di sini
    private final String GEMINI_API_KEY = "AIzaSyAwMWaAl70pfmLO2QQyKfKCV3-A3uc0Tcg";
    
    private final RestTemplate restTemplate = new RestTemplate();

    @SuppressWarnings("unchecked")
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> handleChat(@RequestBody Map<String, String> requestBody) {
        Map<String, Object> responseMap = new HashMap<>();
        try {
            String userText = requestBody.get("message");
            String context = requestBody.get("context");

            if (userText == null || userText.trim().isEmpty()) {
                responseMap.put("error", "Pesan tidak boleh kosong");
                return ResponseEntity.badRequest().body(responseMap);
            }

            // Endpoint v1beta resmi Google Gemini 1.5 Flash
            String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + GEMINI_API_KEY;

            // Gabungkan context data pajak dan chat user dengan aman menggunakan enter sistem
            String fullPrompt = (context != null ? context : "") + "\n\nPertanyaan pengguna saat ini: " + userText;

            // Menyusun struktur payload JSON murni menggunakan Map agar terhindar dari Bad Request (400)
            Map<String, Object> textMap = new HashMap<>();
            textMap.put("text", fullPrompt);

            Map<String, Object> partsMap = new HashMap<>();
            partsMap.put("parts", Collections.singletonList(textMap));

            Map<String, Object> contentsMap = new HashMap<>();
            contentsMap.put("contents", Collections.singletonList(partsMap));

            // Setup Http Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(contentsMap, headers);

            // Kirim POST Request ke Google API
            ResponseEntity<Map> geminiResponse = restTemplate.postForEntity(url, entity, Map.class);

            if (geminiResponse.getStatusCode() == HttpStatus.OK && geminiResponse.getBody() != null) {
                Map<String, Object> body = geminiResponse.getBody();
                
                // Proses Ekstraksi JSON Response secara berlapis & Null-Safe
                if (body.containsKey("candidates")) {
                    List<Map<String, Object>> candidates = (List<Map<String, Object>>) body.get("candidates");
                    if (candidates != null && !candidates.isEmpty()) {
                        Map<String, Object> firstCandidate = candidates.get(0);
                        if (firstCandidate.containsKey("content")) {
                            Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
                            if (content != null && content.containsKey("parts")) {
                                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                                if (parts != null && !parts.isEmpty()) {
                                    String botReply = (String) parts.get(0).get("text");
                                    
                                    responseMap.put("reply", botReply);
                                    return ResponseEntity.ok(responseMap);
                                }
                            }
                        }
                    }
                }
            }

            responseMap.put("error", "AI membalas dengan struktur kosong.");
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(responseMap);

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            // Menangkap detail log penolakan langsung di terminal VS Code Anda
            System.err.println("=== GOOGLE GEMINI REJECTION DETECTED ===");
            System.err.println("Status Code: " + e.getStatusCode());
            System.err.println("Response Body: " + e.getResponseBodyAsString());
            
            responseMap.put("error", "Google API Menolak Request: " + e.getStatusText());
            return ResponseEntity.status(e.getStatusCode()).body(responseMap);
        } catch (Exception e) {
            System.err.println("=== JAVA INTERNAL ERROR ===");
            e.printStackTrace();
            
            responseMap.put("error", "Gagal memproses pesan. Masalah: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseMap);
        }
    }
}