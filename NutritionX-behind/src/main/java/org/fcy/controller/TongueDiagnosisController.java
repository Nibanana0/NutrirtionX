package org.fcy.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.fcy.domain.po.Result;
import org.fcy.service.ITongueDiagnosisService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 舌诊功能控制器
 * </p>
 *
 * @author fcy
 * @since 2025-11-25
 */
@Tag(name = "舌诊功能")
@RestController
@RequestMapping("/api/tongue-diagnosis")
@RequiredArgsConstructor
@Validated
@CrossOrigin
public class TongueDiagnosisController {

    private final ITongueDiagnosisService tongueDiagnosisService;

    @Operation(summary = "舌象分析")
    @PostMapping("/analyze")
    public Result<Map<String, Object>> analyzeTongue(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "age", required = false) Integer age,
            @RequestParam(value = "gender", required = false) String gender,
            @RequestParam(value = "symptoms", required = false) String symptoms) {
        return tongueDiagnosisService.analyzeTongue(image, age, gender, symptoms);
    }

    @Operation(summary = "获取舌诊标注数据")
    @GetMapping("/annotations/{diagnosisId}")
    public Result<Map<String, Object>> getTongueAnnotations(@PathVariable Long diagnosisId) {
        return tongueDiagnosisService.getTongueAnnotations(diagnosisId);
    }

    @Operation(summary = "获取舌诊历史记录")
    @GetMapping("/history/{userId}")
    public Result<List<org.fcy.domain.po.TongueDiagnosis>> getTongueDiagnosisHistory(@PathVariable Long userId) {
        return tongueDiagnosisService.getTongueDiagnosisHistory(userId);
    }

    @Operation(summary = "保存舌诊结果")
    @PostMapping("/save")
    public Result<String> saveTongueDiagnosis(@RequestBody Map<String, Object> result) {
        return tongueDiagnosisService.saveTongueDiagnosisResult(result);
    }

    @Operation(summary = "获取舌诊知识库")
    @GetMapping("/knowledge")
    public Result<Map<String, Object>> getTongueDiagnosisKnowledge() {
        return tongueDiagnosisService.getTongueDiagnosisKnowledge();
    }

    @Operation(summary = "获取舌诊报告详情")
    @GetMapping("/report/{reportId}")
    public Result<Map<String, Object>> getTongueDiagnosisReport(@PathVariable Long reportId) {
        return tongueDiagnosisService.getTongueDiagnosisReport(reportId);
    }

    @Operation(summary = "生成分享码")
    @PostMapping("/share/{diagnosisId}")
    public Result<Map<String, Object>> generateShareCode(@PathVariable Long diagnosisId) {
        return tongueDiagnosisService.generateShareCode(diagnosisId);
    }

    @Operation(summary = "获取分享结果")
    @GetMapping("/share/{shareCode}")
    public Result<Map<String, Object>> getShareResult(@PathVariable String shareCode) {
        return tongueDiagnosisService.getShareResult(shareCode);
    }
}