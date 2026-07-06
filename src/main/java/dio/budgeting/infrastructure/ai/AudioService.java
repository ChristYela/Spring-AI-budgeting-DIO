package dio.budgeting.infrastructure.ai;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.ai.openai.audio.speech.SpeechResponse;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * Servico responsavel pela conversao de audio para texto (STT)
 * e texto para audio (TTS).
 * 
 * Integra com a API da OpenAI:
 * - Transcricao: Usa o modelo Whisper
 * - Sintese: Usa o modelo TTS com voz Nova
 * 
 * @author DIO - Digital Innovation One
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AudioService {

    private final OpenAiAudioTranscriptionModel transcriptionModel;
    private final OpenAiAudioSpeechModel speechModel;

    public String transcribeAudio(Resource audioFile) {
        log.info("Iniciando transcricao de audio...");
        
        try {
            OpenAiAudioTranscriptionOptions options = OpenAiAudioTranscriptionOptions.builder()
                    .withResponseFormat(OpenAiAudioApi.TranscriptResponseFormat.JSON)
                    .withLanguage("pt")
                    .withTemperature(0.0f)
                    .build();

            AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(audioFile, options);
            AudioTranscriptionResponse response = transcriptionModel.call(prompt);
            
            String transcribedText = response.getResult().getOutput();
            log.info("Audio transcrito: '{}'", transcribedText);
            
            return transcribedText;
            
        } catch (Exception e) {
            log.error("Erro na transcricao: {}", e.getMessage(), e);
            throw new RuntimeException("Falha ao transcrever audio: " + e.getMessage(), e);
        }
    }

    public Resource synthesizeSpeech(String text) {
        log.info("Sintetizando fala...");
        
        try {
            SpeechPrompt prompt = new SpeechPrompt(text);
            SpeechResponse response = speechModel.call(prompt);
            
            byte[] audioBytes = response.getResult().getOutput();
            Resource audioResource = new ByteArrayResource(audioBytes) {
                @Override
                public String getFilename() {
                    return "response.mp3";
                }
            };
            
            log.info("Audio sintetizado: {} bytes", audioBytes.length);
            return audioResource;
            
        } catch (Exception e) {
            log.error("Erro na sintese de fala: {}", e.getMessage(), e);
            throw new RuntimeException("Falha ao sintetizar fala: " + e.getMessage(), e);
        }
    }
}