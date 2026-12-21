package org.fcy.service;

import org.springframework.web.multipart.MultipartFile;
import org.fcy.domain.po.Result;
import org.fcy.domain.po.TongueDiagnosis;
import org.fcy.domain.po.TongueAnnotation;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 舌诊服务接口
 * </p>
 *
 * @author fcy
 * @since 2025-11-25
 */
public interface ITongueDiagnosisService {

    /**
     * 分析舌诊图片
     *
     * @param image 舌诊图片
     * @param age 年龄
     * @param gender 性别
     * @param symptoms 症状
     * @return 分析结果
     */
    Result<Map<String, Object>> analyzeTongue(MultipartFile image, Integer age, String gender, String symptoms);

    /**
     * 获取舌诊标注数据
     *
     * @param diagnosisId 舌诊记录ID
     * @return 标注数据
     */
    Result<Map<String, Object>> getTongueAnnotations(Long diagnosisId);

    /**
     * 获取用户舌诊历史记录
     *
     * @param userId 用户ID
     * @return 舌诊历史记录
     */
    Result<List<TongueDiagnosis>> getTongueDiagnosisHistory(Long userId);

    /**
     * 保存舌诊结果
     *
     * @param result 舌诊结果
     * @return 保存结果
     */
    Result<String> saveTongueDiagnosisResult(Map<String, Object> result);

    /**
     * 获取舌诊知识库
     *
     * @return 舌诊知识
     */
    Result<Map<String, Object>> getTongueDiagnosisKnowledge();

    /**
     * 获取舌诊报告详情
     *
     * @param reportId 报告ID
     * @return 报告详情
     */
    Result<Map<String, Object>> getTongueDiagnosisReport(Long reportId);

    /**
     * 生成分享码
     *
     * @param diagnosisId 诊断ID
     * @return 分享码信息
     */
    Result<Map<String, Object>> generateShareCode(Long diagnosisId);

    /**
     * 获取分享结果
     *
     * @param shareCode 分享码
     * @return 分享结果
     */
    Result<Map<String, Object>> getShareResult(String shareCode);
}