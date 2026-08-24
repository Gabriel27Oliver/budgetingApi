package com.Gabriel27Oliver.budgeting.infrastructure.http;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Fecha o fluxo completo do desafio:
 *   áudio (upload) --STT--> texto --ChatClient/Tool Calling--> texto --TTS--> áudio (resposta)
 * O controller não decide nada sobre o comando — quem decide é o modelo,
 * através do ChatClient injetado (o bean "budgetingChatClient" do Módulo 5).
 */
@RestController
@RequestMapping("/api/voice")
@RequiredArgsConstructor
public class VoiceCommandController {

    private final TranscriptionModel transcriptionModel;
    private final ChatClient budgetingChatClient;
    private final TextToSpeechModel textToSpeechModel;

    /** Endpoint principal: recebe áudio, devolve áudio (MP3) com a resposta falada. */
    @PostMapping(value = "/command", produces = "audio/mpeg")
    public ResponseEntity<Resource> handleVoiceCommand(@RequestParam("audio") MultipartFile audio) throws IOException {
        String transcribedText = transcribe(audio);
        String assistantReply = ask(transcribedText);
        byte[] audioBytes = textToSpeechModel.call(assistantReply);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(new ByteArrayResource(audioBytes));
    }

    /* Endpoint para testar/depurar no Postman: mesma entrada, devolve JSON em vez de áudio. */
    @PostMapping(value = "/command-text", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<VoiceCommandTextResponse> handleVoiceCommandAsText(@RequestParam("audio") MultipartFile audio) throws IOException {
        String transcribedText = transcribe(audio);
        String assistantReply = ask(transcribedText);
        return ResponseEntity.ok(new VoiceCommandTextResponse(transcribedText, assistantReply));
    }

    private String transcribe(MultipartFile audio) throws IOException {
        Resource audioResource = audio.getResource();
        AudioTranscriptionPrompt transcriptionPrompt = new AudioTranscriptionPrompt(audioResource);
        AudioTranscriptionResponse transcriptionResponse = transcriptionModel.call(transcriptionPrompt);
        return transcriptionResponse.getResult().getOutput();
    }

    private String ask(String userText) {
        return budgetingChatClient.prompt()
                .user(userText)
                .call()
                .content();
    }

    public record VoiceCommandTextResponse(String transcribedText, String assistantReply) {}
}