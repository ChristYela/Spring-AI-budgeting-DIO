package dio.budgeting.infrastructure.web;

import dio.budgeting.application.*;
import dio.budgeting.infrastructure.ai.AssistantService;
import dio.budgeting.infrastructure.ai.AudioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controller REST da API de Orcamento Inteligente.
 * 
 * Expoe endpoints para:
 * - CRUD de transacoes (REST tradicional)
 * - Comandos por texto com IA
 * - Comandos por voz (audio -> IA -> audio)
 * 
 * @author DIO - Digital Innovation One
 * @version 1.1.0
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final CheckBudgetUseCase checkBudgetUseCase;
    private final AssistantService assistantService;
    private final AudioService audioService;

    // ============================================================
    // ENDPOINTS REST TRADICIONAIS
    // ============================================================

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> listAll() {
        log.info("GET /api/transactions");
        return ResponseEntity.ok(listTransactionsUseCase.listAll());
    }

    @PostMapping("/transactions")
    public ResponseEntity<TransactionResponse> create(
            @Valid @RequestBody CreateTransactionRequest request) {
        log.info("POST /api/transactions: {}", request.getDescription());
        return ResponseEntity.ok(createTransactionUseCase.execute(request));
    }

    @GetMapping("/transactions/balance")
    public ResponseEntity<String> getBalance() {
        log.info("GET /api/transactions/balance");
        return ResponseEntity.ok(listTransactionsUseCase.getBalance());
    }

    @GetMapping("/budgets/{category}")
    public ResponseEntity<String> getBudgetStatus(@PathVariable String category) {
        log.info("GET /api/budgets/{}", category);
        return ResponseEntity.ok(checkBudgetUseCase.getBudgetStatus(category));
    }

    // ============================================================
    // ENDPOINTS DE IA (CHAT)
    // ============================================================

    @PostMapping("/assistant/chat")
    public ResponseEntity<String> chat(@RequestBody String message) {
        log.info("POST /api/assistant/chat: {}", message);
        String response = assistantService.processTextCommand(message);
        return ResponseEntity.ok(response);
    }

    // ============================================================
    // ENDPOINTS DE VOZ (AUDIO)
    // ============================================================

    @PostMapping(value = "/assistant/audio/text", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> processAudioToText(
            @RequestParam("audio") MultipartFile audioFile) {
        
        log.info("POST /api/assistant/audio/text: {} bytes", audioFile.getSize());
        
        try {
            Resource audioResource = audioFile.getResource();
            String transcribedText = audioService.transcribeAudio(audioResource);
            String response = assistantService.processTranscribedCommand(transcribedText);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Erro ao processar audio: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body("Erro: " + e.getMessage());
        }
    }

    @PostMapping(value = "/assistant/audio/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Resource> processAudioToVoice(
            @RequestParam("audio") MultipartFile audioFile) {
        
        log.info("POST /api/assistant/audio/voice: {} bytes", audioFile.getSize());
        
        try {
            Resource audioResource = audioFile.getResource();
            String transcribedText = audioService.transcribeAudio(audioResource);
            log.info("Transcricao: '{}'", transcribedText);
            
            String aiResponse = assistantService.processTranscribedCommand(transcribedText);
            log.info("Resposta da IA: '{}'", aiResponse.substring(0, Math.min(50, aiResponse.length())));
            
            Resource responseAudio = audioService.synthesizeSpeech(aiResponse);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("audio/mpeg"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"response.mp3\"")
                    .body(responseAudio);
            
        } catch (Exception e) {
            log.error("Erro ao processar audio: {}", e.getMessage());
            throw new RuntimeException("Falha no processamento de audio: " + e.getMessage(), e);
        }
    }
}